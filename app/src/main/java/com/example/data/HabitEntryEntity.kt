package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "habit_entries",
    primaryKeys = ["habitId", "dayNumber"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["habitId"])]
)
data class HabitEntryEntity(
    val habitId: Long,
    val dayNumber: Int, // 1..durationDays
    val dateEpochDay: Long,
    val status: String, // "completed", "missed"
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val rating: Int? = null // Optional 1..5 rating per check-in
) {
    companion object {
        const val STATUS_COMPLETED = "completed"
        const val STATUS_MISSED = "missed"
    }
}
