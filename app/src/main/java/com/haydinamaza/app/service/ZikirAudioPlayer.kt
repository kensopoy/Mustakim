package com.haydinamaza.app.service

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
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
        val rawV = volume.coerceIn(0.05f, 1f)
        currentVolume = (rawV * rawV).coerceIn(0.02f, 1f)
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
            "evening_seyyidul_istigfar", "taybe_s5" -> "morning_seyyidul_istigfar"
            "evening_bismillahillezi", "taybe_s11", "taybe_a5" -> "morning_bismillahillezi"
            "evening_subhanallahi_100", "taybe_s13", "taybe_a6" -> "morning_subhanallahi_100"
            "morning_tehlil_10", "taybe_s14", "khd_122" -> "ap_tehlil"
            "taybe_s3", "taybe_s4" -> "morning_asbahna"
            "taybe_s12" -> "morning_raditu"
            "taybe_a2", "taybe_a3" -> "evening_emseyna"
            "taybe_a4" -> "evening_euzu_bikelimatillah"
            "khd_78" -> "adhan_after"
            "khd_111" -> "morning_seyyidul_istigfar"
            "khd_120" -> "tx_1"
            "khd_127" -> "food_after"
            else -> zikirId
        }
        val suffix = when (language) {
            ZikirListenLanguage.ARABIC -> "ar"
            ZikirListenLanguage.LATIN -> "la"
            ZikirListenLanguage.TURKISH -> "tr"
        }
        val primary = appContext.resources.getIdentifier("z_${canonicalId}_${suffix}", "raw", appContext.packageName)
        if (primary != 0) return primary
        if (language == ZikirListenLanguage.LATIN) {
            val arFallback = appContext.resources.getIdentifier("z_${canonicalId}_ar", "raw", appContext.packageName)
            if (arFallback != 0) return arFallback
        }
        val trFallback = appContext.resources.getIdentifier("z_${canonicalId}_tr", "raw", appContext.packageName)
        if (trFallback != 0) return trFallback
        return 0
    }

    private fun playRawOnce(resId: Int) {
        releasePlayer()
        runCatching {
            val uri = Uri.parse("android.resource://${appContext.packageName}/$resId")
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(appContext, uri)
                prepare()
                setVolume(currentVolume, currentVolume)
                setOnCompletionListener {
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
                setOnErrorListener { _, _, _ ->
                    releasePlayer()
                    _state.value = ZikirPlaybackState()
                    true
                }
                start()
            }
            mediaPlayer = mp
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
