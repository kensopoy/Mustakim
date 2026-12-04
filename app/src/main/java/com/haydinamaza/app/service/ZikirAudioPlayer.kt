package com.haydinamaza.app.service

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.widget.Toast
import com.haydinamaza.app.model.ZikirListenLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ZikirPlaybackState(
    val activeZikirId: String? = null,
    val activeLanguage: ZikirListenLanguage? = null,
    val remainingRepeats: Int = 0,
    val isSpeaking: Boolean = false
)

class ZikirAudioPlayer(context: Context) {

    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null

    private val _state = MutableStateFlow(ZikirPlaybackState())
    val state: StateFlow<ZikirPlaybackState> = _state.asStateFlow()

    private var currentVolume: Float = 0.85f

    fun playZikir(
        zikirId: String,
        arabicText: String,
        transliterationFallback: String,
        turkishMeaning: String = transliterationFallback,
        language: ZikirListenLanguage = ZikirListenLanguage.ARABIC,
        repeats: Int = 1,
        volume: Float = 0.85f
    ) {
        if (_state.value.isSpeaking &&
            _state.value.activeZikirId == zikirId &&
            _state.value.activeLanguage == language
        ) {
            stop()
            return
        }
        stop()
        currentVolume = volume.coerceIn(0.1f, 1f)
        val rawResId = resolveRawResId(zikirId, language)
        if (rawResId != 0) {
            _state.value = ZikirPlaybackState(
                activeZikirId = zikirId,
                activeLanguage = language,
                remainingRepeats = repeats.coerceAtLeast(1),
                isSpeaking = true
            )
            playRawOnce(rawResId)
        } else {
            _state.value = ZikirPlaybackState()
            Toast.makeText(appContext, "Bu zikir için kayıtlı erkek ses dosyası bulunmuyor.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resolveRawResId(zikirId: String, language: ZikirListenLanguage): Int {
        val canonicalId = when (zikirId) {
            "evening_seyyidul_istigfar" -> "morning_seyyidul_istigfar"
            "evening_bismillahillezi" -> "morning_bismillahillezi"
            "evening_subhanallahi_100" -> "morning_subhanallahi_100"
            "morning_tehlil_10" -> "ap_tehlil"
            else -> zikirId
        }
        val suffix = when (language) {
            ZikirListenLanguage.ARABIC -> "ar"
            ZikirListenLanguage.LATIN -> "la"
            ZikirListenLanguage.TURKISH -> "tr"
        }
        val resName = "z_${canonicalId}_${suffix}"
        return appContext.resources.getIdentifier(resName, "raw", appContext.packageName)
    }

    private fun playRawOnce(resId: Int) {
        releasePlayer()
        runCatching {
            val mp = MediaPlayer.create(appContext, resId)
            if (mp == null) {
                _state.value = ZikirPlaybackState()
                return
            }
            mediaPlayer = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            mp.setVolume(currentVolume, currentVolume)
            mp.setOnCompletionListener {
                val cur = _state.value
                val nextRep = cur.remainingRepeats - 1
                if (cur.isSpeaking && nextRep > 0) {
                    _state.value = cur.copy(remainingRepeats = nextRep)
                    playRawOnce(resId)
                } else {
                    releasePlayer()
                    _state.value = ZikirPlaybackState()
                }
            }
            mp.setOnErrorListener { _, _, _ ->
                releasePlayer()
                _state.value = ZikirPlaybackState()
                true
            }
            mp.start()
        }.onFailure {
            releasePlayer()
            _state.value = ZikirPlaybackState()
        }
    }

    private fun releasePlayer() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    fun stop() {
        releasePlayer()
        _state.value = ZikirPlaybackState()
    }

    fun shutdown() {
        stop()
    }
}
