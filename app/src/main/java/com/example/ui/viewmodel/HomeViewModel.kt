package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.audio.AudioPlayerState
import com.example.data.audio.QuranAudioManager
import com.example.data.local.PrayerSchedule
import com.example.data.local.PrayerTimeCalculator
import com.example.data.local.ReadingProgressEntity
import com.example.data.model.ParahInfo
import com.example.data.model.ReaderSettings
import com.example.data.model.ReadingTheme
import com.example.data.model.ReciterOption
import com.example.data.model.SurahInfo
import com.example.data.repository.QuranRepository
import com.example.data.update.AppUpdateManager
import com.example.data.update.ReleaseInfo
import com.example.data.update.UpdateUiState
import android.content.Intent
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val surahFilter: String,
        val parahFilter: String,
        val surahs: List<SurahInfo>,
        val parahs: List<ParahInfo>,
        val allSurahs: List<SurahInfo>,
        val lastRead: ReadingProgressEntity?,
        val prayerSchedule: PrayerSchedule,
        val bookmarkedSurahIds: Set<Int>
    ) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = QuranRepository.getInstance(application)
    private val audioManager = QuranAudioManager.getInstance(application)
    private val updateManager = AppUpdateManager.getInstance(application)

    private val allSurahs = MutableStateFlow<List<SurahInfo>>(emptyList())
    private val allParahs = MutableStateFlow<List<ParahInfo>>(emptyList())
    private val isLoading = MutableStateFlow(true)
    private val errorMsg = MutableStateFlow<String?>(null)
    private val surahFilter = MutableStateFlow("")
    private val parahFilter = MutableStateFlow("")

    val readerSettings: StateFlow<ReaderSettings> = repository.readerSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReaderSettings())

    val audioState: StateFlow<AudioPlayerState> = audioManager.state

    val updateState: StateFlow<UpdateUiState> = updateManager.state

    val currentVersionName: String
        get() = updateManager.currentVersionName

    val uiState: StateFlow<HomeUiState> = combine(
        isLoading,
        errorMsg,
        surahFilter,
        parahFilter,
        allSurahs,
        allParahs,
        repository.readingProgress,
        readerSettings,
        repository.bookmarkedSurahIds
    ) { values ->
        val loading = values[0] as Boolean
        val error = values[1] as String?
        val sQuery = values[2] as String
        val pQuery = values[3] as String
        @Suppress("UNCHECKED_CAST")
        val surahs = values[4] as List<SurahInfo>
        @Suppress("UNCHECKED_CAST")
        val parahs = values[5] as List<ParahInfo>
        val lastRead = values[6] as ReadingProgressEntity?
        val settings = values[7] as ReaderSettings
        @Suppress("UNCHECKED_CAST")
        val surahBookmarkIds = values[8] as Set<Int>

        when {
            loading -> HomeUiState.Loading
            error != null -> HomeUiState.Error(error)
            else -> {
                val sTrim = sQuery.trim()
                val filteredSurahs = if (sTrim.isEmpty()) {
                    surahs
                } else {
                    surahs.filter {
                        it.englishName.contains(sTrim, ignoreCase = true) ||
                            it.englishTranslation.contains(sTrim, ignoreCase = true) ||
                            it.arabicName.contains(sTrim) ||
                            it.id.toString() == sTrim
                    }
                }
                val pTrim = pQuery.trim()
                val filteredParahs = if (pTrim.isEmpty()) {
                    parahs
                } else {
                    parahs.filter {
                        it.transliteration.contains(pTrim, ignoreCase = true) ||
                            it.arabicName.contains(pTrim) ||
                            it.startSurahName.contains(pTrim, ignoreCase = true) ||
                            it.number.toString() == pTrim
                    }
                }
                HomeUiState.Success(
                    surahFilter = sQuery,
                    parahFilter = pQuery,
                    surahs = filteredSurahs,
                    parahs = filteredParahs,
                    allSurahs = surahs,
                    lastRead = lastRead,
                    prayerSchedule = PrayerTimeCalculator.computeSchedule(settings.prayerCityKey),
                    bookmarkedSurahIds = surahBookmarkIds
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState.Loading)

    init {
        loadIndex()
        viewModelScope.launch {
            updateManager.checkForUpdates(silentIfUpToDateOrError = true)
        }
    }

    private fun loadIndex() {
        viewModelScope.launch {
            try {
                isLoading.value = true
                allSurahs.value = repository.getAllSurahs()
                allParahs.value = repository.getAllParahs()
                errorMsg.value = null
            } catch (e: Exception) {
                errorMsg.value = e.localizedMessage ?: "Failed to load Quran index"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun updateSurahFilter(query: String) {
        surahFilter.value = query
    }

    fun updateParahFilter(query: String) {
        parahFilter.value = query
    }

    fun toggleSurahBookmark(surah: SurahInfo) {
        viewModelScope.launch {
            repository.toggleSurahBookmark(surah)
        }
    }

    fun playSurahRecitation(surahId: Int) {
        viewModelScope.launch {
            val data = repository.getSurahWithAyahs(surahId) ?: return@launch
            val settings = readerSettings.value
            val reciter = ReciterOption.byId(settings.selectedReciterId)
            audioManager.playPlaylist(
                surah = data.surah,
                ayahs = data.ayahs,
                startIndex = 0,
                reciter = reciter,
                playUrduAfter = settings.playUrduAudioAfterAyah
            )
        }
    }

    fun toggleQuickNightMode() {
        viewModelScope.launch {
            val current = readerSettings.value.readingTheme
            val next = if (current.isDark) ReadingTheme.CLASSIC_GREEN else ReadingTheme.DARK_CHARCOAL
            repository.setReadingTheme(next)
        }
    }

    fun setReadingTheme(theme: ReadingTheme) {
        viewModelScope.launch { repository.setReadingTheme(theme) }
    }

    fun setArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { repository.setArabicFontSize(sizeSp) }
    }

    fun setUrduFontSize(sizeSp: Float) {
        viewModelScope.launch { repository.setUrduFontSize(sizeSp) }
    }

    fun setUrduTranslator(translator: com.example.data.model.UrduTranslator) {
        viewModelScope.launch { repository.setUrduTranslator(translator) }
    }

    fun setUrduFontChoice(fontChoice: com.example.data.model.UrduFontChoice) {
        viewModelScope.launch { repository.setUrduFontChoice(fontChoice) }
    }

    fun setPrayerCityKey(cityKey: String) {
        viewModelScope.launch { repository.setPrayerCityKey(cityKey) }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    suspend fun importBackupJson(json: String): Int = repository.importBackupJson(json)

    fun checkForUpdatesManual() {
        viewModelScope.launch {
            updateManager.checkForUpdates(silentIfUpToDateOrError = false)
        }
    }

    fun downloadUpdate(release: ReleaseInfo) {
        viewModelScope.launch {
            updateManager.downloadUpdate(release)
        }
    }

    fun canInstallPackages(): Boolean = updateManager.canInstallPackages()

    fun buildInstallPermissionIntent(): Intent = updateManager.buildInstallPermissionIntent()

    fun buildInstallApkIntent(apkFile: File): Intent = updateManager.buildInstallApkIntent(apkFile)

    fun resetUpdateState() = updateManager.resetState()
}
