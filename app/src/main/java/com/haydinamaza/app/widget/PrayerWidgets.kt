package com.haydinamaza.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.widget.RemoteViews
import com.haydinamaza.app.MainActivity
import com.haydinamaza.app.R
import com.haydinamaza.app.data.AppPreferencesRepository
import com.haydinamaza.app.domain.DateUtils
import com.haydinamaza.app.domain.PrayerTimeCalculator
import com.haydinamaza.app.model.PrayerName
import com.haydinamaza.app.model.WidgetNotificationStyle
import com.haydinamaza.app.service.AdhanScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

enum class WidgetType {
    COMPACT,
    WIDE,
    VERTICAL
}

internal fun PrayerName.fullLabel(): String = when (this) {
    PrayerName.IMSAK -> "İmsak"
    PrayerName.GUNES -> "Güneş"
    PrayerName.OGLE -> "Öğle"
    PrayerName.IKINDI -> "İkindi"
    PrayerName.AKSAM -> "Akşam"
    PrayerName.YATSI -> "Yatsı"
}

object WidgetUpdater {
    fun updateAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        val compactIds = mgr.getAppWidgetIds(ComponentName(context, CompactPrayerWidgetProvider::class.java))
        val wideIds = mgr.getAppWidgetIds(ComponentName(context, WidePrayerWidgetProvider::class.java))
        val verticalIds = mgr.getAppWidgetIds(ComponentName(context, VerticalPrayerWidgetProvider::class.java))
        if (compactIds.isEmpty() && wideIds.isEmpty() && verticalIds.isEmpty()) return

