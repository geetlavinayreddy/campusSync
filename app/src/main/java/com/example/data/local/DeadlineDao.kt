package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DeadlineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeadlineDao {
    @Query("SELECT * FROM deadlines WHERE isDeleted = 0 ORDER BY dueDateEpochMs ASC")
    fun getAllActiveDeadlines(): Flow<List<DeadlineEntity>>

    @Query("SELECT * FROM deadlines WHERE isDeleted = 0 AND status != 'COMPLETED' ORDER BY dueDateEpochMs ASC")
    fun getPendingDeadlines(): Flow<List<DeadlineEntity>>

    @Query("SELECT * FROM deadlines WHERE id = :id")
    suspend fun getDeadlineById(id: String): DeadlineEntity?

    @Query("SELECT * FROM deadlines WHERE isDeleted = 0 AND courseCode = :courseCode ORDER BY dueDateEpochMs ASC")
    fun getDeadlinesByCourse(courseCode: String): Flow<List<DeadlineEntity>>

    @Query("SELECT * FROM deadlines WHERE isDeleted = 0 AND dueDateEpochMs BETWEEN :startEpochMs AND :endEpochMs ORDER BY dueDateEpochMs ASC")
    fun getDeadlinesBetween(startEpochMs: Long, endEpochMs: Long): Flow<List<DeadlineEntity>>

    @Query("SELECT * FROM deadlines WHERE isDeleted = 0 AND (title LIKE '%' || :query || '%' OR courseCode LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%') ORDER BY dueDateEpochMs ASC")
    fun searchDeadlines(query: String): Flow<List<DeadlineEntity>>

    @Query("SELECT * FROM deadlines")
    suspend fun getAllForSync(): List<DeadlineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeadline(deadline: DeadlineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeadlines(deadlines: List<DeadlineEntity>)

    @Update
    suspend fun updateDeadline(deadline: DeadlineEntity)

    @Query("UPDATE deadlines SET status = :newStatus, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, newStatus: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE deadlines SET isDeleted = 1, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM deadlines WHERE id = :id")
    suspend fun hardDelete(id: String)
}
