package com.haydinamaza.app.viewmodel

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import android.os.Bundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.haydinamaza.app.data.quranaudio.Moshaf
import com.haydinamaza.app.data.quranaudio.QuranAudioRepository
import com.haydinamaza.app.data.quranaudio.Reciter
import com.haydinamaza.app.data.quranaudio.SurahItem
import com.haydinamaza.app.service.QuranPlaybackService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class QuranAudioUiState(
    val isLoading: Boolean = true,
    val reciters: List<Reciter> = emptyList(),
    val suwar: List<SurahItem> = emptyList(),
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentSure: String = "",
    val currentReciter: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val downloadedKeys: Set<String> = emptySet(),
    val downloadingKey: String? = null,
    val activeMoshaf: Moshaf? = null,
    val activeSureNo: Int = 0,
    val error: String? = null
)

class QuranAudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = QuranAudioRepository(application)

    private val _uiState = MutableStateFlow(QuranAudioUiState())
    val uiState: StateFlow<QuranAudioUiState> = _uiState.asStateFlow()

    private var controller: MediaController? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            _uiState.update {
                it.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING,
                    durationMs = controller?.duration?.coerceAtLeast(0L) ?: 0L
                )
            }
        }

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            val sNo = mediaMetadata.extras?.getInt("sure_no") ?: 0
            _uiState.update {
                it.copy(
                    currentSure = mediaMetadata.title?.toString().orEmpty(),
                    currentReciter = mediaMetadata.artist?.toString().orEmpty(),
                    activeSureNo = if (sNo > 0) sNo else it.activeSureNo,
                    durationMs = controller?.duration?.coerceAtLeast(0L) ?: 0L
                )
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _uiState.update { it.copy(error = "Ses hatası: ${error.localizedMessage ?: "Bağlantı sorunu"}", isBuffering = false) }
        }
    }

    init {
        scanDownloadedFiles()
        loadCatalog()
        connectController()
        startPositionTicker()
    }

    private fun audioDir(): File = File(getApplication<Application>().filesDir, "quran_audio").apply { mkdirs() }

    private fun localFile(moshafId: Int, sureNo: Int): File = File(audioDir(), "${moshafId}_${sureNo}.mp3")

    private fun scanDownloadedFiles() {
        val keys = audioDir().listFiles()
            ?.filter { it.isFile && it.name.endsWith(".mp3") && it.length() > 1024L }
            ?.map { it.name.removeSuffix(".mp3") }
            ?.toSet()
            ?: emptySet()
        _uiState.update { it.copy(downloadedKeys = keys) }
    }

    private fun loadCatalog() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val recitersRes = repo.getReciters()
            val suwarRes = repo.getSuwar()

            _uiState.update {
                it.copy(
                    isLoading = false,
                    reciters = recitersRes.getOrDefault(emptyList()),
                    suwar = suwarRes.getOrDefault(emptyList()),
                    error = recitersRes.exceptionOrNull()?.message ?: suwarRes.exceptionOrNull()?.message
                )
            }

            launch {
                repo.refreshRecitersInBackground().onSuccess { fresh ->
                    _uiState.update { it.copy(reciters = fresh) }
                }
            }
            launch {
                repo.refreshSuwarInBackground().onSuccess { fresh ->
                    _uiState.update { it.copy(suwar = fresh) }
                }
            }
        }
    }

    private fun connectController() {
        viewModelScope.launch {
            runCatching {
                val app = getApplication<Application>()
                val token = SessionToken(app, ComponentName(app, QuranPlaybackService::class.java))
                val mc = MediaController.Builder(app, token).buildAsync().await()
                mc.addListener(playerListener)
                controller = mc
                _uiState.update {
                    it.copy(
                        isPlaying = mc.isPlaying,
                        currentSure = mc.mediaMetadata.title?.toString().orEmpty(),
                        currentReciter = mc.mediaMetadata.artist?.toString().orEmpty(),
                        durationMs = mc.duration.coerceAtLeast(0L),
                        positionMs = mc.currentPosition.coerceAtLeast(0L)
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(error = "Oynatıcıya bağlanılamadı: ${err.message}") }
            }
        }
    }

    private fun startPositionTicker() {
        viewModelScope.launch {
            while (isActive) {
                controller?.let { mc ->
                    _uiState.update {
                        it.copy(
                            positionMs = mc.currentPosition.coerceAtLeast(0L),
                            durationMs = mc.duration.coerceAtLeast(0L)
                        )
                    }
                }
                delay(500L)
            }
        }
    }

    fun playFirstReciterFirstSurah() {
        val state = _uiState.value
        val firstReciter = state.reciters.firstOrNull() ?: run {
            _uiState.update { it.copy(error = "Kâri listesi henüz yüklenmedi.") }
            return
        }
        val firstMoshaf = firstReciter.moshafs.firstOrNull() ?: return
        val firstSurahNo = firstMoshaf.surahIds.firstOrNull() ?: 1
        playSurah(firstReciter, firstMoshaf, firstSurahNo)
    }

    fun playSurah(reciter: Reciter, moshaf: Moshaf, sureNo: Int) {
        val mc = controller ?: return
        val surahs = repo.availableSurahs(moshaf, _uiState.value.suwar)
        if (surahs.isEmpty()) return

        val mediaItems = surahs.map { surah ->
            val f = localFile(moshaf.id, surah.id)
            val uriStr = if (f.exists() && f.length() > 1024L) Uri.fromFile(f).toString() else repo.buildAudioUrl(moshaf, surah.id)
            val meta = MediaMetadata.Builder()
                .setTitle("${surah.id}. ${surah.name}")
                .setArtist(reciter.name)
                .setAlbumTitle(moshaf.name)
                .setExtras(Bundle().apply { putInt("sure_no", surah.id) })
                .build()
            MediaItem.Builder()
                .setMediaId("${moshaf.id}_${surah.id}")
                .setUri(uriStr)
                .setMediaMetadata(meta)
                .build()
        }

        val startIndex = surahs.indexOfFirst { it.id == sureNo }.coerceAtLeast(0)
        _uiState.update { it.copy(error = null, activeMoshaf = moshaf, activeSureNo = sureNo) }
        mc.setMediaItems(mediaItems, startIndex, 0L)
        mc.prepare()
        mc.play()
    }

    fun togglePlayPause() {
        val mc = controller ?: return
        if (mc.isPlaying) mc.pause() else mc.play()
    }

    fun skipNext() {
        controller?.let { if (it.hasNextMediaItem()) it.seekToNextMediaItem() }
    }

    fun skipPrevious() {
        controller?.let { if (it.hasPreviousMediaItem()) it.seekToPreviousMediaItem() }
    }

    fun seekForward10s() {
        controller?.let {
            val target = (it.currentPosition + 10_000L).coerceAtMost(it.duration.coerceAtLeast(0L))
            it.seekTo(target)
        }
    }

    fun seekBack10s() {
        controller?.let {
            val target = (it.currentPosition - 10_000L).coerceAtLeast(0L)
            it.seekTo(target)
        }
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs.coerceAtLeast(0L))
    }

    fun setPlaybackSpeed(speed: Float) {
        val mc = controller ?: return
        mc.setPlaybackSpeed(speed)
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun downloadSurah(moshaf: Moshaf, sureNo: Int) {
        val key = "${moshaf.id}_${sureNo}"
        if (_uiState.value.downloadingKey == key) return
        viewModelScope.launch {
            _uiState.update { it.copy(downloadingKey = key, error = null) }
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val dest = localFile(moshaf.id, sureNo)
                    val tmp = File(dest.parentFile, dest.name + ".tmp")
                    val conn = (URL(repo.buildAudioUrl(moshaf, sureNo)).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 15000
                        readTimeout = 45000
                    }
                    try {
                        if (conn.responseCode !in 200..299) return@runCatching false
                        conn.inputStream.use { input ->
                            tmp.outputStream().use { out -> input.copyTo(out) }
                        }
                    } finally {
                        conn.disconnect()
                    }
                    if (dest.exists()) dest.delete()
                    tmp.renameTo(dest) && dest.length() > 1024L
                }.getOrDefault(false)
            }
            if (ok) {
                scanDownloadedFiles()
            } else {
                _uiState.update { it.copy(error = "Sure indirilemedi.") }
            }
            _uiState.update { it.copy(downloadingKey = null) }
        }
    }

    fun downloadCurrentSurah() {
        val m = _uiState.value.activeMoshaf ?: return
        val s = _uiState.value.activeSureNo
        if (s > 0) downloadSurah(m, s)
    }

    fun stopAndClear() {
        controller?.stop()
        controller?.clearMediaItems()
        _uiState.update { it.copy(isPlaying = false, currentSure = "", currentReciter = "", activeSureNo = 0) }
    }

    override fun onCleared() {
        controller?.removeListener(playerListener)
        controller?.release()
        controller = null
        super.onCleared()
    }
}
