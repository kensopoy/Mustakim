package com.haydinamaza.app.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.haydinamaza.app.R
import com.haydinamaza.app.widget.CompactPrayerWidgetProvider
import com.haydinamaza.app.widget.VerticalPrayerWidgetProvider
import com.haydinamaza.app.widget.WidePrayerWidgetProvider
import com.haydinamaza.app.MainActivity
import com.haydinamaza.app.domain.PrayerTimeCalculator
import com.haydinamaza.app.model.AppPreferences
import com.haydinamaza.app.model.AppSoundQuickMode
import com.haydinamaza.app.model.PrayerName
import com.haydinamaza.app.model.ZikirPeriod
import android.graphics.Color
import android.widget.RemoteViews
import com.haydinamaza.app.domain.DateUtils
import com.haydinamaza.app.model.WidgetNotificationStyle
import com.haydinamaza.app.widget.WidgetUpdater
import java.util.Calendar

object AdhanScheduler {

    const val CHANNEL_ADHAN = "haydi_namaza_vakit_v3"
    const val CHANNEL_REMINDER = "haydi_namaza_reminder_v3"
    const val CHANNEL_ZIKIR = "haydi_namaza_zikir_v3"
    const val CHANNEL_ONGOING = "haydi_namaza_ongoing_v1"

    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_IS_REMINDER = "extra_is_reminder"
    const val EXTRA_REMINDER_MINUTES = "extra_reminder_minutes"
    const val EXTRA_IS_SUNRISE = "extra_is_sunrise"
    const val EXTRA_ZIKIR_PERIOD = "extra_zikir_period"
    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val EXTRA_IS_TEST = "extra_is_test"
    const val EXTRA_WIDGET_ONLY = "extra_widget_only"
    const val EXTRA_ZIKIR_POPUP_TITLE = "extra_zikir_popup_title"
    const val EXTRA_ZIKIR_POPUP_MESSAGE = "extra_zikir_popup_message"
    const val EXTRA_ZIKIR_POPUP_SOURCE = "extra_zikir_popup_source"
    const val EXTRA_ZIKIR_POPUP_DISPLAY_MODE = "extra_zikir_popup_display_mode"
    const val EXTRA_ZIKIR_POPUP_AUDIO_RES = "extra_zikir_popup_audio_res"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val vakitChannel = NotificationChannel(
                CHANNEL_ADHAN,
                "Namaz Vakti Bildirimleri",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Namaz vakti girdiğinde yüksek öncelikli kilit ekranı bildirimi"
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDER,
                "Vakit Öncesi ve Güneş Hatırlatmaları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Namaz vakti öncesi ve güneş doğuşu hatırlatmaları"
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val zikirChannel = NotificationChannel(
                CHANNEL_ZIKIR,
                "Zikir ve Fazilet Hatırlatıcıları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Sabah-akşam ve gün içi sahih sünnet zikir hatırlatmaları"
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val ongoingChannel = NotificationChannel(
                CHANNEL_ONGOING,
                "Sürekli Namaz Vakitleri (Kilit Ekranı)",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Bildirim paneli ve kilit ekranında sessiz sürekli vakit bilgisi"
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannels(listOf(vakitChannel, reminderChannel, zikirChannel, ongoingChannel))
        }
    }

    fun rescheduleAll(context: Context, prefs: AppPreferences) {
        createNotificationChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        for (dayOffset in 0..1) {
            PrayerName.entries.forEach { prayer ->
                cancelAlarm(context, alarmManager, prayerRequestCode(dayOffset, prayer, false))
                cancelAlarm(context, alarmManager, prayerRequestCode(dayOffset, prayer, true))
            }
        }

        if (prefs.masterNotificationsEnabled && prefs.appSoundQuickMode != AppSoundQuickMode.SILENT_ALL) {
            val now = System.currentTimeMillis()
            for (dayOffset in 0..1) {
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, dayOffset) }
                val times = PrayerTimeCalculator.calculateForDate(
                    cal,
                    prefs.latitude,
                    prefs.longitude,
                    prefs.calculationMethod,
                    prefs.asrJuristic,
                    prefs.highLatitudeRule
                )

                times.allItems.forEach { item ->
                    val enabled = prefs.isPrayerNotificationEnabled(item.prayer)
                    if (!enabled) return@forEach

                    val isSunrise = item.prayer == PrayerName.GUNES
                    if (item.timestampMillis > now) {
                        val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                            putExtra(EXTRA_PRAYER_NAME, item.prayer.displayName)
                            putExtra(EXTRA_IS_REMINDER, false)
                            putExtra(EXTRA_IS_SUNRISE, isSunrise)
                        }
                        scheduleUniversalExact(
                            context,
                            alarmManager,
                            prayerRequestCode(dayOffset, item.prayer, false),
                            item.timestampMillis,
                            intent,
                            useAlarmClock = !isSunrise
                        )
                    }

                    if (!isSunrise && prefs.reminderMinutesBefore > 0) {
                        val remMillis = item.timestampMillis - prefs.reminderMinutesBefore * 60_000L
                        if (remMillis > now) {
                            val remIntent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                                putExtra(EXTRA_PRAYER_NAME, item.prayer.displayName)
                                putExtra(EXTRA_IS_REMINDER, true)
                                putExtra(EXTRA_REMINDER_MINUTES, prefs.reminderMinutesBefore)
                                putExtra(EXTRA_IS_SUNRISE, false)
                            }
                            scheduleUniversalExact(
                                context,
                                alarmManager,
                                prayerRequestCode(dayOffset, item.prayer, true),
                                remMillis,
                                remIntent,
                                useAlarmClock = false
                            )
                        }
                    }
                }
            }
        }

        scheduleZikirReminder(context, alarmManager, ZikirPeriod.MORNING, prefs.morningZikirReminderEnabled, prefs.morningZikirHour, prefs.morningZikirMinute)
        scheduleZikirReminder(context, alarmManager, ZikirPeriod.EVENING, prefs.eveningZikirReminderEnabled, prefs.eveningZikirHour, prefs.eveningZikirMinute)

        if (prefs.zikirVirtueEnabled && prefs.appSoundQuickMode != AppSoundQuickMode.SILENT_ALL) {
            scheduleNextVirtueReminder(context, prefs.zikirVirtueIntervalHours)
        } else {
            cancelVirtueReminder(context, alarmManager)
        }

        if (prefs.periodicVoiceZikirEnabled && prefs.appSoundQuickMode == AppSoundQuickMode.NORMAL) {
            scheduleNextPeriodicVoiceZikir(context, prefs.periodicVoiceZikirMinutes)
        } else {
            cancelPeriodicVoiceZikir(context, alarmManager)
        }

        if (prefs.dailyLectureSuggestionEnabled && prefs.appSoundQuickMode != AppSoundQuickMode.SILENT_ALL) {
            scheduleDailyLectureSuggestion(context)
        } else {
            cancelDailyLectureSuggestion(context, alarmManager)
        }

        // Vakit girdiğinde widget'ın sıradaki vakte anında geçmesi için sessiz yenileme alarmı
        val nowMs = System.currentTimeMillis()
        val todayC = Calendar.getInstance()
        val tmrC = (todayC.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val todayT = PrayerTimeCalculator.calculateForDate(todayC, prefs.latitude, prefs.longitude, prefs.calculationMethod, prefs.asrJuristic, prefs.highLatitudeRule)
        val tmrT = PrayerTimeCalculator.calculateForDate(tmrC, prefs.latitude, prefs.longitude, prefs.calculationMethod, prefs.asrJuristic, prefs.highLatitudeRule)
        val nextP = PrayerTimeCalculator.getNextPrayer(nowMs, todayT, tmrT)
        val widgetFlipIntent = Intent(context, AdhanAlarmReceiver::class.java).apply {
            putExtra(EXTRA_WIDGET_ONLY, true)
        }
        scheduleUniversalExact(context, alarmManager, 9501, nextP.targetMillis + 1500L, widgetFlipIntent, useAlarmClock = false)

        WidgetUpdater.updateAll(context)
        updateOngoingPrayerNotification(context, prefs)
        scheduleNextMinuteTickIfNeeded(context, prefs)
        cancelDailyQuranCheck(context, alarmManager)
        schedulePeriodicUpdateCheck(context)
        scheduleNextFridayNotification(context)
    }


    fun updateOngoingPrayerNotification(context: Context, prefs: AppPreferences) {
        val nm = NotificationManagerCompat.from(context)
        if (!prefs.ongoingPrayerNotificationEnabled || prefs.appSoundQuickMode == AppSoundQuickMode.SILENT_ALL) {
            nm.cancel(9601)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        createNotificationChannels(context)
        val now = System.currentTimeMillis()
        val todayC = Calendar.getInstance()
        val tmrC = (todayC.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val todayT = PrayerTimeCalculator.calculateForDate(todayC, prefs.latitude, prefs.longitude, prefs.calculationMethod, prefs.asrJuristic, prefs.highLatitudeRule)
        val tmrT = PrayerTimeCalculator.calculateForDate(tmrC, prefs.latitude, prefs.longitude, prefs.calculationMethod, prefs.asrJuristic, prefs.highLatitudeRule)
        val next = PrayerTimeCalculator.getNextPrayer(now, todayT, tmrT)
        val currentPrayer = todayT.allItems.lastOrNull { it.timestampMillis <= now }?.prayer

        val totalMin = ((next.remainingMillis + 59_999L) / 60_000L).coerceAtLeast(1L)
        val h = totalMin / 60L
        val m = totalMin % 60L
        val remStr = when {
            h > 0 && m > 0 -> "${h} sa ${m} dk"
            h > 0 -> "$h sa"
            else -> "$m dk"
        }
        val nextToWord = when (next.prayer) {
            PrayerName.IMSAK -> "İmsaka"
            PrayerName.GUNES -> "Güneşe"
            PrayerName.OGLE -> "Öğleye"
            PrayerName.IKINDI -> "İkindiye"
            PrayerName.AKSAM -> "Akşama"
            PrayerName.YATSI -> "Yatsıya"
        }
        val nextUpper = when (next.prayer) {
            PrayerName.IMSAK -> "İMSAKA KALAN"
            PrayerName.GUNES -> "GÜNEŞE KALAN"
            PrayerName.OGLE -> "ÖĞLEYE KALAN"
            PrayerName.IKINDI -> "İKİNDİYE KALAN"
            PrayerName.AKSAM -> "AKŞAMA KALAN"
            PrayerName.YATSI -> "YATSIYA KALAN"
        }
        fun fullLabel(p: PrayerName): String = when (p) {
            PrayerName.IMSAK -> "İmsak"
            PrayerName.GUNES -> "Güneş"
            PrayerName.OGLE -> "Öğle"
            PrayerName.IKINDI -> "İkindi"
            PrayerName.AKSAM -> "Akşam"
            PrayerName.YATSI -> "Yatsı"
        }

        val style = prefs.widgetNotificationStyle
        val isLight = style == WidgetNotificationStyle.LIGHT_MATERIAL || style == WidgetNotificationStyle.KLASIK_KREM
        val bgRes = when (style) {
            WidgetNotificationStyle.DARK_GOLD -> R.drawable.widget_bg_wide
            WidgetNotificationStyle.LIGHT_MATERIAL -> R.drawable.widget_bg_light_material
            WidgetNotificationStyle.EMERALD -> R.drawable.widget_bg_emerald
            WidgetNotificationStyle.AMOLED_BLACK -> R.drawable.widget_bg_amoled
            WidgetNotificationStyle.GLASS_GREEN_PILL -> R.drawable.widget_bg_glass
            WidgetNotificationStyle.KLASIK_KREM -> R.drawable.widget_bg_krem
            WidgetNotificationStyle.OSMANLI_BORDO -> R.drawable.widget_bg_bordo
            WidgetNotificationStyle.DERIN_TURKUAZ -> R.drawable.widget_bg_turkuaz
            WidgetNotificationStyle.GECE_ALTIN_CERCEVE -> R.drawable.widget_bg_gece_altin
            WidgetNotificationStyle.SEFFAF_MINIMAL_BUZ -> R.drawable.widget_bg_minimal_buz
        }
        val primaryText = when (style) {
            WidgetNotificationStyle.KLASIK_KREM -> Color.parseColor("#3B2810")
            WidgetNotificationStyle.LIGHT_MATERIAL -> Color.parseColor("#0F172A")
            else -> Color.parseColor("#FFFFFF")
        }
        val secondaryText = when (style) {
            WidgetNotificationStyle.KLASIK_KREM -> Color.parseColor("#6B5130")
            WidgetNotificationStyle.LIGHT_MATERIAL -> Color.parseColor("#475569")
            else -> Color.parseColor("#CBD5E1")
        }
        val accentText = when (style) {
            WidgetNotificationStyle.DARK_GOLD, WidgetNotificationStyle.GECE_ALTIN_CERCEVE -> Color.parseColor("#E9B83F")
            WidgetNotificationStyle.LIGHT_MATERIAL -> Color.parseColor("#0F6B75")
            WidgetNotificationStyle.EMERALD -> Color.parseColor("#FDE68A")
            WidgetNotificationStyle.AMOLED_BLACK -> Color.parseColor("#FFFFFF")
            WidgetNotificationStyle.GLASS_GREEN_PILL -> Color.parseColor("#10B981")
            WidgetNotificationStyle.KLASIK_KREM -> Color.parseColor("#9A6B16")
            WidgetNotificationStyle.OSMANLI_BORDO -> Color.parseColor("#F5C85B")
            WidgetNotificationStyle.DERIN_TURKUAZ -> Color.parseColor("#5EEAD4")
            WidgetNotificationStyle.SEFFAF_MINIMAL_BUZ -> Color.parseColor("#F8FAFC")
        }
        val activePrayerColor = if (isLight) Color.parseColor("#0F6B75") else Color.parseColor("#F87171")

        val isGlass = style == WidgetNotificationStyle.GLASS_GREEN_PILL
        val ncCols = listOf(R.id.nc_col_0, R.id.nc_col_1, R.id.nc_col_2, R.id.nc_col_3, R.id.nc_col_4, R.id.nc_col_5)
        val ncN = listOf(R.id.nc_n0, R.id.nc_n1, R.id.nc_n2, R.id.nc_n3, R.id.nc_n4, R.id.nc_n5)
        val ncT = listOf(R.id.nc_t0, R.id.nc_t1, R.id.nc_t2, R.id.nc_t3, R.id.nc_t4, R.id.nc_t5)
        val collapsed = RemoteViews(context.packageName, R.layout.notif_ongoing_collapsed).apply {
            setInt(R.id.notif_col_root, "setBackgroundResource", bgRes)
            setTextViewText(R.id.notif_col_headline, if (isGlass) remStr else "$nextToWord: $remStr")
            setTextColor(R.id.notif_col_headline, primaryText)
            setTextViewText(R.id.notif_col_city, if (isGlass) "${DateUtils.formatHijri(now)} • ${prefs.cityName}" else prefs.cityName)
            setTextColor(R.id.notif_col_city, if (isGlass) Color.WHITE else accentText)
            if (isLight) {
                setInt(R.id.notif_col_grid, "setBackgroundResource", R.drawable.widget_pill_light)
            } else {
                setInt(R.id.notif_col_grid, "setBackgroundResource", 0)
            }
            todayT.allItems.forEachIndexed { idx, item ->
                val isAct = item.prayer == currentPrayer || (currentPrayer == null && item.prayer == next.prayer)
                setTextViewText(ncN[idx], fullLabel(item.prayer))
                setTextViewText(ncT[idx], item.formatted)
                if (isAct && isLight) {
                    setInt(ncCols[idx], "setBackgroundResource", R.drawable.widget_pill_active_teal)
                    setTextColor(ncN[idx], Color.WHITE)
                    setTextColor(ncT[idx], Color.WHITE)
                } else if (isAct && isGlass) {
                    setInt(ncCols[idx], "setBackgroundResource", R.drawable.widget_pill_active_green)
                    setTextColor(ncN[idx], Color.WHITE)
                    setTextColor(ncT[idx], Color.WHITE)
                } else if (isAct) {
                    setInt(ncCols[idx], "setBackgroundResource", R.drawable.widget_row_active)
                    setTextColor(ncN[idx], accentText)
                    setTextColor(ncT[idx], accentText)
                } else {
                    setInt(ncCols[idx], "setBackgroundResource", 0)
                    setTextColor(ncN[idx], secondaryText)
                    setTextColor(ncT[idx], primaryText)
                }
            }
        }

        val neN = listOf(R.id.ne_n0, R.id.ne_n1, R.id.ne_n2, R.id.ne_n3, R.id.ne_n4, R.id.ne_n5)
        val neT = listOf(R.id.ne_t0, R.id.ne_t1, R.id.ne_t2, R.id.ne_t3, R.id.ne_t4, R.id.ne_t5)
        val expanded = RemoteViews(context.packageName, R.layout.notif_ongoing_expanded).apply {
            setInt(R.id.notif_exp_root, "setBackgroundResource", bgRes)
            setTextViewText(R.id.ne_city, prefs.cityName)
            setTextColor(R.id.ne_city, secondaryText)
            setTextViewText(R.id.ne_hijri, DateUtils.formatHijri(now))
            setTextColor(R.id.ne_hijri, secondaryText)
            setTextViewText(R.id.ne_label, nextUpper)
            setTextColor(R.id.ne_label, accentText)
            setTextViewText(R.id.ne_countdown, remStr)
            setTextColor(R.id.ne_countdown, primaryText)
            setTextViewText(R.id.ne_gregorian, DateUtils.formatGregorian(now))
            setTextColor(R.id.ne_gregorian, secondaryText)
            todayT.allItems.forEachIndexed { idx, item ->
                val isAct = item.prayer == currentPrayer || (currentPrayer == null && item.prayer == next.prayer)
                setTextViewText(neN[idx], fullLabel(item.prayer))
                setTextViewText(neT[idx], item.formatted)
                setTextColor(neN[idx], if (isAct) activePrayerColor else secondaryText)
                setTextColor(neT[idx], if (isAct) activePrayerColor else primaryText)
            }
        }

        val openPi = PendingIntent.getActivity(
            context,
            9601,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ONGOING)
            .setSmallIcon(R.drawable.ic_notification_mosque)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(collapsed)
            .setCustomBigContentView(expanded)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openPi)
            .build()

        nm.notify(9601, notif)
    }

    fun scheduleNextMinuteTickIfNeeded(context: Context, prefs: AppPreferences) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val mgr = AppWidgetManager.getInstance(context)
        val hasWidgets = mgr.getAppWidgetIds(ComponentName(context, CompactPrayerWidgetProvider::class.java)).isNotEmpty() ||
            mgr.getAppWidgetIds(ComponentName(context, WidePrayerWidgetProvider::class.java)).isNotEmpty() ||
            mgr.getAppWidgetIds(ComponentName(context, VerticalPrayerWidgetProvider::class.java)).isNotEmpty()

        if (!hasWidgets && !prefs.ongoingPrayerNotificationEnabled) {
            val pi = PendingIntent.getBroadcast(
                context,
                9502,
                Intent(context, WidgetMinuteTickReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) alarmManager.cancel(pi)
            return
        }

        val now = System.currentTimeMillis()
        val nextMinuteMillis = ((now / 60_000L) + 1L) * 60_000L + 200L
        val tickIntent = Intent(context, WidgetMinuteTickReceiver::class.java)
        scheduleUniversalExact(context, alarmManager, 9502, nextMinuteMillis, tickIntent, useAlarmClock = false)
    }

    private fun scheduleZikirReminder(
        context: Context,
        alarmManager: AlarmManager,
        period: ZikirPeriod,
        enabled: Boolean,
        hour: Int,
        minute: Int
    ) {
        val reqCode = if (period == ZikirPeriod.MORNING) 9101 else 9102
        val intent = Intent(context, ZikirReminderReceiver::class.java).apply {
            putExtra(EXTRA_ZIKIR_PERIOD, period.name)
        }
        val pi = PendingIntent.getBroadcast(context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarmManager.cancel(pi)
        if (!enabled) return

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_MONTH, 1)
        }
        scheduleUniversalExact(context, alarmManager, reqCode, cal.timeInMillis, intent, useAlarmClock = false)
    }

    fun scheduleNextVirtueReminder(context: Context, intervalHours: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ZikirVirtueReceiver::class.java)
        val nextMillis = System.currentTimeMillis() + intervalHours.coerceIn(1, 12) * 3_600_000L
        scheduleUniversalExact(context, alarmManager, 9301, nextMillis, intent, useAlarmClock = false)
    }

    fun triggerImmediateVirtueTest(context: Context) {
        createNotificationChannels(context)
        val intent = Intent(context, ZikirVirtueReceiver::class.java).apply {
            putExtra(EXTRA_IS_TEST, true)
        }
        context.sendBroadcast(intent)
    }


    fun scheduleNextPeriodicVoiceZikir(context: Context, intervalMinutes: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PeriodicVoiceZikirReceiver::class.java)
        val nextMillis = System.currentTimeMillis() + intervalMinutes.coerceIn(1, 43200) * 60_000L
        scheduleUniversalExact(context, alarmManager, 9351, nextMillis, intent, useAlarmClock = false)
    }

    fun triggerImmediatePeriodicVoiceZikirTest(context: Context) {
        val intent = Intent(context, PeriodicVoiceZikirReceiver::class.java).apply {
            putExtra(EXTRA_IS_TEST, true)
        }
        context.sendBroadcast(intent)
    }

    private fun cancelPeriodicVoiceZikir(context: Context, alarmManager: AlarmManager) {
        val pi = PendingIntent.getBroadcast(
            context,
            9351,
            Intent(context, PeriodicVoiceZikirReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) alarmManager.cancel(pi)
    }



    fun schedulePeriodicUpdateCheck(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, UpdateCheckReceiver::class.java)
        val nextMillis = System.currentTimeMillis() + 6 * 3_600_000L
        scheduleUniversalExact(context, alarmManager, 9801, nextMillis, intent, useAlarmClock = false)
    }

    fun scheduleNextFridayNotification(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, FridaySunnahReceiver::class.java)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            while (get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY || timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        scheduleUniversalExact(context, alarmManager, 9851, cal.timeInMillis, intent, useAlarmClock = false)
    }

    fun scheduleDailyQuranCheck(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, QuranMotivationReceiver::class.java)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_MONTH, 1)
        }
        scheduleUniversalExact(context, alarmManager, 9701, cal.timeInMillis, intent, useAlarmClock = false)
    }

    private fun cancelDailyQuranCheck(context: Context, alarmManager: AlarmManager) {
        val pi = PendingIntent.getBroadcast(
            context,
            9701,
            Intent(context, QuranMotivationReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) alarmManager.cancel(pi)
    }

    fun scheduleDailyLectureSuggestion(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyLectureReceiver::class.java)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_MONTH, 1)
        }
        scheduleUniversalExact(context, alarmManager, 9411, cal.timeInMillis, intent, useAlarmClock = false)
    }

    private fun cancelDailyLectureSuggestion(context: Context, alarmManager: AlarmManager) {
        val pi = PendingIntent.getBroadcast(
            context,
            9411,
            Intent(context, DailyLectureReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) alarmManager.cancel(pi)
    }

    private fun cancelVirtueReminder(context: Context, alarmManager: AlarmManager) {
        val pi = PendingIntent.getBroadcast(
            context,
            9301,
            Intent(context, ZikirVirtueReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) alarmManager.cancel(pi)
    }

    private fun scheduleUniversalExact(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMillis: Long,
        intent: Intent,
        useAlarmClock: Boolean
    ) {
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else true

        if (canExact && useAlarmClock) {
            val showIntent = PendingIntent.getActivity(
                context,
                requestCode + 5000,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
            alarmManager.setAlarmClock(info, pi)
        } else if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
        val intent = Intent(context, AdhanAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        if (pi != null) alarmManager.cancel(pi)
    }

    private fun prayerRequestCode(dayOffset: Int, prayer: PrayerName, isReminder: Boolean): Int {
        return 1000 + dayOffset * 100 + prayer.ordinal * 2 + if (isReminder) 1 else 0
    }
}
