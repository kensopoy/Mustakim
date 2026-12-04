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

class DailyLectureReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appCtx = context.applicationContext
                val prefs = AppPreferencesRepository(appCtx).preferencesFlow.first()
                if (!prefs.dailyLectureSuggestionEnabled) return@launch

                val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(appCtx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                } else true

                if (canNotify) {
                    HaydiFirebaseMessagingService.ensureChannel(appCtx)
                    val cachedVideos = com.haydinamaza.app.ui.screens.TevhidLectureFeedStore.getCachedVideos(appCtx)
                    val randomVideo = if (cachedVideos.isNotEmpty()) cachedVideos.random() else null
                    val openIntent = Intent(appCtx, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra(AdhanScheduler.EXTRA_OPEN_TAB, "lectures")
                        if (randomVideo != null) putExtra("extra_video_id", randomVideo.videoId)
                    }
                    val pi = PendingIntent.getActivity(
                        appCtx,
                        9410,
                        openIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val notif = NotificationCompat.Builder(appCtx, HaydiFirebaseMessagingService.CHANNEL_ANNOUNCEMENTS)
                        .setSmallIcon(R.drawable.ic_notification_mosque)
                        .setContentTitle("Günün Sohbeti ve İlmî Dersi")
                        .setContentText("Tevhid ve Sünnet kanalımızdaki güncel sohbet ve dersleri izlemek için dokunun.")
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setDefaults(NotificationCompat.DEFAULT_ALL)
                        .setAutoCancel(true)
                        .setContentIntent(pi)
                        .build()

                    NotificationManagerCompat.from(appCtx).notify(9410, notif)
                }

                AdhanScheduler.scheduleDailyLectureSuggestion(appCtx)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
