package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ExamEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {
    @Query("SELECT * FROM exams WHERE isDeleted = 0 ORDER BY examDateEpochMs ASC")
    fun getAllActiveExams(): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams WHERE id = :id")
    suspend fun getExamById(id: String): ExamEntity?

    @Query("SELECT * FROM exams")
    suspend fun getAllForSync(): List<ExamEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: ExamEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExams(exams: List<ExamEntity>)

    @Update
    suspend fun updateExam(exam: ExamEntity)

    @Query("UPDATE exams SET studyStatus = :studyStatus, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun updateStudyStatus(id: String, studyStatus: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE exams SET isDeleted = 1, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM exams WHERE id = :id")
    suspend fun hardDelete(id: String)
}
