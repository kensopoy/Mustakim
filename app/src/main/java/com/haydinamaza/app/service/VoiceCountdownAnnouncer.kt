package com.haydinamaza.app.service

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.haydinamaza.app.model.PrayerName
import java.util.Locale

class VoiceCountdownAnnouncer(context: Context) {

    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var pendingText: String? = null
    private var pendingVolume: Float = 0.85f
    private var pendingOnDone: (() -> Unit)? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                configureMaleTurkishVoice()
                isReady = true
                pendingText?.let { text ->
                    speakInternal(text, pendingVolume, pendingOnDone)
                    pendingText = null
                    pendingOnDone = null
                }
            }
        }
    }

    private fun configureMaleTurkishVoice() {
        val engine = tts ?: return
        engine.language = Locale("tr", "TR")

        val trVoices = runCatching {
            engine.voices?.filter { it.locale.language.equals("tr", ignoreCase = true) }
        }.getOrNull().orEmpty()

        val femaleHints = listOf("female", "woman", "kadin", "kadın", "efu", "tmf", "f00", "f01")
        val maleHints = listOf("ama", "tmc", "mfm", "male", "erkek", "man", "cem", "emre")

        val maleVoice = trVoices.firstOrNull { v ->
            val lower = v.name.lowercase(Locale.US)
            maleHints.any { lower.contains(it) } && femaleHints.none { lower.contains(it) }
        } ?: trVoices.firstOrNull { v ->
            val lower = v.name.lowercase(Locale.US)
            femaleHints.none { lower.contains(it) }
        }

        if (maleVoice != null) {
            engine.voice = maleVoice
            engine.setPitch(0.84f)
            engine.setSpeechRate(0.95f)
        } else {
            engine.setPitch(0.72f)
            engine.setSpeechRate(0.94f)
        }
    }

    fun playRawByName(resName: String, volume: Float, fallbackText: String = "", onComplete: () -> Unit = {}) {
        val resId = if (resName.isNotBlank()) {
            appContext.resources.getIdentifier(resName, "raw", appContext.packageName)
        } else 0
        if (resId != 0) {
            playSequence(listOf(resId), volume, onComplete)
        } else if (fallbackText.isNotBlank()) {
            speak(fallbackText, volume, onComplete)
        } else {
            onComplete()
        }
    }

    fun announcePrayerEntered(prayerName: String, volume: Float, onComplete: () -> Unit = {}) {
        val key = prayerSlug(prayerName)
        val resId = appContext.resources.getIdentifier("ent_$key", "raw", appContext.packageName)
        if (resId != 0) {
            playSequence(listOf(resId), volume, onComplete)
        } else {
            val spoken = spokenPrayerName(prayerName)
            val speech = if (key == "gunes") "Güneş doğuşu vakti girdi." else "$spoken namazı vakti girdi. Haydi namaza."
            speak(speech, volume, onComplete)
        }
    }

    fun announcePrayerReminder(prayerName: String, minutesBefore: Int, volume: Float, onComplete: () -> Unit = {}) {
        val key = prayerSlug(prayerName)
        val pRes = appContext.resources.getIdentifier("p_$key", "raw", appContext.packageName)
        val remRes = appContext.resources.getIdentifier("rem_$minutesBefore", "raw", appContext.packageName)
        if (pRes != 0 && remRes != 0) {
            playSequence(listOf(pRes, remRes), volume, onComplete)
        } else {
            val spoken = spokenPrayerName(prayerName)
            speak("$spoken namazına $minutesBefore dakika kaldı.", volume, onComplete)
        }
    }

    fun speakRemainingTime(
        prayerName: String,
        remainingMillis: Long,
        volume: Float,
        onComplete: () -> Unit = {}
    ) {
        val totalMin = ((remainingMillis + 59_999L) / 60_000L).coerceAtLeast(1L)
        val hours = totalMin / 60L
        val mins = totalMin % 60L

        // Eğer saat yoksa ve standart hatırlatma dakikalarındaysa doğrudan yerleşik doğal sesi çal
        if (hours == 0L && mins in listOf(5L, 10L, 15L, 20L, 30L)) {
            announcePrayerReminder(prayerName, mins.toInt(), volume, onComplete)
            return
        }

        val spokenName = spokenPrayerName(prayerName)
        val speech = when {
            hours > 0 && mins > 0 -> "$spokenName namazına $hours saat $mins dakika kaldı."
            hours > 0 -> "$spokenName namazına $hours saat kaldı."
            else -> "$spokenName namazına $mins dakika kaldı."
        }
        speak(speech, volume, onComplete)
    }

    private fun playSequence(resIds: List<Int>, volume: Float, onComplete: () -> Unit) {
        if (resIds.isEmpty()) {
            onComplete()
            return
        }
        releasePlayer()
        val vol = volume.coerceIn(0.1f, 1f)
        fun playAt(index: Int) {
            if (index >= resIds.size) {
                releasePlayer()
                onComplete()
                return
            }
            runCatching {
                val mp = MediaPlayer.create(appContext, resIds[index])
                if (mp == null) {
                    releasePlayer()
                    onComplete()
                    return
                }
                mediaPlayer = mp
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                mp.setVolume(vol, vol)
                mp.setOnCompletionListener {
                    playAt(index + 1)
                }
                mp.setOnErrorListener { _, _, _ ->
                    releasePlayer()
                    onComplete()
                    true
                }
                mp.start()
            }.onFailure {
                releasePlayer()
                onComplete()
            }
        }
        playAt(0)
    }

    private fun prayerSlug(prayerName: String): String {
        val lower = prayerName.lowercase(Locale("tr", "TR"))
        return when {
            lower.contains("sabah") || lower.contains("imsak") -> "sabah"
            lower.contains("güneş") || lower.contains("gunes") -> "gunes"
            lower.contains("öğle") || lower.contains("ogle") -> "ogle"
            lower.contains("ikindi") -> "ikindi"
            lower.contains("akşam") || lower.contains("aksam") -> "aksam"
            lower.contains("yatsı") || lower.contains("yatsi") -> "yatsi"
            else -> "ogle"
        }
    }

    private fun spokenPrayerName(prayerName: String): String {
        return if (prayerName.contains("Namazı", ignoreCase = true)) {
            prayerName.replace("Namazı", "").trim()
        } else prayerName
    }

    fun speak(text: String, volume: Float, onComplete: () -> Unit = {}) {
        if (!isReady) {
            pendingText = text
            pendingVolume = volume
            pendingOnDone = onComplete
            return
        }
        speakInternal(text, volume, onComplete)
    }

    private fun speakInternal(text: String, volume: Float, onComplete: (() -> Unit)?) {
        val engine = tts ?: run {
            onComplete?.invoke()
            return
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) { onComplete?.invoke() }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { onComplete?.invoke() }
        })
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0.1f, 1f))
        }
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "haydi_namaza_tts")
    }

    private fun releasePlayer() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    fun stop() {
        pendingText = null
        pendingOnDone = null
        releasePlayer()
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
