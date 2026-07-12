package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val durationDays: Int,
    val startDateMillis: Long,
    val colorPrimary: Long,
    val iconName: String,
    val notes: String,
    val isArchived: Boolean = false,
    val category: String = "Personal"
)

@Entity(
    tableName = "check_ins",
    foreignKeys = [
        ForeignKey(
            entity = Routine::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["routineId", "dayOffset"], unique = true)]
)
data class CheckIn(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val routineId: Int,
    val dayOffset: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val text: String = "",
    val photoUris: String = ""
)

data class RoutineWithProgress(
    val routine: Routine,
    val checkIns: List<CheckIn>
) {
    val completedDays: Int get() = checkIns.size
    val remainingDays: Int get() = routine.durationDays - completedDays
    val progressPercentage: Float get() = if (routine.durationDays > 0) completedDays.toFloat() / routine.durationDays else 0f
}
