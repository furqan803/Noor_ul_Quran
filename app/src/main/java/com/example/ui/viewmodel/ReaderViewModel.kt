package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.audio.AudioPlayerState
import com.example.data.audio.QuranAudioManager
import com.example.data.local.CollectionEntity
import com.example.data.local.NoteEntity
import com.example.data.model.Ayah
import com.example.data.model.ParahInfo
import com.example.data.model.ReaderSettings
import com.example.data.model.ReaderViewMode
import com.example.data.model.ReadingTheme
import com.example.data.model.ReciterOption
import com.example.data.model.SurahInfo
import com.example.data.model.SurahWithAyahs
import com.example.data.model.UrduFontChoice
import com.example.data.model.UrduTranslator
import com.example.data.model.WordMeaning
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ReaderMode {
    data class BySurah(val surahId: Int, val targetAyah: Int = 1) : ReaderMode
    data class ByParah(val parahNumber: Int) : ReaderMode
}

sealed interface ReaderUiState {
    data object Loading : ReaderUiState
    data class Ready(
        val mode: ReaderMode,
        val titleEn: String,
        val titleAr: String,
        val subtitle: String,
        val sections: List<SurahWithAyahs>,
        val parahInfo: ParahInfo? = null,
        val scrollToGlobalAyah: Int? = null,
        val wordMeaningsBySurah: Map<Int, Map<Int, List<WordMeaning>>> = emptyMap()
    ) : ReaderUiState
    data class Error(val message: String) : ReaderUiState
}

class ReaderViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = QuranRepository.getInstance(application)
    private val audioManager = QuranAudioManager.getInstance(application)

    private val _uiState = MutableStateFlow<ReaderUiState>(ReaderUiState.Loading)
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    val bookmarkedGlobalNumbers: StateFlow<Set<Int>> = repository.bookmarkedGlobalNumbers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val bookmarkedSurahIds: StateFlow<Set<Int>> = repository.bookmarkedSurahIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val notesByGlobalNumber: StateFlow<Map<Int, NoteEntity>> = repository.notes
        .map { list -> list.associateBy { it.globalNumber } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val collections: StateFlow<List<CollectionEntity>> = repository.collections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readerSettings: StateFlow<ReaderSettings> = repository.readerSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReaderSettings())

    val audioState: StateFlow<AudioPlayerState> = audioManager.state

    private var currentKey: String? = null

    fun loadSurah(surahId: Int, targetAyah: Int = 1) {
        val key = "surah:$surahId:$targetAyah"
        if (currentKey == key && _uiState.value is ReaderUiState.Ready) return
        currentKey = key
        viewModelScope.launch {
            _uiState.value = ReaderUiState.Loading
            val data = repository.getSurahWithAyahs(surahId)
            if (data == null) {
                _uiState.value = ReaderUiState.Error("Surah #$surahId not found")
                return@launch
            }
            val targetGlobal = data.ayahs
                .firstOrNull { it.numberInSurah == targetAyah }
                ?.globalNumber
            val wbw = repository.getWordMeaningsForSurah(surahId)
            val s = data.surah
            _uiState.value = ReaderUiState.Ready(
                mode = ReaderMode.BySurah(surahId = surahId, targetAyah = targetAyah),
                titleEn = s.englishName,
                titleAr = s.arabicName,
                subtitle = "${s.revelationType} · ${s.ayahCount} Verses",
                sections = listOf(data),
                scrollToGlobalAyah = if (targetAyah > 1) targetGlobal else null,
                wordMeaningsBySurah = mapOf(surahId to wbw)
            )
            data.ayahs.firstOrNull { it.numberInSurah == targetAyah }?.let { ayah ->
                repository.saveReadingProgress(s, ayah)
            }
        }
    }

    fun loadParah(parahNumber: Int) {
        val key = "parah:$parahNumber"
        if (currentKey == key && _uiState.value is ReaderUiState.Ready) return
        currentKey = key
        viewModelScope.launch {
            _uiState.value = ReaderUiState.Loading
            val sections = repository.getParahSections(parahNumber)
            val parahInfo = repository.getAllParahs().firstOrNull { it.number == parahNumber }
            if (sections.isEmpty() || parahInfo == null) {
                _uiState.value = ReaderUiState.Error("Parah #$parahNumber not found")
                return@launch
            }
            val wbwMap = sections.associate { section ->
                section.surah.id to repository.getWordMeaningsForSurah(section.surah.id)
            }
            _uiState.value = ReaderUiState.Ready(
                mode = ReaderMode.ByParah(parahNumber),
                titleEn = "Parah ${parahInfo.number} • ${parahInfo.transliteration}",
                titleAr = parahInfo.arabicName,
                subtitle = "Starts at ${parahInfo.startSurahName} : ${parahInfo.startAyahNumber} • ${parahInfo.ayahCount} Ayahs",
                sections = sections,
                parahInfo = parahInfo,
                wordMeaningsBySurah = wbwMap
            )
            val firstSection = sections.first()
            firstSection.ayahs.firstOrNull()?.let { ayah ->
                repository.saveReadingProgress(firstSection.surah, ayah)
            }
        }
    }

    fun toggleBookmark(surah: SurahInfo, ayah: Ayah) {
        viewModelScope.launch { repository.toggleBookmark(surah, ayah) }
    }

    fun toggleSurahBookmark(surah: SurahInfo) {
        viewModelScope.launch { repository.toggleSurahBookmark(surah) }
    }

    fun markLastRead(surah: SurahInfo, ayah: Ayah) {
        viewModelScope.launch { repository.saveReadingProgress(surah, ayah) }
    }

    fun saveNote(surah: SurahInfo, ayah: Ayah, noteText: String) {
        viewModelScope.launch { repository.saveNote(surah, ayah, noteText) }
    }

    fun addToCollection(collectionId: Long, surah: SurahInfo, ayah: Ayah) {
        viewModelScope.launch { repository.addAyahToCollection(collectionId, surah, ayah) }
    }

    fun createAndAddToCollection(name: String, surah: SurahInfo, ayah: Ayah) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = repository.createCollection(name)
            repository.addAyahToCollection(id, surah, ayah)
        }
    }

    fun playFromAyah(surah: SurahInfo, ayahs: List<Ayah>, ayah: Ayah) {
        val index = ayahs.indexOfFirst { it.globalNumber == ayah.globalNumber }.coerceAtLeast(0)
        val settings = readerSettings.value
        val reciter = ReciterOption.byId(settings.selectedReciterId)
        audioManager.playPlaylist(
            surah = surah,
            ayahs = ayahs,
            startIndex = index,
            reciter = reciter,
            playUrduAfter = settings.playUrduAudioAfterAyah
        )
    }

    fun playSection(section: SurahWithAyahs) {
        val settings = readerSettings.value
        val reciter = ReciterOption.byId(settings.selectedReciterId)
        audioManager.playPlaylist(
            surah = section.surah,
            ayahs = section.ayahs,
            startIndex = 0,
            reciter = reciter,
            playUrduAfter = settings.playUrduAudioAfterAyah
        )
    }

    fun downloadSectionOffline(section: SurahWithAyahs) {
        val settings = readerSettings.value
        val reciter = ReciterOption.byId(settings.selectedReciterId)
        audioManager.downloadSurahOffline(
            surah = section.surah,
            ayahs = section.ayahs,
            reciter = reciter,
            includeUrdu = settings.playUrduAudioAfterAyah
        )
    }

    fun isSectionDownloaded(section: SurahWithAyahs): Boolean {
        return audioManager.isSurahDownloaded(section.ayahs, readerSettings.value.selectedReciterId)
    }

    fun togglePlayPause() = audioManager.togglePlayPause()
    fun nextAyah() = audioManager.nextAyah()
    fun previousAyah() = audioManager.previousAyah()
    fun seekTo(positionMs: Int) = audioManager.seekTo(positionMs)
    fun skipBy(deltaMs: Int) = audioManager.skipBy(deltaMs)
    fun toggleRepeatAyah() = audioManager.toggleRepeatAyah()
    fun stopAudio() = audioManager.stop()

    fun setArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { repository.setArabicFontSize(sizeSp) }
    }

    fun setUrduFontSize(sizeSp: Float) {
        viewModelScope.launch { repository.setUrduFontSize(sizeSp) }
    }

    fun setShowUrduTranslation(show: Boolean) {
        viewModelScope.launch { repository.setShowUrduTranslation(show) }
    }

    fun setReadingTheme(theme: ReadingTheme) {
        viewModelScope.launch { repository.setReadingTheme(theme) }
    }

    fun setUrduTranslator(translator: UrduTranslator) {
        viewModelScope.launch { repository.setUrduTranslator(translator) }
    }

    fun setUrduFontChoice(fontChoice: UrduFontChoice) {
        viewModelScope.launch { repository.setUrduFontChoice(fontChoice) }
    }

    fun setReaderViewMode(mode: ReaderViewMode) {
        viewModelScope.launch { repository.setReaderViewMode(mode) }
    }

    fun setSelectedReciter(reciter: ReciterOption) {
        viewModelScope.launch {
            repository.setSelectedReciterId(reciter.id)
            audioManager.updateSettings(reciter, readerSettings.value.playUrduAudioAfterAyah)
        }
    }

    fun setPlayUrduAudioAfterAyah(play: Boolean) {
        viewModelScope.launch {
            repository.setPlayUrduAudioAfterAyah(play)
            audioManager.updateSettings(ReciterOption.byId(readerSettings.value.selectedReciterId), play)
        }
    }
}
