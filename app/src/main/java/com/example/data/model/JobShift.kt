package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class ShiftStatus(val label: String) {
    SCHEDULED("Scheduled"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    SWAP_OFFERED("Swap Offered"),
    CANCELLED("Cancelled");

    companion object {
        fun fromString(value: String): ShiftStatus =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: SCHEDULED
    }
}

@Entity(
    tableName = "job_shifts",
    indices = [
        androidx.room.Index(value = ["shiftDateEpochMs"]),
        androidx.room.Index(value = ["isDeleted"]),
        androidx.room.Index(value = ["workplaceName"])
    ]
)
data class JobShiftEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val workplaceName: String, // e.g. "Campus Library", "University Dining", "Lab Assistant"
    val roleTitle: String = "Student Staff",
    val shiftDateEpochMs: Long,
    val startTime: String = "13:00", // "13:00" or "01:00 PM"
    val endTime: String = "17:00",   // "17:00" or "05:00 PM"
    val durationHours: Double = 4.0,
    val hourlyWage: Double = 16.50,
    val unpaidBreakMinutes: Int = 0,
    val status: String = ShiftStatus.SCHEDULED.name,
    val location: String = "Student Center",
    val supervisorOrContact: String = "",
    val notes: String = "",
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
) {
    val totalEarnings: Double
        get() {
            val netHours = (durationHours - (unpaidBreakMinutes / 60.0)).coerceAtLeast(0.0)
            return netHours * hourlyWage
        }
}
