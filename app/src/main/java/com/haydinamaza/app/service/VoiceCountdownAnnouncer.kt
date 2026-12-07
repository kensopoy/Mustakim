package com.haydinamaza.app.service

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import java.util.Locale

class VoiceCountdownAnnouncer(context: Context) {

    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null

    fun playRawByName(resName: String, volume: Float, fallbackText: String = "", onComplete: () -> Unit = {}) {
        val resId = if (resName.isNotBlank()) {
            appContext.resources.getIdentifier(resName, "raw", appContext.packageName)
        } else 0
        if (resId != 0) {
            playSequence(listOf(resId), volume, onComplete)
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
            onComplete()
        }
    }

    fun announcePrayerReminder(prayerName: String, minutesBefore: Int, volume: Float, onComplete: () -> Unit = {}) {
        if (minutesBefore in listOf(5, 10, 15, 20, 30)) {
            val key = prayerSlug(prayerName)
            val pRes = appContext.resources.getIdentifier("p_$key", "raw", appContext.packageName)
            val remRes = appContext.resources.getIdentifier("rem_$minutesBefore", "raw", appContext.packageName)
            val list = buildList {
                if (pRes != 0) add(pRes)
                if (remRes != 0) add(remRes)
            }
            if (list.isNotEmpty()) {
                playSequence(list, volume, onComplete)
            } else {
                onComplete()
            }
        } else {
            speakRemainingTime(prayerName, minutesBefore.coerceAtLeast(1) * 60_000L, volume, onComplete)
        }
    }

    fun speakRemainingTime(
        prayerName: String,
        remainingMillis: Long,
        volume: Float,
        onComplete: () -> Unit = {}
    ) {
        val totalMin = ((remainingMillis + 59_999L) / 60_000L).coerceAtLeast(1L)

        val key = prayerSlug(prayerName)
        val pRes = appContext.resources.getIdentifier("p_$key", "raw", appContext.packageName)
        val seq = mutableListOf<Int>()
        if (pRes != 0) seq.add(pRes)

        if (totalMin < 60L) {
            // 59 dakika ve altı: doğrudan dakika olarak söylenir (ör. "56 dakika kaldı")
            val mInt = totalMin.toInt().coerceIn(1, 59)
            val mRes = appContext.resources.getIdentifier("num_$mInt", "raw", appContext.packageName)
            val dkRes = appContext.resources.getIdentifier("unit_dk_kaldi", "raw", appContext.packageName)
            if (mRes != 0) seq.add(mRes)
            if (dkRes != 0) seq.add(dkRes)
        } else {
            // 60 dakika ve üzeri: saat ve varsa dakika (ör. "1 saat kaldı" veya "1 saat 10 dakika kaldı")
            val hours = (totalMin / 60L).toInt().coerceIn(1, 23)
            val mins = (totalMin % 60L).toInt().coerceIn(0, 59)
            val hRes = appContext.resources.getIdentifier("num_$hours", "raw", appContext.packageName)
            if (mins == 0) {
                val saatKaldiRes = appContext.resources.getIdentifier("unit_saat_kaldi", "raw", appContext.packageName)
                if (hRes != 0 && saatKaldiRes != 0) {
                    seq.add(hRes)
                    seq.add(saatKaldiRes)
                }
            } else {
                val saatRes = appContext.resources.getIdentifier("unit_saat", "raw", appContext.packageName)
                if (hRes != 0 && saatRes != 0) {
                    seq.add(hRes)
                    seq.add(saatRes)
                }
                val mRes = appContext.resources.getIdentifier("num_$mins", "raw", appContext.packageName)
                val dkRes = appContext.resources.getIdentifier("unit_dk_kaldi", "raw", appContext.packageName)
                if (mRes != 0) seq.add(mRes)
                if (dkRes != 0) seq.add(dkRes)
            }
        }

        if (seq.isNotEmpty()) {
            playSequence(seq, volume, onComplete)
        } else {
            onComplete()
        }
    }

    private fun playSequence(resIds: List<Int>, volume: Float, onComplete: () -> Unit) {
        if (resIds.isEmpty()) {
            onComplete()
            return
        }
        releasePlayer()
        val rawVol = volume.coerceIn(0.05f, 1f)
        val vol = (rawVol * rawVol).coerceIn(0.02f, 1f)

        fun playAt(index: Int) {
            if (index >= resIds.size) {
                releasePlayer()
                onComplete()
                return
            }
            runCatching {
                val uri = Uri.parse("android.resource://${appContext.packageName}/${resIds[index]}")
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    setDataSource(appContext, uri)
                    prepare()
                    setVolume(vol, vol)
                    setOnCompletionListener { finishedMp ->
                        runCatching { finishedMp.release() }
                        if (mediaPlayer === finishedMp) mediaPlayer = null
                        playAt(index + 1)
                    }
                    setOnErrorListener { _, _, _ ->
                        releasePlayer()
                        onComplete()
                        true
                    }
                    start()
                }
                mediaPlayer = mp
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

    fun speak(text: String, volume: Float, onComplete: () -> Unit = {}) {
        // TTS tamamen devre dışı; yalnızca erkek ses dosyaları çalınır
        onComplete()
    }

    private fun releasePlayer() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    fun setLiveVolume(volume: Float) {
        val rawVol = volume.coerceIn(0.05f, 1f)
        val vol = (rawVol * rawVol).coerceIn(0.02f, 1f)
        runCatching { mediaPlayer?.setVolume(vol, vol) }
    }

    fun stop() {
        releasePlayer()
    }

    fun shutdown() {
        stop()
    }
}
