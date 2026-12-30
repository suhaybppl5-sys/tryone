package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val durationDays: Int,
    val startDateEpochDay: Long,
    val isActive: Boolean,
    val status: String, // "active", "stopped", "replaced", "finished"
    val createdAtMillis: Long = System.currentTimeMillis(),
    val endedAtMillis: Long? = null,
    val groupId: String = "custom",
    val experimentId: String? = null,
    val iconKey: String = "spark",
    val accentHex: Long = 0xFFD6156CL,
    val baselineRating: Int = 3,
    val ratingLabel: String = "Progress"
) {
    companion object {
        const val STATUS_ACTIVE = "active"
        const val STATUS_STOPPED = "stopped"
        const val STATUS_REPLACED = "replaced"
        const val STATUS_FINISHED = "finished"
    }
}
