package com.haydinamaza.app.domain

import com.haydinamaza.app.model.*
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

object PrayerTimeCalculator {

    fun calculateForDate(
        calendar: Calendar,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        asrJuristic: AsrJuristic,
        highLatitudeRule: HighLatitudeRule,
        timeZoneId: String = ""
    ): DailyPrayerTimes {
        val tz = if (timeZoneId.isNotBlank()) TimeZone.getTimeZone(timeZoneId) else TimeZone.getDefault()
        val cal = Calendar.getInstance(tz).apply {
            timeInMillis = calendar.timeInMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzHours = if (method == CalculationMethod.AZERBAIJAN_QMI) 4.0 else tz.getOffset(cal.timeInMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        var fajr = sunAngleTime(jd, latitude, method.fajrAngle, isMorning = true)
        var sunrise = sunAngleTime(jd, latitude, 0.833, isMorning = true)
        val dhuhr = midDay(jd)
        val asr = asrTime(jd, latitude, asrJuristic.shadowFactor.toDouble())
        var sunset = sunAngleTime(jd, latitude, 0.833, isMorning = false)
        var isha = if (method.ishaMinutesAfterMaghrib != null) {
            sunset + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            sunAngleTime(jd, latitude, method.ishaAngle, isMorning = false)
        }

        // Yüksek enlem düzeltmesi
        if (highLatitudeRule != HighLatitudeRule.NONE) {
            val nightTime = timeDiff(sunset, sunrise)
            val fajrDiff = nightPortion(method.fajrAngle, highLatitudeRule) * nightTime
            if (fajr.isNaN() || timeDiff(fajr, sunrise) > fajrDiff) {
                fajr = sunrise - fajrDiff
            }
            if (method.ishaMinutesAfterMaghrib == null) {
                val ishaDiff = nightPortion(method.ishaAngle, highLatitudeRule) * nightTime
                if (isha.isNaN() || timeDiff(sunset, isha) > ishaDiff) {
                    isha = sunset + ishaDiff
                }
            }
        }

        // Yerel saat dilimine çevir
        val tzAdjust = tzHours - longitude / 15.0
        fajr = fixHour(fajr + tzAdjust)
        sunrise = fixHour(sunrise + tzAdjust)
        val dhuhrLocal = fixHour(dhuhr + tzAdjust + if (method == CalculationMethod.DIYANET) 5.0 / 60.0 else 0.0)
        val asrLocal = fixHour(asr + tzAdjust + if (method == CalculationMethod.DIYANET) 4.0 / 60.0 else 0.0)
        sunset = fixHour(sunset + tzAdjust + if (method == CalculationMethod.DIYANET) 7.0 / 60.0 else 0.0)
        isha = fixHour(isha + tzAdjust)
        if (method == CalculationMethod.DIYANET) {
            sunrise = fixHour(sunrise - 7.0 / 60.0)
        }

        return DailyPrayerTimes(
            dateMillis = cal.timeInMillis,
            imsak = toPrayerTimeItem(cal, PrayerName.IMSAK, fajr),
            gunes = toPrayerTimeItem(cal, PrayerName.GUNES, sunrise),
            ogle = toPrayerTimeItem(cal, PrayerName.OGLE, dhuhrLocal),
            ikindi = toPrayerTimeItem(cal, PrayerName.IKINDI, asrLocal),
            aksam = toPrayerTimeItem(cal, PrayerName.AKSAM, sunset),
            yatsi = toPrayerTimeItem(cal, PrayerName.YATSI, isha)
        )
    }

    fun getNextPrayer(
        nowMillis: Long,
        today: DailyPrayerTimes,
        tomorrow: DailyPrayerTimes
    ): NextPrayerInfo {
        val upcoming = today.allItems.firstOrNull { it.timestampMillis > nowMillis }
        return if (upcoming != null) {
            NextPrayerInfo(
                prayer = upcoming.prayer,
                targetMillis = upcoming.timestampMillis,
                formattedTime = upcoming.formatted,
                remainingMillis = (upcoming.timestampMillis - nowMillis).coerceAtLeast(0L)
            )
        } else {
            val nextImsak = tomorrow.imsak
            NextPrayerInfo(
                prayer = nextImsak.prayer,
                targetMillis = nextImsak.timestampMillis,
                formattedTime = nextImsak.formatted,
                remainingMillis = (nextImsak.timestampMillis - nowMillis).coerceAtLeast(0L)
            )
        }
    }

    fun calculateMonthly(
        startCalendar: Calendar,
        days: Int,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        asrJuristic: AsrJuristic,
        highLatitudeRule: HighLatitudeRule
    ): List<DailyPrayerTimes> {
        val result = mutableListOf<DailyPrayerTimes>()
        val cal = startCalendar.clone() as Calendar
        for (i in 0 until days) {
            result.add(calculateForDate(cal, latitude, longitude, method, asrJuristic, highLatitudeRule))
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return result
    }

    private fun toPrayerTimeItem(baseDate: Calendar, name: PrayerName, decimalHours: Double): PrayerTimeItem {
        val normalized = fixHour(decimalHours)
        val totalMinutes = (normalized * 60.0).roundToInt()
        val hour = (totalMinutes / 60) % 24
        val minute = totalMinutes % 60
        val itemCal = (baseDate.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return PrayerTimeItem(name, hour, minute, itemCal.timeInMillis)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqTime = q / 15.0 - fixHour(ra)
        return Pair(decl, eqTime)
    }

    private fun midDay(jd: Double): Double {
        val (_, eqTime) = sunPosition(jd + 0.5)
        return fixHour(12.0 - eqTime)
    }

    private fun sunAngleTime(jd: Double, lat: Double, angle: Double, isMorning: Boolean): Double {
        val t = if (isMorning) 0.25 else 0.75
        val (decl, _) = sunPosition(jd + t)
        val noon = midDay(jd)
        val cosVal = (-sinDeg(angle) - sinDeg(decl) * sinDeg(lat)) / (cosDeg(decl) * cosDeg(lat))
        if (cosVal < -1.0 || cosVal > 1.0) return Double.NaN
        val hourAngle = acosDeg(cosVal) / 15.0
        return noon + if (isMorning) -hourAngle else hourAngle
    }

    private fun asrTime(jd: Double, lat: Double, shadowFactor: Double): Double {
        val (decl, _) = sunPosition(jd + 0.54)
        val angle = -acotDeg(shadowFactor + tanDeg(abs(lat - decl)))
        return sunAngleTime(jd, lat, angle, isMorning = false)
    }

    private fun nightPortion(angle: Double, rule: HighLatitudeRule): Double = when (rule) {
        HighLatitudeRule.MIDDLE_OF_NIGHT -> 0.5
        HighLatitudeRule.ONE_SEVENTH -> 1.0 / 7.0
        HighLatitudeRule.ANGLE_BASED -> angle / 60.0
        HighLatitudeRule.NONE -> 0.0
    }

    private fun timeDiff(t1: Double, t2: Double): Double = fixHour(t2 - t1)

    private fun fixAngle(a: Double): Double {
        var r = a - 360.0 * floor(a / 360.0)
        if (r < 0) r += 360.0
        return r
    }

    private fun fixHour(a: Double): Double {
        var r = a - 24.0 * floor(a / 24.0)
        if (r < 0) r += 24.0
        return r
    }

    private fun sinDeg(d: Double) = sin(Math.toRadians(d))
    private fun cosDeg(d: Double) = cos(Math.toRadians(d))
    private fun tanDeg(d: Double) = tan(Math.toRadians(d))
    private fun asinDeg(x: Double) = Math.toDegrees(asin(x))
    private fun acosDeg(x: Double) = Math.toDegrees(acos(x))
    private fun atan2Deg(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun acotDeg(x: Double) = Math.toDegrees(atan(1.0 / x))
}
