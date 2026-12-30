package com.example.data

import com.example.domain.DayCell
import com.example.domain.DayStatus
import com.example.domain.HabitProgress
import com.example.domain.HistoricalHabitSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class HabitRepository(
    private val dao: HabitDao,
    private val todayProvider: () -> Long = DateUtil::todayEpochDay
) {
    val activeHabitProgress: Flow<HabitProgress?> = combine(
        dao.observeActiveHabit(),
        dao.observeAllEntries()
    ) { active, allEntries ->
        active?.let { habit ->
            val entriesByDay = allEntries
                .filter { it.habitId == habit.id }
                .associateBy { it.dayNumber }
            buildProgress(habit, entriesByDay, todayProvider())
        }
    }

    val historySummaries: Flow<List<HistoricalHabitSummary>> = combine(
        dao.observeAllHabits(),
        dao.observeAllEntries()
    ) { habits, allEntries ->
        val entriesGrouped = allEntries.groupBy { it.habitId }
        habits
            .filter { !it.isActive }
            .map { habit ->
                val entries = entriesGrouped[habit.id].orEmpty()
                val ratings = entries.mapNotNull { it.rating }
                HistoricalHabitSummary(
                    habit = habit,
                    completedCount = entries.count { it.status == HabitEntryEntity.STATUS_COMPLETED },
                    missedCount = entries.count { it.status == HabitEntryEntity.STATUS_MISSED },
                    baselineRating = habit.baselineRating,
                    averageRating = if (ratings.isNotEmpty()) ratings.average().toFloat() else null
                )
            }
    }

    suspend fun startNewHabit(
        title: String,
        durationDays: Int,
        groupId: String = "custom",
        experimentId: String? = null,
        iconKey: String = "spark",
        accentHex: Long = 0xFFD6156CL,
        baselineRating: Int = 3,
        ratingLabel: String = "Progress"
    ): Long {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "Habit title cannot be empty" }
        require(durationDays in 1..365) { "Duration must be between 1 and 365 days" }

        val now = System.currentTimeMillis()
        val currentActives = dao.getActiveHabits()
        for (old in currentActives) {
            dao.deactivateHabit(
                id = old.id,
                status = HabitEntity.STATUS_REPLACED,
                endedAt = now
            )
        }

        val habit = HabitEntity(
            title = cleanTitle,
            durationDays = durationDays,
            startDateEpochDay = todayProvider(),
            isActive = true,
            status = HabitEntity.STATUS_ACTIVE,
            createdAtMillis = now,
            groupId = groupId,
            experimentId = experimentId,
            iconKey = iconKey,
            accentHex = accentHex,
            baselineRating = baselineRating.coerceIn(1, 5),
            ratingLabel = ratingLabel
        )
        return dao.insertHabit(habit)
    }

    suspend fun stopActiveHabit() {
        val now = System.currentTimeMillis()
        val actives = dao.getActiveHabits()
        for (habit in actives) {
            dao.deactivateHabit(
                id = habit.id,
                status = HabitEntity.STATUS_STOPPED,
                endedAt = now
            )
        }
    }

    suspend fun markToday(
        habit: HabitEntity,
        status: String,
        rating: Int? = null
    ): Boolean {
        val today = todayProvider()
        val dayNumber = (today - habit.startDateEpochDay).toInt() + 1
        if (dayNumber < 1 || dayNumber > habit.durationDays) {
            return false
        }
        val cleanRating = rating?.coerceIn(1, 5)
        val existing = dao.getEntry(habit.id, dayNumber)
        if (existing != null && existing.status == status && existing.rating == cleanRating) {
            return false
        }
        dao.upsertEntry(
            HabitEntryEntity(
                habitId = habit.id,
                dayNumber = dayNumber,
                dateEpochDay = today,
                status = status,
                updatedAtMillis = System.currentTimeMillis(),
                rating = cleanRating ?: existing?.rating
            )
        )
        return true
    }

    suspend fun restartSameHabit(habit: HabitEntity): Long {
        val now = System.currentTimeMillis()
        dao.deactivateHabit(
            id = habit.id,
            status = HabitEntity.STATUS_FINISHED,
            endedAt = now
        )
        return dao.insertHabit(
            habit.copy(
                id = 0L,
                startDateEpochDay = todayProvider(),
                isActive = true,
                status = HabitEntity.STATUS_ACTIVE,
                createdAtMillis = now,
                endedAtMillis = null
            )
        )
    }

    companion object {
        fun buildProgress(
            habit: HabitEntity,
            entriesByDay: Map<Int, HabitEntryEntity>,
            todayEpochDay: Long
        ): HabitProgress {
            val rawElapsedDay = (todayEpochDay - habit.startDateEpochDay).toInt() + 1
            val isCycleFinished = rawElapsedDay > habit.durationDays
            val currentDayNumber = rawElapsedDay.coerceIn(1, habit.durationDays)

            val days = (1..habit.durationDays).map { dayNum ->
                val dateEpoch = habit.startDateEpochDay + (dayNum - 1)
                val entry = entriesByDay[dayNum]
                val isToday = dateEpoch == todayEpochDay
                val isFuture = dateEpoch > todayEpochDay
                val isPast = dateEpoch < todayEpochDay

                val status = when {
                    entry?.status == HabitEntryEntity.STATUS_COMPLETED -> DayStatus.COMPLETED
                    entry?.status == HabitEntryEntity.STATUS_MISSED -> DayStatus.MISSED
                    isToday -> DayStatus.TODAY
                    isPast -> DayStatus.MISSED
                    else -> DayStatus.UPCOMING
                }

                DayCell(
                    dayNumber = dayNum,
                    epochDay = dateEpoch,
                    status = status,
                    rating = entry?.rating,
                    isToday = isToday,
                    isFuture = isFuture,
                    isPast = isPast,
                    hasRecordedEntry = entry != null
                )
            }

            val completedCount = days.count { it.status == DayStatus.COMPLETED }
            val missedCount = days.count { it.status == DayStatus.MISSED }
            val daysLeftCount = (habit.durationDays - completedCount - missedCount).coerceAtLeast(0)
            val elapsedDaysCount = rawElapsedDay.coerceIn(0, habit.durationDays)
            val denominator = if (elapsedDaysCount > 0) elapsedDaysCount else 1
            val percentage = ((completedCount * 100f) / denominator).toInt().coerceIn(0, 100)
            val ratings = days.mapNotNull { it.rating }
            val todayCell = days.firstOrNull { it.isToday }

            return HabitProgress(
                habit = habit,
                currentDayNumber = currentDayNumber,
                rawElapsedDay = rawElapsedDay,
                isCycleFinished = isCycleFinished,
                completedCount = completedCount,
                missedCount = missedCount,
                daysLeftCount = daysLeftCount,
                elapsedDaysCount = elapsedDaysCount,
                completionPercentage = percentage,
                averageRating = if (ratings.isNotEmpty()) ratings.average().toFloat() else null,
                todayStatus = todayCell?.status ?: DayStatus.UPCOMING,
                todayRating = todayCell?.rating,
                days = days
            )
        }
    }
}
