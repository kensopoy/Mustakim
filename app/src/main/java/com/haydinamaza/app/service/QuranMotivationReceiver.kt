package com.haydinamaza.app.service

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.haydinamaza.app.MainActivity
import com.haydinamaza.app.R
import com.haydinamaza.app.data.AppPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class QuranMotivationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appCtx = context.applicationContext
                val prefs = AppPreferencesRepository(appCtx).preferencesFlow.first()
                if (!prefs.quranReminderEnabled) return@launch

                val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(appCtx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                } else true

                if (canNotify) {
                    AdhanScheduler.createNotificationChannels(appCtx)
                    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    val todayStr = fmt.format(Date())
                    val lastStr = prefs.quranLastReadDate

                    var title: String? = null
                    var body: String? = null

                    if (lastStr == todayStr && prefs.quranStreakDays >= 3) {
                        title = "Bravo! ${prefs.quranStreakDays} Gün Üst Üste Kur'an Virdi"
                        body = "Maşallah, virdine güzel devam ediyorsun! Allah kalbine nur, ömrüne bereket versin."
                    } else if (lastStr.isNotBlank() && lastStr != todayStr) {
                        val lastDate = runCatching { fmt.parse(lastStr) }.getOrNull()
                        val todayDate = runCatching { fmt.parse(todayStr) }.getOrNull()
                        if (lastDate != null && todayDate != null) {
                            val diffDays = TimeUnit.MILLISECONDS.toDays(todayDate.time - lastDate.time).toInt()
                            if (diffDays >= 2) {
                                title = "$diffDays Gündür Kur'an Okumadın"
                                body = "Günde birkaç ayet bile olsa kalbine şifa ve huzur olur. Haydi bugün virdine dönelim!"
                            }
                        }
                    }

                    if (title != null && body != null) {
                        val openPi = PendingIntent.getActivity(
                            appCtx,
                            9701,
                            Intent(appCtx, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            },
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        val notif = NotificationCompat.Builder(appCtx, AdhanScheduler.CHANNEL_ZIKIR)
                            .setSmallIcon(R.drawable.ic_notification_mosque)
                            .setContentTitle(title)
                            .setContentText(body)
                            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                            .setPriority(NotificationCompat.PRIORITY_HIGH)
                            .setAutoCancel(true)
                            .setContentIntent(openPi)
                            .build()
                        NotificationManagerCompat.from(appCtx).notify(9701, notif)
                    }
                }

                AdhanScheduler.scheduleDailyQuranCheck(appCtx)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
