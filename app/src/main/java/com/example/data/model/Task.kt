package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Priority level for academic tasks and assignments.
 */
enum class TaskPriority(val label: String, val level: Int) {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    URGENT("Urgent", 4);

    companion object {
        fun fromString(value: String): TaskPriority =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: MEDIUM
    }
}

/**
 * Completion and workflow status of an academic task.
 */
enum class TaskStatus(val label: String) {
    TODO("To Do"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    companion object {
        fun fromString(value: String): TaskStatus =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: TODO
    }
}

/**
 * Academic category/type of the deadline or task.
 */
enum class TaskCategory(val label: String) {
    ASSIGNMENT("Assignment"),
    PROJECT("Project"),
    LAB_REPORT("Lab Report"),
    PROBLEM_SET("Problem Set"),
    ESSAY("Essay / Paper"),
    READING("Reading / Quiz Prep"),
    PRESENTATION("Presentation"),
    EXAM_PREP("Exam Preparation"),
    GENERAL("General Task");

    companion object {
        fun fromString(value: String): TaskCategory =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: ASSIGNMENT
    }
}

/**
 * Room Entity representing an academic task or deadline stored locally on device.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val courseCode: String = "",
    val courseName: String = "",
    val dueDateEpochMs: Long = System.currentTimeMillis(),
    val priority: String = TaskPriority.MEDIUM.name,
    val status: String = TaskStatus.TODO.name,
    val category: String = TaskCategory.ASSIGNMENT.name,
    val estimatedMinutes: Int = 120,
    val submissionPlatform: String = "Canvas / Portal",
    val checklistItems: String = "",
    val isCompleted: Boolean = false,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
) {
    val isOverdue: Boolean
        get() = !isCompleted && dueDateEpochMs < System.currentTimeMillis()

    fun toDeadlineEntity(): DeadlineEntity {
        return DeadlineEntity(
            id = id,
            title = title,
            courseCode = courseCode,
            courseName = courseName,
            dueDateEpochMs = dueDateEpochMs,
            priority = priority,
            status = if (isCompleted) DeadlineStatus.COMPLETED.name else status,
            type = category,
            estimatedHours = estimatedMinutes / 60.0,
            notes = description,
            checklistItems = checklistItems,
            submissionPlatform = submissionPlatform,
            updatedAtEpochMs = updatedAtEpochMs,
            isDeleted = isDeleted
        )
    }

    companion object {
        fun fromDeadline(deadline: DeadlineEntity): TaskEntity {
            return TaskEntity(
                id = deadline.id,
                title = deadline.title,
                description = deadline.notes,
                courseCode = deadline.courseCode,
                courseName = deadline.courseName,
                dueDateEpochMs = deadline.dueDateEpochMs,
                priority = deadline.priority,
                status = deadline.status,
                category = deadline.type,
                estimatedMinutes = (deadline.estimatedHours * 60).toInt(),
                submissionPlatform = deadline.submissionPlatform,
                checklistItems = deadline.checklistItems,
                isCompleted = deadline.status == DeadlineStatus.COMPLETED.name,
                updatedAtEpochMs = deadline.updatedAtEpochMs,
                isDeleted = deadline.isDeleted
            )
        }
    }
}
