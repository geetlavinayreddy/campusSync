package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class ExamType(val label: String) {
    MIDTERM("Midterm Exam"),
    FINAL("Final Exam"),
    QUIZ("Pop Quiz / Unit Test"),
    LAB_PRACTICAL("Lab Practical"),
    ORAL_DEFENSE("Oral Exam / Defense"),
    PRESENTATION("Final Presentation");

    companion object {
        fun fromString(value: String): ExamType =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: MIDTERM
    }
}

enum class StudyStatus(val label: String, val progress: Float) {
    NOT_STARTED("Not Started", 0.0f),
    REVIEWING_NOTES("Reviewing Notes", 0.35f),
    PRACTICE_PROBLEMS("Practice Problems", 0.70f),
    READY("Exam Ready!", 1.0f);

    companion object {
        fun fromString(value: String): StudyStatus =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: NOT_STARTED
    }
}

@Entity(
    tableName = "exams",
    indices = [
        androidx.room.Index(value = ["examDateEpochMs"]),
        androidx.room.Index(value = ["isDeleted"]),
        androidx.room.Index(value = ["courseCode"])
    ]
)
data class ExamEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val courseCode: String,
    val courseName: String = "",
    val title: String,
    val examType: String = ExamType.MIDTERM.name,
    val examDateEpochMs: Long,
    val startTimeString: String = "09:00 AM",
    val endTimeString: String = "11:00 AM",
    val durationMinutes: Int = 120,
    val location: String = "Hall A - Room 101",
    val seatNumber: String = "",
    val weightagePercent: Int = 25,
    val syllabusTopics: String = "", // Comma/newline separated
    val studyStatus: String = StudyStatus.NOT_STARTED.name,
    val targetScore: String = "A",
    val notes: String = "",
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
