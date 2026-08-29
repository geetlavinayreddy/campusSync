package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class DeadlinePriority(val label: String, val level: Int) {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    URGENT("Urgent", 4);

    companion object {
        fun fromString(value: String): DeadlinePriority =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: MEDIUM
    }
}

enum class DeadlineStatus(val label: String) {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    companion object {
        fun fromString(value: String): DeadlineStatus =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: PENDING
    }
}

enum class AssignmentType(val label: String) {
    ASSIGNMENT("Assignment"),
    PROJECT("Project"),
    ESSAY("Essay / Paper"),
    LAB_REPORT("Lab Report"),
    PROBLEM_SET("Problem Set"),
    READING("Reading / Quiz Prep"),
    PRESENTATION("Presentation"),
    OTHER("Other");

    companion object {
        fun fromString(value: String): AssignmentType =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: ASSIGNMENT
    }
}

@Entity(
    tableName = "deadlines",
    indices = [
        androidx.room.Index(value = ["dueDateEpochMs"]),
        androidx.room.Index(value = ["isDeleted", "status"]),
        androidx.room.Index(value = ["courseCode"])
    ]
)
data class DeadlineEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val courseCode: String,
    val courseName: String = "",
    val dueDateEpochMs: Long,
    val priority: String = DeadlinePriority.MEDIUM.name,
    val status: String = DeadlineStatus.PENDING.name,
    val type: String = AssignmentType.ASSIGNMENT.name,
    val estimatedHours: Double = 2.0,
    val notes: String = "",
    val checklistItems: String = "", // Comma-separated or newline-separated checklist
    val submissionPlatform: String = "Canvas / Portal",
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
