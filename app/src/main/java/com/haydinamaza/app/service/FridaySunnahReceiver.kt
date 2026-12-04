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
import com.haydinamaza.app.model.AppSoundQuickMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class FridaySunnahReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appCtx = context.applicationContext
                val prefs = AppPreferencesRepository(appCtx).preferencesFlow.first()
                val isFriday = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
                val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(appCtx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                } else true

                if (isFriday && prefs.fridaySunnahReminderEnabled && prefs.appSoundQuickMode != AppSoundQuickMode.SILENT_ALL && canNotify) {
                    AdhanScheduler.createNotificationChannels(appCtx)
                    val openIntent = Intent(appCtx, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra(AdhanScheduler.EXTRA_OPEN_TAB, "friday_flash")
                    }
                    val pi = PendingIntent.getActivity(
                        appCtx,
                        9851,
                        openIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val notif = NotificationCompat.Builder(appCtx, AdhanScheduler.CHANNEL_ZIKIR)
                        .setSmallIcon(R.drawable.ic_notification_mosque)
                        .setContentTitle("CUMA GÜNÜ SÜNNETLERİ")
                        .setContentText("Gusül, Kehf Sûresi, salavat, icabet saati ve bugünün sünnetleri için dokunun.")
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .setContentIntent(pi)
                        .build()

                    NotificationManagerCompat.from(appCtx).notify(9851, notif)
                }

                AdhanScheduler.scheduleNextFridayNotification(appCtx)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
