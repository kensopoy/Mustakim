package com.haydinamaza.app.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.haydinamaza.app.MainActivity
import com.haydinamaza.app.R

class HaydiFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val data = remoteMessage.data
        val title = data["title"] ?: remoteMessage.notification?.title ?: "Mustakim"
        val body = data["body"] ?: data["message"] ?: remoteMessage.notification?.body ?: ""
        val explicitUrl = data["youtube_url"] ?: data["url"] ?: data["link"]
        val detectedUrl = explicitUrl ?: extractUrlFromText(body)

        if (body.isBlank() && detectedUrl.isNullOrBlank()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        ensureChannel(applicationContext)

        val tapIntent = if (!detectedUrl.isNullOrBlank()) {
            Intent(Intent.ACTION_VIEW, Uri.parse(detectedUrl)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        } else {
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_TITLE, title)
                putExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_MESSAGE, body)
                putExtra(AdhanScheduler.EXTRA_ZIKIR_POPUP_SOURCE, "Duyuru")
            }
        }

        val reqCode = (System.currentTimeMillis() % 100000L).toInt() + 5000
        val pi = PendingIntent.getActivity(
            this,
            reqCode,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(this, CHANNEL_ANNOUNCEMENTS)
            .setSmallIcon(R.drawable.ic_notification_mosque)
            .setContentTitle(title)
            .setContentText(body.ifBlank { "Yeni video duyurusu için dokunun" })
            .setStyle(NotificationCompat.BigTextStyle().bigText(body.ifBlank { detectedUrl }))
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        NotificationManagerCompat.from(this).notify(reqCode, notif)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    private fun extractUrlFromText(text: String): String? {
        val regex = Regex("https?://\\S+")
        return regex.find(text)?.value?.trimEnd('.', ',', ')', ']')
    }

    companion object {
        const val CHANNEL_ANNOUNCEMENTS = "haydi_namaza_duyuru_v1"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val ch = NotificationChannel(
                    CHANNEL_ANNOUNCEMENTS,
                    "Duyurular ve Video Bildirimleri",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Firebase üzerinden gönderilen duyuru ve YouTube video bildirimleri"
                    enableVibration(true)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                nm.createNotificationChannel(ch)
            }
        }
    }
}