        CoroutineScope(Dispatchers.IO).launch {
            val prefs = AppPreferencesRepository(context.applicationContext).preferencesFlow.first()
            AdhanScheduler.scheduleNextMinuteTickIfNeeded(context.applicationContext, prefs)

            val now = System.currentTimeMillis()
            val todayCal = Calendar.getInstance()
            val tmrCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
            val today = PrayerTimeCalculator.calculateForDate(todayCal, prefs.latitude, prefs.longitude, prefs.calculationMethod, prefs.asrJuristic, prefs.highLatitudeRule)
            val tmr = PrayerTimeCalculator.calculateForDate(tmrCal, prefs.latitude, prefs.longitude, prefs.calculationMethod, prefs.asrJuristic, prefs.highLatitudeRule)
            val next = PrayerTimeCalculator.getNextPrayer(now, today, tmr)
            val currentPrayer = today.allItems.lastOrNull { it.timestampMillis <= now }?.prayer

            val totalMin = ((next.remainingMillis + 59_999L) / 60_000L).coerceAtLeast(1L)
            val h = totalMin / 60L
            val m = totalMin % 60L
            val shortRem = when {
                h > 0 && m > 0 -> "${h} sa ${m} dk"
                h > 0 -> "$h saat"
                else -> "$m dk"
            }
            val compactRem = when {
                h > 0 && m > 0 -> "${h}s ${m}dk"
                h > 0 -> "${h} sa"
                else -> "$m dk"
            }
            val nextFull = next.prayer.fullLabel()
            val nextToWord = when (next.prayer) {
                PrayerName.IMSAK -> "İmsaka"
                PrayerName.GUNES -> "Güneşe"
                PrayerName.OGLE -> "Öğleye"
                PrayerName.IKINDI -> "İkindiye"
                PrayerName.AKSAM -> "Akşama"
                PrayerName.YATSI -> "Yatsıya"
            }
            val hhmm = String.format("%02d : %02d", h, m)

            val style = prefs.widgetNotificationStyle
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
            val compactBgRes = when (style) {
                WidgetNotificationStyle.DARK_GOLD -> R.drawable.widget_bg_compact
                else -> bgRes
            }
            val isLight = style == WidgetNotificationStyle.LIGHT_MATERIAL || style == WidgetNotificationStyle.KLASIK_KREM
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
            val accentColor = when (style) {
                WidgetNotificationStyle.DARK_GOLD, WidgetNotificationStyle.GECE_ALTIN_CERCEVE -> Color.parseColor("#E9B83F")
                WidgetNotificationStyle.LIGHT_MATERIAL -> Color.parseColor("#0F6B75")
                WidgetNotificationStyle.EMERALD -> Color.parseColor("#FDE68A")
                WidgetNotificationStyle.AMOLED_BLACK -> Color.parseColor("#EF4444")
                WidgetNotificationStyle.GLASS_GREEN_PILL -> Color.parseColor("#10B981")
                WidgetNotificationStyle.KLASIK_KREM -> Color.parseColor("#9A6B16")
                WidgetNotificationStyle.OSMANLI_BORDO -> Color.parseColor("#F5C85B")
                WidgetNotificationStyle.DERIN_TURKUAZ -> Color.parseColor("#5EEAD4")
                WidgetNotificationStyle.SEFFAF_MINIMAL_BUZ -> Color.parseColor("#F8FAFC")
            }

            val widgetPrefs = context.getSharedPreferences("haydi_widget_prefs", Context.MODE_PRIVATE)
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(AdhanScheduler.EXTRA_OPEN_TAB, "widgets")
            }
            val openPi = PendingIntent.getActivity(context, 7701, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

            val isFriday = todayCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            fun labelFor(p: PrayerName): String = if (isFriday && p == PrayerName.OGLE) "Cuma" else p.fullLabel()

            // 1. Compact Icon Widget
            compactIds.forEach { id ->
                val opts = mgr.getAppWidgetOptions(id)
                val minW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 64)
                val minH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 64)
                val boxScale = (minOf(minW, minH) / 68f).coerceIn(0.85f, 1.55f)
                val userScale = widgetPrefs.getFloat("font_scale_$id", prefs.widgetFontScale).coerceIn(0.80f, 1.50f)
                val finalScale = (boxScale * userScale).coerceIn(0.80f, 1.75f)
                val views = RemoteViews(context.packageName, R.layout.widget_compact).apply {
                    setInt(R.id.widget_bg_img, "setImageResource", compactBgRes)
                    setTextViewText(R.id.widget_compact_prayer, labelFor(next.prayer))
                    setTextColor(R.id.widget_compact_prayer, accentColor)
                    setTextViewText(R.id.widget_compact_remaining, compactRem)
                    setTextColor(R.id.widget_compact_remaining, primaryText)
                    setTextViewTextSize(R.id.widget_compact_prayer, TypedValue.COMPLEX_UNIT_DIP, 13.5f * finalScale)
                    setTextViewTextSize(R.id.widget_compact_remaining, TypedValue.COMPLEX_UNIT_DIP, 15.5f * finalScale)
                    setInt(R.id.widget_bg_img, "setImageAlpha", (widgetPrefs.getFloat("opacity_$id", prefs.widgetOpacity) * 255).toInt().coerceIn(30, 255))
                    setOnClickPendingIntent(R.id.widget_compact_root, openPi)
                }
                mgr.updateAppWidget(id, views)
            }

            // 2. Wide Adjustable Widget (4x1 & 4x2 auto-fit without manual resize, no white clock, full prayer names!)
            val wwColIds = listOf(R.id.ww_col_0, R.id.ww_col_1, R.id.ww_col_2, R.id.ww_col_3, R.id.ww_col_4, R.id.ww_col_5)
            val wwNameIds = listOf(R.id.ww_n0, R.id.ww_n1, R.id.ww_n2, R.id.ww_n3, R.id.ww_n4, R.id.ww_n5)
            val wwTimeIds = listOf(R.id.ww_t0, R.id.ww_t1, R.id.ww_t2, R.id.ww_t3, R.id.ww_t4, R.id.ww_t5)

            wideIds.forEach { id ->
                val opts = mgr.getAppWidgetOptions(id)
                val minW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
                val minH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 64)
                val isSingleRow = minH < 95
                val hScale = if (isSingleRow) (minH / 62f).coerceIn(0.90f, 1.25f) else (minH / 100f).coerceIn(1.0f, 1.45f)
                val wScale = (minW / 260f).coerceIn(0.90f, 1.35f)
                val userScale = widgetPrefs.getFloat("font_scale_$id", prefs.widgetFontScale).coerceIn(0.80f, 1.50f)
                val scale = (minOf(hScale, wScale) * userScale).coerceIn(0.85f, 1.55f)

                val isGlass = style == WidgetNotificationStyle.GLASS_GREEN_PILL
                val headlineText = if (isSingleRow) {
                    "$nextToWord: $shortRem"
                } else {
                    "$nextFull vaktine $shortRem kaldı"
                }
                val rightLabel = prefs.cityName
                val density = context.resources.displayMetrics.density

                val views = RemoteViews(context.packageName, R.layout.widget_wide).apply {
                    setInt(R.id.widget_bg_img, "setImageResource", bgRes)
                    setInt(R.id.widget_bg_img, "setImageAlpha", (widgetPrefs.getFloat("opacity_$id", prefs.widgetOpacity) * 255).toInt().coerceIn(30, 255))
                    val padH = (16f * density).toInt()
                    val padV = ((if (isSingleRow) 6f else 9f) * density).toInt()
                    setViewPadding(R.id.widget_wide_inner, padH, padV, padH, padV)

                    setTextViewText(R.id.widget_wide_city, rightLabel)
                    setTextColor(R.id.widget_wide_city, if (isGlass) Color.parseColor("#E2E8F0") else secondaryText)
                    setTextViewTextSize(R.id.widget_wide_city, TypedValue.COMPLEX_UNIT_DIP, 11.2f * scale)

                    setTextViewText(R.id.widget_wide_headline, headlineText)
                    setTextColor(R.id.widget_wide_headline, if (isGlass) Color.WHITE else accentColor)
                    setTextViewTextSize(R.id.widget_wide_headline, TypedValue.COMPLEX_UNIT_DIP, 13.2f * scale)

                    if (isLight) {
                        setInt(R.id.widget_wide_grid, "setBackgroundResource", R.drawable.widget_pill_light)
                    } else {
                        setInt(R.id.widget_wide_grid, "setBackgroundResource", 0)
                    }

                    today.allItems.forEachIndexed { idx, item ->
                        val isActive = item.prayer == currentPrayer || (currentPrayer == null && item.prayer == next.prayer)
                        setTextViewText(wwNameIds[idx], labelFor(item.prayer))
                        setTextViewText(wwTimeIds[idx], item.formatted)
                        setTextViewTextSize(wwNameIds[idx], TypedValue.COMPLEX_UNIT_DIP, 10.6f * scale)
                        setTextViewTextSize(wwTimeIds[idx], TypedValue.COMPLEX_UNIT_DIP, 11.6f * scale)

                        if (isActive && isLight) {
                            setInt(wwColIds[idx], "setBackgroundResource", R.drawable.widget_pill_active_teal)
                            setTextColor(wwNameIds[idx], Color.WHITE)
                            setTextColor(wwTimeIds[idx], Color.WHITE)
                        } else if (isActive && isGlass) {
                            setInt(wwColIds[idx], "setBackgroundResource", R.drawable.widget_pill_active_green)
                            setTextColor(wwNameIds[idx], Color.WHITE)
                            setTextColor(wwTimeIds[idx], Color.WHITE)
                        } else if (isActive) {
                            setInt(wwColIds[idx], "setBackgroundResource", R.drawable.widget_row_active)
                            setTextColor(wwNameIds[idx], accentColor)
                            setTextColor(wwTimeIds[idx], accentColor)
                        } else {
                            setInt(wwColIds[idx], "setBackgroundResource", 0)
                            setTextColor(wwNameIds[idx], secondaryText)
                            setTextColor(wwTimeIds[idx], primaryText)
                        }
                    }
                    setOnClickPendingIntent(R.id.widget_wide_root, openPi)
                }
                mgr.updateAppWidget(id, views)
            }

            // 3. Vertical Prayer List Widget (full prayer names + dp auto-fit)
            val rowIds = listOf(R.id.wv_row_0, R.id.wv_row_1, R.id.wv_row_2, R.id.wv_row_3, R.id.wv_row_4, R.id.wv_row_5)
            val nameIds = listOf(R.id.wv_name_0, R.id.wv_name_1, R.id.wv_name_2, R.id.wv_name_3, R.id.wv_name_4, R.id.wv_name_5)
            val timeIds = listOf(R.id.wv_time_0, R.id.wv_time_1, R.id.wv_time_2, R.id.wv_time_3, R.id.wv_time_4, R.id.wv_time_5)

            verticalIds.forEach { id ->
                val opts = mgr.getAppWidgetOptions(id)
                val minH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160)
                val minW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 130)
                val userScale = widgetPrefs.getFloat("font_scale_$id", prefs.widgetFontScale).coerceIn(0.80f, 1.50f)
                val scale = (((minH / 165f + minW / 140f) / 2f).coerceIn(0.85f, 1.40f) * userScale).coerceIn(0.80f, 1.55f)

                val views = RemoteViews(context.packageName, R.layout.widget_vertical).apply {
                    setInt(R.id.widget_bg_img, "setImageResource", compactBgRes)
                    setTextViewText(R.id.wv_city, prefs.cityName)
                    setTextColor(R.id.wv_city, primaryText)
                    setTextViewTextSize(R.id.wv_city, TypedValue.COMPLEX_UNIT_DIP, 13f * scale)
                    setTextViewText(R.id.wv_remaining, hhmm)
                    setTextColor(R.id.wv_remaining, accentColor)
                    setTextViewTextSize(R.id.wv_remaining, TypedValue.COMPLEX_UNIT_DIP, 14f * scale)
                    setInt(R.id.widget_bg_img, "setImageAlpha", (widgetPrefs.getFloat("opacity_$id", prefs.widgetOpacity) * 255).toInt().coerceIn(30, 255))
                    setOnClickPendingIntent(R.id.widget_vertical_root, openPi)

                    today.allItems.forEachIndexed { idx, item ->
                        val isActive = item.prayer == currentPrayer || (currentPrayer == null && item.prayer == next.prayer)
                        val isHighlighted = item.prayer == next.prayer || isActive
                        setTextViewText(nameIds[idx], labelFor(item.prayer))
                        setTextViewText(timeIds[idx], item.formatted)
                        setTextViewTextSize(nameIds[idx], TypedValue.COMPLEX_UNIT_DIP, 12.8f * scale)
                        setTextViewTextSize(timeIds[idx], TypedValue.COMPLEX_UNIT_DIP, 13.0f * scale)

                        if (isActive && style == WidgetNotificationStyle.GLASS_GREEN_PILL) {
                            setInt(rowIds[idx], "setBackgroundResource", R.drawable.widget_pill_active_green)
                            setTextColor(nameIds[idx], Color.WHITE)
                            setTextColor(timeIds[idx], Color.WHITE)
                        } else if (isActive && isLight) {
                            setInt(rowIds[idx], "setBackgroundResource", R.drawable.widget_pill_active_teal)
                            setTextColor(nameIds[idx], Color.WHITE)
                            setTextColor(timeIds[idx], Color.WHITE)
                        } else if (isActive) {
                            setInt(rowIds[idx], "setBackgroundResource", R.drawable.widget_row_active)
                            setTextColor(nameIds[idx], accentColor)
                            setTextColor(timeIds[idx], accentColor)
                        } else if (isHighlighted) {
                            setInt(rowIds[idx], "setBackgroundResource", 0)
                            setTextColor(nameIds[idx], accentColor)
                            setTextColor(timeIds[idx], accentColor)
                        } else {
                            setInt(rowIds[idx], "setBackgroundResource", 0)
                            setTextColor(nameIds[idx], secondaryText)
                            setTextColor(timeIds[idx], primaryText)
                        }
                    }
                }
                mgr.updateAppWidget(id, views)
            }
        }
    }

    fun requestPinWidget(context: Context, type: WidgetType): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val mgr = AppWidgetManager.getInstance(context)
        if (!mgr.isRequestPinAppWidgetSupported) return false
        val provider = ComponentName(
            context,
            when (type) {
                WidgetType.COMPACT -> CompactPrayerWidgetProvider::class.java
                WidgetType.WIDE -> WidePrayerWidgetProvider::class.java
                WidgetType.VERTICAL -> VerticalPrayerWidgetProvider::class.java
            }
        )
        return mgr.requestPinAppWidget(provider, null, null)
    }
}

class CompactPrayerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetUpdater.updateAll(context)
    }
    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        WidgetUpdater.updateAll(context)
    }
}

class WidePrayerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetUpdater.updateAll(context)
    }
    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        WidgetUpdater.updateAll(context)
    }
}

class VerticalPrayerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetUpdater.updateAll(context)
    }
    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        WidgetUpdater.updateAll(context)
    }
}
