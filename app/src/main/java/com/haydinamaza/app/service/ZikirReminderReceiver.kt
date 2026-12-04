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
import com.haydinamaza.app.model.ZikirPeriod

class ZikirReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }
        AdhanScheduler.createNotificationChannels(context.applicationContext)
        val periodName = intent.getStringExtra(AdhanScheduler.EXTRA_ZIKIR_PERIOD)
        val period = runCatching { ZikirPeriod.valueOf(periodName ?: "") }.getOrDefault(ZikirPeriod.MORNING)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AdhanScheduler.EXTRA_OPEN_TAB, "zikir")
            putExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_TITLE, period.displayName)
            putExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_MESSAGE, period.subtitle)
            putExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_SOURCE, "Sahih Sünnet Zikirleri")
        }
        val pi = PendingIntent.getActivity(
            context,
            period.ordinal + 20,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, AdhanScheduler.CHANNEL_ZIKIR)
            .setSmallIcon(R.drawable.ic_notification_mosque)
            .setContentTitle(period.displayName)
            .setContentText(period.subtitle)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        NotificationManagerCompat.from(context).notify(9200 + period.ordinal, notif)
    }
}
