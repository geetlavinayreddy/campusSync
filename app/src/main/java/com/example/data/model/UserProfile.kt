package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val id: String = "primary_profile",
    val studentName: String = "Alex Rivera",
    val university: String = "State University",
    val major: String = "Computer Science (AI & ML)",
    val branchCode: String = "CSE_AIML",
    val termOrSemester: String = "Fall 2026",
    val syncKey: String = "CAMPUS-" + UUID.randomUUID().toString().take(6).uppercase(),
    val defaultHourlyRate: Double = 16.50,
    val autoSyncEnabled: Boolean = true,
    val lastSyncEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)
