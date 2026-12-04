package com.haydinamaza.app.service

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.haydinamaza.app.MainActivity
import com.haydinamaza.app.R
import com.haydinamaza.app.data.AppPreferencesRepository
import com.haydinamaza.app.data.ZikirCatalog
import com.haydinamaza.app.model.ZikirNotificationDisplayMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class ZikirVirtueReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val isTest = intent.getBooleanExtra(AdhanScheduler.EXTRA_IS_TEST, false)
        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                AdhanScheduler.createNotificationChannels(context.applicationContext)
                val prefs = AppPreferencesRepository(context.applicationContext).preferencesFlow.first()
                if (!isTest && !prefs.zikirVirtueEnabled) return@launch

                val cal = Calendar.getInstance()
                val hour = cal.get(Calendar.HOUR_OF_DAY)
                if (canNotify && (isTest || hour in 7..22)) {
                    val reminders = ZikirCatalog.virtueReminders
                    val idx = ((System.currentTimeMillis() / 1000L) % reminders.size).toInt()
                    val item = reminders[idx]
                    val mode = prefs.zikirVirtueDisplayMode

                    val openIntent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_TITLE, item.title)
                        putExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_MESSAGE, item.message)
                        putExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_SOURCE, item.source)
                        putExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_DISPLAY_MODE, mode.name)
                        putExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_AUDIO_RES, "v_rem_$idx")
                    }
                    val pi = PendingIntent.getActivity(
                        context,
                        9305,
                        openIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val builder = NotificationCompat.Builder(context, AdhanScheduler.CHANNEL_ZIKIR)
                        .setSmallIcon(R.drawable.ic_notification_mosque)
                        .setContentTitle(item.title)
                        .setContentText("${item.message} (${item.source})")
                        .setStyle(NotificationCompat.BigTextStyle().bigText("${item.message}\n\nKaynak: ${item.source}"))
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setCategory(NotificationCompat.CATEGORY_REMINDER)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setDefaults(NotificationCompat.DEFAULT_ALL)
                        .setAutoCancel(true)
                        .setContentIntent(pi)

                    if (mode != ZikirNotificationDisplayMode.TOP_BANNER) {
                        builder.setFullScreenIntent(pi, true)
                    }

                    NotificationManagerCompat.from(context).notify(9305, builder.build())

                    // Diğer uygulamaların üzerinde gösterme izni varsa en önde/üstte aç
                    if (mode != ZikirNotificationDisplayMode.TOP_BANNER) {
                        val canOverlay = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)
                        if (canOverlay) {
                            runCatching { context.startActivity(openIntent) }
                        }
                    }
                }

                if (!isTest) {
                    AdhanScheduler.scheduleNextVirtueReminder(context.applicationContext, prefs.zikirVirtueIntervalHours)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
