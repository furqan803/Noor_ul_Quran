package com.example.data.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.model.Ayah
import com.example.data.model.ReciterOption
import com.example.data.model.SurahInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

enum class AudioPhase {
    ARABIC,
    URDU
}

data class AudioPlayerState(
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentSurah: SurahInfo? = null,
    val currentAyah: Ayah? = null,
    val currentIndex: Int = 0,
    val totalAyahs: Int = 0,
    val phase: AudioPhase = AudioPhase.ARABIC,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val repeatAyah: Boolean = false,
    val playUrduAfter: Boolean = false,
    val reciter: ReciterOption = ReciterOption.ALL.first(),
    val errorMessage: String? = null,
    val downloadSurahId: Int? = null,
    val downloadProgress: Pair<Int, Int>? = null
)

class QuranAudioManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var downloadJob: Job? = null
    private var playlist: List<Ayah> = emptyList()
    private var playlistSurah: SurahInfo? = null

    fun playPlaylist(
        surah: SurahInfo,
        ayahs: List<Ayah>,
        startIndex: Int,
        reciter: ReciterOption,
        playUrduAfter: Boolean
    ) {
        if (ayahs.isEmpty()) return
        val clamped = startIndex.coerceIn(0, ayahs.lastIndex)
        playlist = ayahs
        playlistSurah = surah
        _state.update {
            it.copy(
                isActive = true,
                currentSurah = surah,
                totalAyahs = ayahs.size,
                reciter = reciter,
                playUrduAfter = playUrduAfter,
                errorMessage = null
            )
        }
        startAyah(clamped, AudioPhase.ARABIC)
    }

    fun updateSettings(reciter: ReciterOption, playUrduAfter: Boolean) {
        val prevReciter = _state.value.reciter
        _state.update { it.copy(reciter = reciter, playUrduAfter = playUrduAfter) }
        if (_state.value.isActive && prevReciter.id != reciter.id && _state.value.phase == AudioPhase.ARABIC) {
            startAyah(_state.value.currentIndex, AudioPhase.ARABIC)
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        if (mp.isPlaying) {
            mp.pause()
            _state.update { it.copy(isPlaying = false) }
        } else {
            mp.start()
            _state.update { it.copy(isPlaying = true) }
        }
    }

    fun toggleRepeatAyah() {
        _state.update { it.copy(repeatAyah = !it.repeatAyah) }
    }

    fun nextAyah() {
        val next = _state.value.currentIndex + 1
        if (next < playlist.size) {
            startAyah(next, AudioPhase.ARABIC)
        } else {
            stop()
        }
    }

    fun previousAyah() {
        val prev = (_state.value.currentIndex - 1).coerceAtLeast(0)
        startAyah(prev, AudioPhase.ARABIC)
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        val duration = _state.value.durationMs
        val target = if (duration > 0) positionMs.coerceIn(0, duration) else positionMs.coerceAtLeast(0)
        try {
            mp.seekTo(target)
            _state.update { it.copy(positionMs = target) }
        } catch (_: Exception) {
        }
    }

    fun skipBy(deltaMs: Int) {
        seekTo(_state.value.positionMs + deltaMs)
    }

    fun stop() {
        progressJob?.cancel()
        releasePlayer()
        _state.update {
            it.copy(
                isActive = false,
                isPlaying = false,
                isBuffering = false,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }
    }

    fun isSurahDownloaded(ayahs: List<Ayah>, reciterId: String): Boolean {
        if (ayahs.isEmpty()) return false
        return ayahs.all { cachedFile(reciterId, it.globalNumber).exists() }
    }

    fun downloadSurahOffline(
        surah: SurahInfo,
        ayahs: List<Ayah>,
        reciter: ReciterOption,
        includeUrdu: Boolean
    ) {
        if (downloadJob?.isActive == true) return
        downloadJob = scope.launch {
            val total = ayahs.size * if (includeUrdu) 2 else 1
            var completed = 0
            _state.update {
                it.copy(
                    downloadSurahId = surah.id,
                    downloadProgress = 0 to total,
                    errorMessage = null
                )
            }
            val success = withContext(Dispatchers.IO) {
                try {
                    for (ayah in ayahs) {
                        val arabicFile = cachedFile(reciter.id, ayah.globalNumber)
                        if (!arabicFile.exists()) {
                            downloadFile(reciter.audioUrl(ayah.globalNumber), arabicFile)
                        }
                        completed++
                        _state.update { it.copy(downloadProgress = completed to total) }

                        if (includeUrdu) {
                            val urduFile = cachedFile("ur.khan", ayah.globalNumber)
                            if (!urduFile.exists()) {
                                downloadFile(urduAudioUrl(ayah.globalNumber), urduFile)
                            }
                            completed++
                            _state.update { it.copy(downloadProgress = completed to total) }
                        }
                    }
                    true
                } catch (_: Exception) {
                    false
                }
            }
            _state.update {
                it.copy(
                    downloadSurahId = null,
                    downloadProgress = null,
                    errorMessage = if (success) null else "Offline download interrupted. Check connection."
                )
            }
        }
    }

    private fun startAyah(index: Int, phase: AudioPhase) {
        val ayah = playlist.getOrNull(index) ?: return
        val currentState = _state.value
        val source = when (phase) {
            AudioPhase.ARABIC -> {
                val cached = cachedFile(currentState.reciter.id, ayah.globalNumber)
                if (cached.exists()) cached.absolutePath else currentState.reciter.audioUrl(ayah.globalNumber)
            }
            AudioPhase.URDU -> {
                val cached = cachedFile("ur.khan", ayah.globalNumber)
                if (cached.exists()) cached.absolutePath else urduAudioUrl(ayah.globalNumber)
            }
        }

        progressJob?.cancel()
        releasePlayer()

        _state.update {
            it.copy(
                isActive = true,
                isBuffering = true,
                isPlaying = false,
                currentSurah = playlistSurah,
                currentAyah = ayah,
                currentIndex = index,
                phase = phase,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(source)
                setOnPreparedListener { prepared ->
                    prepared.start()
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = prepared.duration.coerceAtLeast(0)
                        )
                    }
                    startProgressTracker()
                }
                setOnCompletionListener {
                    scope.launch {
                        handleCompletion()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    scope.launch {
                        _state.update {
                            it.copy(
                                isBuffering = false,
                                isPlaying = false,
                                errorMessage = "Audio unavailable offline. Connect to internet or download Surah."
                            )
                        }
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = e.localizedMessage ?: "Failed to play audio"
                )
            }
        }
    }

    private fun handleCompletion() {
        val s = _state.value
        if (s.phase == AudioPhase.ARABIC && s.playUrduAfter) {
            startAyah(s.currentIndex, AudioPhase.URDU)
            return
        }
        if (s.repeatAyah) {
            startAyah(s.currentIndex, AudioPhase.ARABIC)
            return
        }
        val next = s.currentIndex + 1
        if (next < playlist.size) {
            startAyah(next, AudioPhase.ARABIC)
        } else {
            stop()
        }
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && mp.isPlaying) {
                    _state.update {
                        it.copy(
                            positionMs = mp.currentPosition.coerceAtLeast(0),
                            durationMs = mp.duration.coerceAtLeast(it.durationMs)
                        )
                    }
                }
                delay(250)
            }
        }
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    private fun cachedFile(folderId: String, globalNumber: Int): File {
        val dir = File(appContext.filesDir, "quran_audio/$folderId")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "$globalNumber.mp3")
    }

    private fun urduAudioUrl(globalAyahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio/64/ur.khan/$globalAyahNumber.mp3"

    private fun downloadFile(urlStr: String, target: File) {
        val temp = File(target.parentFile, "${target.name}.tmp")
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 20000
            requestMethod = "GET"
        }
        conn.inputStream.use { input ->
            FileOutputStream(temp).use { output ->
                input.copyTo(output)
            }
        }
        if (target.exists()) target.delete()
        temp.renameTo(target)
    }

    companion object {
        @Volatile
        private var INSTANCE: QuranAudioManager? = null

        fun getInstance(context: Context): QuranAudioManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: QuranAudioManager(context).also { INSTANCE = it }
            }
        }
    }
}
