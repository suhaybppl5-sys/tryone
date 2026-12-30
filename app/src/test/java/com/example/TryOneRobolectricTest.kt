package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.DateUtil
import com.example.data.HabitEntity
import com.example.data.HabitEntryEntity
import com.example.data.HabitRepository
import com.example.data.PinHasher
import com.example.data.TryOneDatabase
import com.example.domain.DayStatus
import com.example.domain.ExperimentCatalog
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TryOneRobolectricTest {

    private lateinit var database: TryOneDatabase
    private var fakeTodayEpochDay: Long = 20_400L

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TryOneDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun appNameMatchesTryOne() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("TryOne", context.getString(R.string.app_name))
    }

    @Test
    fun catalogHas80ExperimentsIn10Groups() {
        assertEquals(10, ExperimentCatalog.groups.size)
        assertEquals(80, ExperimentCatalog.experiments.size)
        ExperimentCatalog.groups.forEach { group ->
            assertEquals(8, ExperimentCatalog.experimentsForGroup(group.id).size)
        }
        val sleepSearch = ExperimentCatalog.search("sleep", AppLanguage.ENGLISH)
        assertTrue(sleepSearch.isNotEmpty())
    }

    @Test
    fun pinHasherVerifiesAndRejectsWrongPin() {
        val salt = PinHasher.generateSalt()
        val hash = PinHasher.hashPin("1234", salt)
        assertTrue(PinHasher.verify("1234", salt, hash))
        assertFalse(PinHasher.verify("9999", salt, hash))
    }

    @Test
    fun dateUtilRoundTripIsConsistent() {
        val epoch = DateUtil.toEpochDay(2026, 11, 30)
        val parts = DateUtil.partsFromEpochDay(epoch)
        assertEquals(2026, parts.year)
        assertEquals(11, parts.monthIndex)
        assertEquals(30, parts.dayOfMonth)
    }

    @Test
    fun createTrackRatingsAndPreserveHistory() = runTest {
        val repo = HabitRepository(database.habitDao()) { fakeTodayEpochDay }

        repo.startNewHabit(
            title = "No phone in bed",
            durationDays = 21,
            groupId = "sleep",
            experimentId = "s1",
            iconKey = "no_phone",
            accentHex = 0xFF2F5BB8L,
            baselineRating = 2,
            ratingLabel = "Sleep"
        )

        var active = repo.activeHabitProgress.first()
        assertNotNull(active)
        assertEquals(21, active!!.habit.durationDays)
        assertEquals(21, active.daysLeftCount)
        assertEquals(2, active.habit.baselineRating)

        // Check in day 1 followed with rating 4
        assertTrue(repo.markToday(active.habit, HabitEntryEntity.STATUS_COMPLETED, 4))
        // Duplicate identical entry blocked
        assertFalse(repo.markToday(active.habit, HabitEntryEntity.STATUS_COMPLETED, 4))

        active = repo.activeHabitProgress.first()!!
        assertEquals(1, active.completedCount)
        assertEquals(20, active.daysLeftCount)
        assertEquals(4f, active.averageRating)

        // Advance day 2 missed
        fakeTodayEpochDay += 1
        assertTrue(repo.markToday(active.habit, HabitEntryEntity.STATUS_MISSED, 2))
        active = repo.activeHabitProgress.first()!!
        assertEquals(1, active.completedCount)
        assertEquals(1, active.missedCount)
        assertEquals(19, active.daysLeftCount)
        assertEquals(3f, active.averageRating)

        // Replace preserves history
        repo.startNewHabit("Read 10 pages", 14)
        assertEquals(1, repo.historySummaries.first().size)
        assertEquals(HabitEntity.STATUS_REPLACED, repo.historySummaries.first()[0].habit.status)

        repo.stopActiveHabit()
        assertNull(repo.activeHabitProgress.first())
        assertEquals(2, repo.historySummaries.first().size)
    }

    @Test
    fun buildProgressMatchesBrandGuidelineExample_9of11() {
        val start = 20_000L
        val today = start + 10
        val habit = HabitEntity(
            id = 1L,
            title = "Akhri 10 bog",
            durationDays = 30,
            startDateEpochDay = start,
            isActive = true,
            status = HabitEntity.STATUS_ACTIVE
        )
        val entries = mutableMapOf<Int, HabitEntryEntity>()
        listOf(1, 2, 3, 5, 6, 7, 8, 10, 11).forEach { d ->
            entries[d] = HabitEntryEntity(1L, d, start + d - 1, HabitEntryEntity.STATUS_COMPLETED)
        }
        listOf(4, 9).forEach { d ->
            entries[d] = HabitEntryEntity(1L, d, start + d - 1, HabitEntryEntity.STATUS_MISSED)
        }

        val progress = HabitRepository.buildProgress(habit, entries, today)
        assertEquals(11, progress.currentDayNumber)
        assertEquals(9, progress.completedCount)
        assertEquals(2, progress.missedCount)
        assertEquals(19, progress.daysLeftCount)
        assertEquals(11, progress.elapsedDaysCount)
        assertEquals(81, progress.completionPercentage)
        assertEquals(DayStatus.COMPLETED, progress.days[0].status)
        assertEquals(DayStatus.MISSED, progress.days[3].status)
        assertEquals(DayStatus.UPCOMING, progress.days[11].status)
    }
}
