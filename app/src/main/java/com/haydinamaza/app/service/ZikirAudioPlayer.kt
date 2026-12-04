package com.haydinamaza.app.service

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.haydinamaza.app.model.ZikirListenLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class ZikirPlaybackState(
    val activeZikirId: String? = null,
    val activeLanguage: ZikirListenLanguage? = null,
    val remainingRepeats: Int = 0,
    val isSpeaking: Boolean = false
)

class ZikirAudioPlayer(context: Context) {

    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    private val _state = MutableStateFlow(ZikirPlaybackState())
    val state: StateFlow<ZikirPlaybackState> = _state.asStateFlow()

    private var currentArabic: String = ""
    private var currentLatin: String = ""
    private var currentTurkish: String = ""
    private var currentLanguage: ZikirListenLanguage = ZikirListenLanguage.ARABIC
    private var currentVolume: Float = 0.85f

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
            }
        }
    }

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
        currentArabic = arabicText
        currentLatin = transliterationFallback
        currentTurkish = turkishMeaning
        currentLanguage = language
        currentVolume = volume.coerceIn(0.1f, 1f)
        _state.value = ZikirPlaybackState(
            activeZikirId = zikirId,
            activeLanguage = language,
            remainingRepeats = repeats.coerceAtLeast(1),
            isSpeaking = true
        )

        val rawResId = resolveRawResId(zikirId, language)
        if (rawResId != 0) {
            playRawOnce(rawResId)
        } else if (isTtsReady) {
            speakTtsOnce()
        } else {
            _state.value = ZikirPlaybackState()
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
                if (isTtsReady) speakTtsOnce() else _state.value = ZikirPlaybackState()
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
            if (isTtsReady) speakTtsOnce() else _state.value = ZikirPlaybackState()
        }
    }

    private fun speakTtsOnce() {
        val engine = tts ?: run {
            stop()
            return
        }
        val trLocale = Locale("tr", "TR")
        val arLocale = Locale("ar", "SA")
        val (_, textToSpeak) = when (currentLanguage) {
            ZikirListenLanguage.ARABIC -> {
                val res = engine.setLanguage(arLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(trLocale)
                    trLocale to currentLatin
                } else {
                    arLocale to currentArabic
                }
            }
            ZikirListenLanguage.LATIN -> {
                engine.setLanguage(trLocale)
                trLocale to currentLatin
            }
            ZikirListenLanguage.TURKISH -> {
                engine.setLanguage(trLocale)
                trLocale to currentTurkish
            }
        }
        engine.setPitch(0.75f)
        engine.setSpeechRate(0.88f)
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                val cur = _state.value
                val nextRep = cur.remainingRepeats - 1
                if (cur.isSpeaking && nextRep > 0) {
                    _state.value = cur.copy(remainingRepeats = nextRep)
                    speakTtsOnce()
                } else {
                    _state.value = ZikirPlaybackState()
                }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _state.value = ZikirPlaybackState()
            }
        })
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, currentVolume)
        }
        engine.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, params, "zikir_tts_${_state.value.activeZikirId}")
    }

    private fun releasePlayer() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun stop() {
        releasePlayer()
        runCatching { tts?.stop() }
        _state.value = ZikirPlaybackState()
    }

    fun shutdown() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
