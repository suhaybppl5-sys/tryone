package com.example.domain

import com.example.data.HabitEntity
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.AppAccentColor
import com.example.ui.theme.AppFontFamily
import com.example.ui.theme.AppThemeMode

/**
 * The 4 hero card Day Tracker styles shown in Appearance settings.
 */
enum class DayTrackerStyle(val key: String) {
    RING("ring"),
    CALENDAR("calendar"),
    PATH("path"),
    BARS("bars");

    companion object {
        fun fromKey(key: String?): DayTrackerStyle =
            entries.firstOrNull { it.key == key } ?: RING
    }
}

enum class AutoLockTimeout(val key: String, val millis: Long) {
    OFF("off", -1L),
    IMMEDIATE("immediate", 0L),
    ONE_MIN("1_min", 60_000L),
    FIVE_MIN("5_min", 300_000L);

    companion object {
        fun fromKey(key: String?): AutoLockTimeout =
            entries.firstOrNull { it.key == key } ?: OFF
    }
}

enum class DayStatus {
    COMPLETED,
    MISSED,
    TODAY,
    UPCOMING
}

data class DayCell(
    val dayNumber: Int, // 1..durationDays
    val epochDay: Long,
    val status: DayStatus,
    val rating: Int? = null, // 1..5 optional daily rating
    val isToday: Boolean,
    val isFuture: Boolean,
    val isPast: Boolean,
    val hasRecordedEntry: Boolean
)

data class HabitProgress(
    val habit: HabitEntity,
    val currentDayNumber: Int, // 1..durationDays (clamped)
    val rawElapsedDay: Int, // today - start + 1
    val isCycleFinished: Boolean,
    val completedCount: Int,
    val missedCount: Int,
    val daysLeftCount: Int,
    val elapsedDaysCount: Int,
    val completionPercentage: Int,
    val averageRating: Float?,
    val todayStatus: DayStatus,
    val todayRating: Int?,
    val days: List<DayCell>
)

data class HistoricalHabitSummary(
    val habit: HabitEntity,
    val completedCount: Int,
    val missedCount: Int,
    val baselineRating: Int,
    val averageRating: Float?
)

data class AppPreferences(
    val trackerStyle: DayTrackerStyle = DayTrackerStyle.RING,
    val fontFamily: AppFontFamily = AppFontFamily.POPPINS,
    val fontScale: Float = 1.0f,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val accentColor: AppAccentColor = AppAccentColor.PINK,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val userName: String = "",
    val pinHash: String? = null,
    val pinSalt: String? = null,
    val autoLockTimeout: AutoLockTimeout = AutoLockTimeout.OFF
) {
    val hasPinEnabled: Boolean get() = !pinHash.isNullOrEmpty() && !pinSalt.isNullOrEmpty()
}
