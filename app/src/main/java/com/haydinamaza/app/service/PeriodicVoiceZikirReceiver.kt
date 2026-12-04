package com.haydinamaza.app.service

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.haydinamaza.app.R
import com.haydinamaza.app.data.AppPreferencesRepository
import com.haydinamaza.app.model.SilentModeBehavior
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class PeriodicVoiceZikirReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val isTest = intent.getBooleanExtra(AdhanScheduler.EXTRA_IS_TEST, false)
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appCtx = context.applicationContext
                val prefs = AppPreferencesRepository(appCtx).preferencesFlow.first()
                if (!isTest && !prefs.periodicVoiceZikirEnabled) return@launch

                val cal = Calendar.getInstance()
                val hour = cal.get(Calendar.HOUR_OF_DAY)
                val inDaytime = hour in 7..22

                if (isTest || inDaytime) {
                    val audioManager = appCtx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    val ringerMode = audioManager.ringerMode
                    val isSilentMode = ringerMode == AudioManager.RINGER_MODE_SILENT ||
                        prefs.appSoundQuickMode == com.haydinamaza.app.model.AppSoundQuickMode.SILENT_ALL
                    val isVibrateMode = ringerMode == AudioManager.RINGER_MODE_VIBRATE ||
                        prefs.appSoundQuickMode == com.haydinamaza.app.model.AppSoundQuickMode.VIBRATE_ONLY

                    if (isVibrateMode && !isSilentMode) {
                        RingerModeSyncReceiver.vibrateAlert(appCtx)
                    } else if (!isSilentMode) {
                        val sp = appCtx.getSharedPreferences("haydi_periodic_zikir", Context.MODE_PRIVATE)
                        val idx = sp.getInt("idx", 0)
                        val clips = listOf(
                            R.raw.z_rem_subhanallah,
                            R.raw.z_rem_elhamdulillah,
                            R.raw.z_rem_tehlil,
                            R.raw.z_rem_tekbir,
                            R.raw.z_rem_salavat
                        )
                        val titles = listOf("Subhanallah", "Elhamdülillah", "Lâ ilâhe illallah", "Allahu Ekber", "Salavat-ı Şerife")
                        val clipIdx = idx % clips.size
                        val resId = clips[clipIdx]
                        val clipTitle = titles[clipIdx]
                        sp.edit().putInt("idx", (idx + 1) % clips.size).apply()

                        val notifId = 9902
                        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            ContextCompat.checkSelfPermission(appCtx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                        } else true

                        if (canNotify) {
                            AdhanScheduler.createNotificationChannels(appCtx)
                            val silencePi = AlertSilenceManager.createSilencePendingIntent(appCtx, requestCode = 9902)
                            val notif = NotificationCompat.Builder(appCtx, AdhanScheduler.CHANNEL_ZIKIR)
                                .setSmallIcon(R.drawable.ic_notification_mosque)
                                .setContentTitle("Sesli Zikir Hatırlatması")
                                .setContentText(clipTitle)
                                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                                .setPriority(NotificationCompat.PRIORITY_HIGH)
                                .setAutoCancel(true)
                                .setDeleteIntent(silencePi)
                                .addAction(android.R.drawable.ic_lock_silent_mode, "Sustur", silencePi)
                                .build()
                            NotificationManagerCompat.from(appCtx).notify(notifId, notif)
                        }

                        var mp: MediaPlayer? = null
                        var completed = false
                        runCatching {
                            mp = MediaPlayer.create(appCtx, resId)
                            mp?.setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                    .build()
                            )
                            val vol = prefs.appAudioVolume.coerceIn(0.1f, 1f)
                            mp?.setVolume(vol, vol)
                            mp?.setOnCompletionListener { completed = true }
                            AlertSilenceManager.beginSession(appCtx, notificationId = notifId, mediaPlayer = mp)
                            mp?.start()
                        }
                        var waited = 0L
                        while (!completed && !AlertSilenceManager.isSilenced && waited < 9500L) {
                            delay(250L)
                            waited += 250L
                        }
                        runCatching { mp?.stop() }
                        runCatching { mp?.release() }
                        if (canNotify) {
                            runCatching { NotificationManagerCompat.from(appCtx).cancel(notifId) }
                        }
                        AlertSilenceManager.endSession()
                    }
                }

                if (!isTest) {
                    AdhanScheduler.scheduleNextPeriodicVoiceZikir(appCtx, prefs.periodicVoiceZikirMinutes)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
