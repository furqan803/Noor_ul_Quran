package com.example.data.local

import android.os.Build
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class PrayerCity(
    val key: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

data class PrayerEntry(
    val name: String,
    val minutesFromMidnight: Int,
    val formattedTime: String,
    val compactTime: String = formattedTime.substringBefore(" ")
)

data class PrayerSchedule(
    val city: PrayerCity,
    val hijriDateLabel: String,
    val entries: List<PrayerEntry>,
    val currentPrayerName: String,
    val nextPrayerName: String,
    val nextPrayerTime: String,
    val remainingLabel: String,
    val activeIndex: Int
)

object PrayerTimeCalculator {

    val CITIES = listOf(
        PrayerCity("multan", "Multan", "Pakistan", 30.1575, 71.5249, "Asia/Karachi"),
        PrayerCity("lahore", "Lahore", "Pakistan", 31.5204, 74.3587, "Asia/Karachi"),
        PrayerCity("karachi", "Karachi", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        PrayerCity("islamabad", "Islamabad", "Pakistan", 33.6844, 73.0479, "Asia/Karachi"),
        PrayerCity("makkah", "Makkah", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        PrayerCity("madinah", "Madinah", "Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh"),
        PrayerCity("dubai", "Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
        PrayerCity("london", "London", "UK", 51.5072, -0.1276, "Europe/London"),
        PrayerCity("toronto", "Toronto", "Canada", 43.6532, -79.3832, "America/Toronto")
    )

    fun cityByKey(key: String): PrayerCity =
        CITIES.firstOrNull { it.key == key } ?: CITIES.first()

    fun computeSchedule(cityKey: String, nowMillis: Long = System.currentTimeMillis()): PrayerSchedule {
        val city = cityByKey(cityKey)
        val tz = TimeZone.getTimeZone(city.timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }

        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = tz.getOffset(nowMillis) / 3600000.0

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val (decl, eqt) = sunPosition(jd)

        val transit = 12.0 + tzOffsetHours - city.longitude / 15.0 - eqt
        val fajrAngle = 18.0
        val ishaAngle = 18.0

        val fajr = transit - hourAngle(city.latitude, decl, -fajrAngle)
        val sunrise = transit - hourAngle(city.latitude, decl, -0.833)
        val dhuhr = transit + 2.0 / 60.0
        val asr = transit + asrHourAngle(city.latitude, decl, shadowFactor = 1.0)
        val maghrib = transit + hourAngle(city.latitude, decl, -0.833)
        val isha = transit + hourAngle(city.latitude, decl, -ishaAngle)

        val entries = listOf(
            toEntry("Fajr", fajr),
            toEntry("Zuhr", dhuhr),
            toEntry("Asr", asr),
            toEntry("Maghrib", maghrib),
            toEntry("Isha", isha)
        )

        val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        var currentIdx = 4
        var nextIdx = 0
        for (i in entries.indices) {
            if (nowMinutes >= entries[i].minutesFromMidnight) {
                currentIdx = i
                nextIdx = (i + 1) % entries.size
            }
        }
        if (nowMinutes < entries.first().minutesFromMidnight) {
            currentIdx = 4
            nextIdx = 0
        }

        val currentPrayer = if (nowMinutes < entries.first().minutesFromMidnight) {
            "Isha"
        } else {
            entries[currentIdx].name
        }
        val nextEntry = entries[nextIdx]
        var diffMin = nextEntry.minutesFromMidnight - nowMinutes
        if (diffMin <= 0) diffMin += 24 * 60
        val remH = diffMin / 60
        val remM = diffMin % 60
        val remainingLabel = if (remH > 0) "${remH}h ${remM}m" else "${remM}m"

        return PrayerSchedule(
            city = city,
            hijriDateLabel = formatHijriDate(year, month, day),
            entries = entries,
            currentPrayerName = currentPrayer,
            nextPrayerName = nextEntry.name,
            nextPrayerTime = nextEntry.formattedTime,
            remainingLabel = remainingLabel,
            activeIndex = currentIdx
        )
    }

    private fun toEntry(name: String, hours: Double): PrayerEntry {
        val normalized = ((hours % 24.0) + 24.0) % 24.0
        val totalMinutes = kotlin.math.round(normalized * 60.0).toInt() % (24 * 60)
        val h24 = totalMinutes / 60
        val m = totalMinutes % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        val formatted = String.format(Locale.US, "%d:%02d %s", h12, m, amPm)
        val compact = String.format(Locale.US, "%d:%02d", h12, m)
        return PrayerEntry(
            name = name,
            minutesFromMidnight = totalMinutes,
            formattedTime = formatted,
            compactTime = compact
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2(cosDeg(e) * sinDeg(l), cosDeg(l)) * 180.0 / PI / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asin(sinDeg(e) * sinDeg(l)) * 180.0 / PI
        return decl to eqt
    }

    private fun hourAngle(lat: Double, decl: Double, sunElevationDeg: Double): Double {
        val num = sinDeg(sunElevationDeg) - sinDeg(lat) * sinDeg(decl)
        val den = cosDeg(lat) * cosDeg(decl)
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        return acos(ratio) * 180.0 / PI / 15.0
    }

    private fun asrHourAngle(lat: Double, decl: Double, shadowFactor: Double): Double {
        val angle = atan(1.0 / (shadowFactor + tan(kotlin.math.abs(lat - decl) * PI / 180.0))) * 180.0 / PI
        return hourAngle(lat, decl, angle)
    }

    private fun sinDeg(deg: Double) = sin(deg * PI / 180.0)
    private fun cosDeg(deg: Double) = cos(deg * PI / 180.0)
    private fun fixAngle(a: Double): Double {
        val r = a - 360.0 * floor(a / 360.0)
        return if (r < 0) r + 360.0 else r
    }

    private fun fixHour(h: Double): Double {
        val r = h - 24.0 * floor(h / 24.0)
        return if (r < 0) r + 24.0 else r
    }

    private fun formatHijriDate(year: Int, month: Int, day: Int): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return try {
                val hijri = HijrahDate.from(LocalDate.of(year, month, day))
                val hDay = hijri.get(ChronoField.DAY_OF_MONTH)
                val hMonth = hijri.get(ChronoField.MONTH_OF_YEAR)
                val hYear = hijri.get(ChronoField.YEAR_OF_ERA)
                val monthName = HIJRI_MONTHS.getOrElse(hMonth - 1) { "Hijri" }
                "$hDay $monthName $hYear"
            } catch (_: Exception) {
                "$day/$month/$year"
            }
        }
        return "$day/$month/$year"
    }

    private val HIJRI_MONTHS = listOf(
        "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani",
        "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhul Qi'dah", "Dhul Hijjah"
    )
}
