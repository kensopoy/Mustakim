package com.haydinamaza.app.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import com.haydinamaza.app.R
import com.haydinamaza.app.model.AppSoundQuickMode
import com.haydinamaza.app.model.NotificationSoundMode
import com.haydinamaza.app.model.SilentModeBehavior

class AdhanAudioPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null

    private fun resolveAdhanResId(index: Int, isLong: Boolean): Int {
        val idx = index.coerceIn(1, 6)
        return if (isLong) {
            when (idx) {
                1 -> R.raw.adan1_full
                2 -> R.raw.adan2_full
                3 -> R.raw.adan3_full
                4 -> R.raw.adan4_full
                5 -> R.raw.adan5_full
                else -> R.raw.adan6_full
            }
        } else {
            when (idx) {
                1 -> R.raw.adan1
                2 -> R.raw.adan2
                3 -> R.raw.adan3
                4 -> R.raw.adan4
                5 -> R.raw.adan5
                else -> R.raw.adan6
            }
        }
    }

    fun playPreview(
        ringtoneUri: String,
        customAudioUri: String,
        mode: NotificationSoundMode,
        volume: Float,
        silentBehavior: SilentModeBehavior = SilentModeBehavior.RESPECT_SYSTEM,
        adhanIndex: Int = 1,
        quickMode: AppSoundQuickMode = AppSoundQuickMode.NORMAL,
        onComplete: () -> Unit = {}
    ): Boolean {
        stop()

        if (quickMode != AppSoundQuickMode.NORMAL) {
            onComplete()
            return false
        }
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val isSilent = audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL
        if (isSilent && silentBehavior == SilentModeBehavior.RESPECT_SYSTEM) {
            onComplete()
            return false
        }

        val usage = if (silentBehavior == SilentModeBehavior.ALARM_STREAM_IF_ALLOWED) {
            AudioAttributes.USAGE_ALARM
        } else {
            AudioAttributes.USAGE_MEDIA
        }

        return runCatching {
            val uriToPlay: Uri = when (mode) {
                NotificationSoundMode.SHORT_ADHAN -> {
                    val resId = resolveAdhanResId(adhanIndex, isLong = false)
                    Uri.parse("android.resource://${context.packageName}/$resId")
                }
                NotificationSoundMode.LONG_ADHAN -> {
                    val resId = resolveAdhanResId(adhanIndex, isLong = true)
                    Uri.parse("android.resource://${context.packageName}/$resId")
                }
                NotificationSoundMode.RINGTONE -> {
                    when {
                        ringtoneUri.isNotBlank() -> Uri.parse(ringtoneUri)
                        customAudioUri.isNotBlank() -> Uri.parse(customAudioUri)
                        else -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    }
                }
                NotificationSoundMode.CUSTOM_AUDIO -> {
                    if (customAudioUri.isNotBlank()) Uri.parse(customAudioUri)
                    else RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                }
                else -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            }

            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(usage)
                        .build()
                )
                setDataSource(context, uriToPlay)
                val rawV = volume.coerceIn(0.05f, 1f)
                val v = (rawV * rawV).coerceIn(0.02f, 1f)
                setOnCompletionListener {
                    stop()
                    onComplete()
                }
                prepare()
                setVolume(v, v)
                start()
            }
            mediaPlayer = player
            true
        }.getOrElse {
            stop()
            onComplete()
            false
        }
    }

    fun stop() {
        runCatching {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        mediaPlayer = null
    }
}
