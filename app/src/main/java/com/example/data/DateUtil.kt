package com.example.data

import java.util.Calendar
import java.util.TimeZone

/**
 * API 24-compatible local date utility using epoch day integers.
 * Avoids java.time dependencies requiring core library desugaring on minSdk 24.
 */
object DateUtil {
    private const val MILLIS_PER_DAY = 86_400_000L
    private val UTC: TimeZone = TimeZone.getTimeZone("UTC")

    data class DateParts(
        val year: Int,
        val monthIndex: Int, // 0..11
        val dayOfMonth: Int, // 1..31
        val dayOfWeekMondayFirst: Int // 0 = Mon .. 6 = Sun
    ) {
        val dayOfWeekSaturdayFirst: Int
            get() = (dayOfWeekMondayFirst + 2) % 7 // 0 = Sat .. 6 = Fri
    }

    fun todayEpochDay(): Long {
        val local = Calendar.getInstance()
        return toEpochDay(
            year = local.get(Calendar.YEAR),
            monthIndex = local.get(Calendar.MONTH),
            dayOfMonth = local.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun toEpochDay(year: Int, monthIndex: Int, dayOfMonth: Int): Long {
        val cal = Calendar.getInstance(UTC).apply {
            clear()
            set(year, monthIndex, dayOfMonth, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return Math.floorDiv(cal.timeInMillis, MILLIS_PER_DAY)
    }

    fun partsFromEpochDay(epochDay: Long): DateParts {
        val cal = Calendar.getInstance(UTC).apply {
            clear()
            timeInMillis = epochDay * MILLIS_PER_DAY
        }
        val calDow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1 .. Sat=7
        val mondayFirst = if (calDow == Calendar.SUNDAY) 6 else calDow - 2
        return DateParts(
            year = cal.get(Calendar.YEAR),
            monthIndex = cal.get(Calendar.MONTH),
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
            dayOfWeekMondayFirst = mondayFirst
        )
    }

    fun formatShort(epochDay: Long, monthNames: List<String>): String {
        val p = partsFromEpochDay(epochDay)
        val month = monthNames.getOrElse(p.monthIndex) { "" }
        return "${p.dayOfMonth} $month"
    }

    fun formatMonthYear(year: Int, monthIndex: Int, monthNames: List<String>): String {
        val month = monthNames.getOrElse(monthIndex) { "" }
        return "$month $year"
    }

    fun formatFull(epochDay: Long, monthNames: List<String>): String {
        val p = partsFromEpochDay(epochDay)
        val month = monthNames.getOrElse(p.monthIndex) { "" }
        return "${p.dayOfMonth} $month ${p.year}"
    }
}
