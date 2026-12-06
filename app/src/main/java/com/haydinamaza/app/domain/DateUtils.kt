package com.haydinamaza.app.domain

import android.icu.util.IslamicCalendar
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class ReligiousDay(
    val title: String,
    val hijriDate: String,
    val gregorianDate: String
)

object DateUtils {

    private val trLocale = Locale("tr", "TR")

    private val hijriMonthsTr = listOf(
        "Muharrem",
        "Safer",
        "Rebîülevvel",
        "Rebîülâhir",
        "Cemâziyelevvel",
        "Cemâziyelâhir",
        "Recep",
        "Şaban",
        "Ramazan",
        "Şevval",
        "Zilkade",
        "Zilhicce"
    )

    fun formatGregorian(dateMillis: Long): String {
        val sdf = SimpleDateFormat("d MMMM yyyy, EEEE", trLocale)
        return sdf.format(Date(dateMillis))
    }

    fun formatShortDay(dateMillis: Long): String {
        val sdf = SimpleDateFormat("dd MMM EEE", trLocale)
        return sdf.format(Date(dateMillis))
    }

    fun formatHijri(dateMillis: Long): String {
        val islamic = IslamicCalendar().apply {
            timeInMillis = dateMillis
        }
        val day = islamic.get(IslamicCalendar.DAY_OF_MONTH)
        val monthIdx = islamic.get(IslamicCalendar.MONTH).coerceIn(0, 11)
        val year = islamic.get(IslamicCalendar.YEAR)
        return "$day ${hijriMonthsTr[monthIdx]} $year"
    }

    fun formatCountdown(millis: Long): String {
        val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun getUpcomingReligiousDays(): List<ReligiousDay> {
        val now = Calendar.getInstance()
        val islamicNow = IslamicCalendar().apply { timeInMillis = now.timeInMillis }
        val hijriYear = islamicNow.get(IslamicCalendar.YEAR)

        val candidates = listOf(
            Triple("Ramazan Başlangıcı", 8, 1),
            Triple("Ramazan Bayramı (1. Gün)", 9, 1),
            Triple("Arefe Günü", 11, 9),
            Triple("Kurban Bayramı (1. Gün)", 11, 10)
        )

        val sdf = SimpleDateFormat("d MMMM yyyy, EEEE", trLocale)
        val results = mutableListOf<Pair<Long, ReligiousDay>>()

        for ((title, month, day) in candidates) {
            var targetYear = hijriYear
            val cal = IslamicCalendar(targetYear, month, day)
            if (cal.timeInMillis < now.timeInMillis - 86_400_000L) {
                targetYear += 1
            }
            val finalCal = IslamicCalendar(targetYear, month, day)
            val hijriStr = "$day ${hijriMonthsTr[month]} $targetYear"
            results.add(
                finalCal.timeInMillis to ReligiousDay(
                    title = title,
                    hijriDate = hijriStr,
                    gregorianDate = sdf.format(Date(finalCal.timeInMillis))
                )
            )
        }
        return results.sortedBy { it.first }.map { it.second }
    }

    data class UpcomingReligiousToast(
        val day: ReligiousDay,
        val daysLeft: Int
    )

    fun getUpcomingReligiousToast(): UpcomingReligiousToast? {
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val islamicNow = IslamicCalendar().apply { timeInMillis = now.timeInMillis }
        val hijriYear = islamicNow.get(IslamicCalendar.YEAR)

        val candidates = listOf(
            Triple("Ramazan Başlangıcı", 8, 1),
            Triple("Kadir Gecesi", 8, 27),
            Triple("Ramazan Bayramı (1. Gün)", 9, 1),
            Triple("Arefe Günü", 11, 9),
            Triple("Kurban Bayramı (1. Gün)", 11, 10)
        )
        val sdf = SimpleDateFormat("d MMMM yyyy", trLocale)
        var best: UpcomingReligiousToast? = null
        for ((title, month, day) in candidates) {
            var targetYear = hijriYear
            val cal = IslamicCalendar(targetYear, month, day)
            if (cal.timeInMillis < now.timeInMillis) targetYear += 1
            val finalCal = IslamicCalendar(targetYear, month, day).apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val diffDays = ((finalCal.timeInMillis - now.timeInMillis) / 86_400_000L).toInt()
            if (diffDays in 1..5) {
                if (best == null || diffDays < best.daysLeft) {
                    best = UpcomingReligiousToast(
                        day = ReligiousDay(
                            title = title,
                            hijriDate = "$day ${hijriMonthsTr[month]} $targetYear",
                            gregorianDate = sdf.format(Date(finalCal.timeInMillis))
                        ),
                        daysLeft = diffDays
                    )
                }
            }
        }
        return best
    }
}
