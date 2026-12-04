package com.haydinamaza.app.service

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.haydinamaza.app.BuildConfig
import com.haydinamaza.app.R
import com.haydinamaza.app.data.AppPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class UpdateCheckReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appCtx = context.applicationContext
                val repo = AppPreferencesRepository(appCtx)
                val prefs = repo.preferencesFlow.first()
                val update = AppUpdateChecker.checkForUpdate(BuildConfig.VERSION_CODE)

                val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(appCtx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                } else true

                if (update != null && update.versionCode > prefs.notifiedUpdateVersionCode && canNotify) {
                    AdhanScheduler.createNotificationChannels(appCtx)
                    val downloadIntent = Intent(Intent.ACTION_VIEW, Uri.parse(update.apkUrl)).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    val pi = PendingIntent.getActivity(
                        appCtx,
                        9801,
                        downloadIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val notif = NotificationCompat.Builder(appCtx, AdhanScheduler.CHANNEL_ADHAN)
                        .setSmallIcon(R.drawable.ic_notification_mosque)
                        .setContentTitle("Yeni Güncelleme Geldi! Hayırlı Olsun! (v${update.versionName})")
                        .setContentText("İndirmek ve hemen güncellemek için dokunun.")
                        .setStyle(NotificationCompat.BigTextStyle().bigText("${update.notes}\n\nİndirmek ve güncellemek için dokunun."))
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .setContentIntent(pi)
                        .build()

                    NotificationManagerCompat.from(appCtx).notify(9801, notif)
                    repo.setNotifiedUpdateVersionCode(update.versionCode)
                }

                AdhanScheduler.schedulePeriodicUpdateCheck(appCtx)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
