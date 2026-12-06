package com.haydinamaza.app.service

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.haydinamaza.app.MainActivity
import com.haydinamaza.app.R
import com.haydinamaza.app.data.AppPreferencesRepository
import com.haydinamaza.app.model.AppSoundQuickMode
import com.haydinamaza.app.model.NotificationSoundMode
import com.haydinamaza.app.model.SilentModeBehavior
import com.haydinamaza.app.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AdhanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.getBooleanExtra(AdhanScheduler.EXTRA_WIDGET_ONLY, false)) {
            WidgetUpdater.updateAll(context.applicationContext)
            return
        }
        val rawPrayerName = intent.getStringExtra(AdhanScheduler.EXTRA_PRAYER_NAME) ?: "Namaz"
        val isFriday = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.FRIDAY
        val prayerName = if (isFriday && rawPrayerName == "Öğle") "Cuma Vakti" else rawPrayerName
        val isReminder = intent.getBooleanExtra(AdhanScheduler.EXTRA_IS_REMINDER, false)
        val remMin = intent.getIntExtra(AdhanScheduler.EXTRA_REMINDER_MINUTES, 10)
        val isSunrise = intent.getBooleanExtra(AdhanScheduler.EXTRA_IS_SUNRISE, false)
        val triggerAtMs = intent.getLongExtra(AdhanScheduler.EXTRA_TRIGGER_AT_MS, 0L)
        val isDelayed = triggerAtMs <= 0L || (System.currentTimeMillis() - triggerAtMs) > 2 * 60_000L

        val (channelId, title, text) = when {
            isSunrise -> Triple(AdhanScheduler.CHANNEL_REMINDER, "Güneş Doğuşu Hatırlatması", "Güneş doğuşu vakti girdi.")
            isReminder -> Triple(AdhanScheduler.CHANNEL_REMINDER, "$prayerName Vaktine $remMin Dakika Kaldı", "$prayerName namazı için hazırlanabilirsiniz.")
            else -> Triple(AdhanScheduler.CHANNEL_ADHAN, "$prayerName Vakti Girdi", "Müstakim $prayerName vakti girdi.")
        }

        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true

        if (canNotify) {
            val notifId = (prayerName + isReminder + isSunrise).hashCode()
            val silencePi = AlertSilenceManager.createSilencePendingIntent(context, requestCode = 9901)
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentPi = PendingIntent.getActivity(context, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val promptIntent = Intent(context, PrayerSilentPromptActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("prayer_name", prayerName)
                putExtra("is_reminder", isReminder)
                putExtra("rem_min", remMin)
            }
            val fullScreenPi = PendingIntent.getActivity(context, notifId and 0x7FFF, promptIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notification_mosque)
                .setContentTitle(title)
                .setContentText(if (!isSunrise) "$text Uygulamayı sessize almak ister misiniz?" else text)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setAutoCancel(true)
                .setContentIntent(contentPi)
                .apply { if (!AlertSilenceManager.isSilentPromptHidden(context)) setFullScreenIntent(fullScreenPi, true) }
                .setDeleteIntent(silencePi)
                .addAction(android.R.drawable.ic_lock_silent_mode, "Sustur", silencePi)

            if (!isSunrise) {
                builder.addAction(0, "30 dk Sessiz", PrayerSilentHelper.createActionPendingIntent(context, 30, 9941))
                builder.addAction(0, "1 Saat Sessiz", PrayerSilentHelper.createActionPendingIntent(context, 60, 9942))
            }

            NotificationManagerCompat.from(context).notify(notifId, builder.build())
        }

        WidgetUpdater.updateAll(context.applicationContext)

        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Mustakim:AdhanAlarm").apply {
            acquire(35_000L)
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = AppPreferencesRepository(context.applicationContext).preferencesFlow.first()
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                val ringerMode = audioManager.ringerMode
                val delayedNow = triggerAtMs <= 0L || (System.currentTimeMillis() - triggerAtMs) > 2 * 60_000L
                val diagSp = context.applicationContext.getSharedPreferences("mustakim_alarm_diag", Context.MODE_PRIVATE)
                val tsFmt = java.text.SimpleDateFormat("dd.MM HH:mm:ss", java.util.Locale("tr", "TR")).format(java.util.Date())
                val prevLog = diagSp.getString("log", "") ?: ""
                val entry = "$tsFmt | $prayerName | mod=${prefs.notificationSoundMode.name} | rem=$isReminder | gecikme=$delayedNow"
                diagSp.edit().putString("log", (listOf(entry) + prevLog.lines().filter { it.isNotBlank() }).take(12).joinToString("\n")).apply()

                if (isDelayed || delayedNow || AlertSilenceManager.shouldSuppressAlert(context.applicationContext, isReminder) || ringerMode == AudioManager.RINGER_MODE_SILENT || prefs.appSoundQuickMode == AppSoundQuickMode.SILENT_ALL) {
                    return@launch
                }
                if (ringerMode == AudioManager.RINGER_MODE_VIBRATE || prefs.appSoundQuickMode == AppSoundQuickMode.VIBRATE_ONLY) {
                    RingerModeSyncReceiver.vibrateAlert(context.applicationContext)
                    return@launch
                }

                val notifId = (prayerName + isReminder + isSunrise).hashCode()
                when (prefs.notificationSoundMode) {
                    NotificationSoundMode.VOICE_COUNTDOWN -> {
                        val announcer = VoiceCountdownAnnouncer(context.applicationContext)
                        AlertSilenceManager.beginSession(context.applicationContext, notificationId = notifId, announcer = announcer)
                        if (!AlertSilenceManager.isSilentPromptHidden(context)) {
                            runCatching {
                                context.startActivity(Intent(context, PrayerSilentPromptActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    putExtra("prayer_name", prayerName)
                                    putExtra("is_reminder", isReminder)
                                    putExtra("rem_min", remMin)
                                })
                            }
                        }
                        var completed = false
                        when {
                            isSunrise -> announcer.announcePrayerEntered("Güneş", prefs.appAudioVolume) { completed = true }
                            isReminder -> announcer.announcePrayerReminder(prayerName, remMin, prefs.appAudioVolume) { completed = true }
                            else -> announcer.announcePrayerEntered(prayerName, prefs.appAudioVolume) { completed = true }
                        }
                        var waited = 0L
                        while (!completed && !AlertSilenceManager.isSilenced && waited < 12_000L) {
                            delay(250L)
                            waited += 250L
                        }
                        announcer.shutdown()
                        AlertSilenceManager.endSession()
                    }
                    NotificationSoundMode.SHORT_ADHAN -> {
                        val player = AdhanAudioPlayer(context.applicationContext)
                        AlertSilenceManager.beginSession(context.applicationContext, notificationId = notifId, adhanPlayer = player)
                        var completed = false
                        val started = player.playPreview(
                            ringtoneUri = prefs.selectedRingtoneUri,
                            customAudioUri = prefs.customAudioUri,
                            mode = prefs.notificationSoundMode,
                            volume = prefs.appAudioVolume,
                            silentBehavior = prefs.silentModeBehavior,
                            adhanIndex = prefs.selectedAdhanIndex,
                            quickMode = prefs.appSoundQuickMode,
                            onComplete = { completed = true }
                        )
                        if (started) {
                            if (!AlertSilenceManager.isSilentPromptHidden(context)) {
                                runCatching {
                                    context.startActivity(Intent(context, PrayerSilentPromptActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                        putExtra("prayer_name", prayerName)
                                        putExtra("is_reminder", isReminder)
                                        putExtra("rem_min", remMin)
                                    })
                                }
                            }
                            val maxWaitMs = 30_000L
                            var waited = 0L
                            while (!completed && !AlertSilenceManager.isSilenced && waited < maxWaitMs) {
                                delay(250L)
                                waited += 250L
                            }
                        }
                        player.stop()
                        AlertSilenceManager.endSession()
                    }
                }
            } finally {
                runCatching { if (wakeLock.isHeld) wakeLock.release() }
                pendingResult.finish()
            }
        }
    }
}
