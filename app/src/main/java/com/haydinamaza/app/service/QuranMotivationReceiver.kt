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

                    if ((lastStr == todayStr && prefs.quranStreakDays >= 2) || prefs.quranOpenCount >= 3) {
                        val praisePool = listOf(
                            "Rabbim Bu Amellerini Kabûl Etsin!" to "Maşallah, ${prefs.quranStreakDays.coerceAtLeast(1)} gündür virdine güzelce devam ediyorsun. Allah tilâvetini dergâhında makbul, ömrünü bereketli eylesin.",
                            "Allah Virdlerini Kabûl Eylesin!" to "Kur'an-ı Kerim ile meşguliyetin ne güzel! Rabbim okuduğun her harfi nûr, kalbine sekînet ve hidayet kılsın.",
                            "Maşallah, İstikamet Üzeresin!" to "${prefs.quranStreakDays.coerceAtLeast(1)} günlük Kur'an serinle gönlünü Kelâmullah ile şenlendiriyorsun. Allah sevabını kat kat arttırsın, virdini daim eylesin.",
                            "Ne Güzel Bir Meşgale!" to "Kur'an'la hemhâl olduğun bu güzel günler için Rabbimize hamdolsun. Allah seni Kur'an'ın ahlâkıyla ahlâklandırsın, amellerini kabûl buyursun.",
                            "Gönlüne Nûr, Ömrüne Bereket!" to "Düzenli tilâvetinle güzel bir örneklik sergiliyorsun. Rabbim Kur'an'ı dünya ve ahirette sana şefaatçi eylesin."
                        )
                        val pick = praisePool[(System.currentTimeMillis() / 86_400_000L).toInt().mod(praisePool.size)]
                        title = pick.first
                        body = pick.second
                    } else if (lastStr.isNotBlank() && lastStr != todayStr) {
                        val lastDate = runCatching { fmt.parse(lastStr) }.getOrNull()
                        val todayDate = runCatching { fmt.parse(todayStr) }.getOrNull()
                        if (lastDate != null && todayDate != null) {
                            val diffDays = TimeUnit.MILLISECONDS.toDays(todayDate.time - lastDate.time).toInt()
                            if (diffDays >= 2) {
                                val warnPool = listOf(
                                    "Sevgili Kardeşim, Virdlerini Aksatma" to "Birkaç gündür Kur'an-ı Kerim'den uzak kaldın. Günde birkaç ayet bile olsa kalbine şifâ, gönlüne nûr olur; haydi bugün virdine dönelim.",
                                    "Kur'an Kalbin Baharıdır" to "$diffDays gündür tilâvetin yarım kaldı. Az da olsa devamlı olan amel Allah katında çok kıymetlidir; bugün bir sayfa ile gönlünü aydınlat.",
                                    "Virdin Seni Bekliyor Kardeşim" to "Dünya meşgalesi arasında Kur'an'a vakit ayırmayı unutmayalım. Birkaç dakikalık tilâvetle gününe bereket ve huzur kat.",
                                    "Ruhuna Şifâ Vakti" to "$diffDays gündür Mushaf'ı açmadın. "Kur'an müminler için şifâ ve rahmettir" müjdesini hatırla, bugün birkaç ayetle istikametini tazele.",
                                    "Az da Olsa Devam Edelim" to "Virdine ara verdiğin $diffDays gün oldu. Kalbin pasını silen Kelâmullah ile bugün yeniden buluşmaya ne dersin?"
                                )
                                val pick = warnPool[(System.currentTimeMillis() / 86_400_000L).toInt().mod(warnPool.size)]
                                title = pick.first
                                body = pick.second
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
