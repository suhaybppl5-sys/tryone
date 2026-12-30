package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE isActive = 1 ORDER BY id DESC LIMIT 1")
    fun observeActiveHabit(): Flow<HabitEntity?>

    @Query("SELECT * FROM habits ORDER BY createdAtMillis DESC, id DESC")
    fun observeAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE isActive = 1")
    suspend fun getActiveHabits(): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Query("UPDATE habits SET isActive = 0, status = :status, endedAtMillis = :endedAt WHERE id = :id")
    suspend fun deactivateHabit(id: Long, status: String, endedAt: Long)

    @Query("SELECT * FROM habit_entries WHERE habitId = :habitId ORDER BY dayNumber ASC")
    fun observeEntriesForHabit(habitId: Long): Flow<List<HabitEntryEntity>>

    @Query("SELECT * FROM habit_entries ORDER BY habitId ASC, dayNumber ASC")
    fun observeAllEntries(): Flow<List<HabitEntryEntity>>

    @Query("SELECT * FROM habit_entries WHERE habitId = :habitId AND dayNumber = :dayNumber LIMIT 1")
    suspend fun getEntry(habitId: Long, dayNumber: Int): HabitEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntry(entry: HabitEntryEntity)
}
