package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.JobShiftEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JobShiftDao {
    @Query("SELECT * FROM job_shifts WHERE isDeleted = 0 ORDER BY shiftDateEpochMs ASC")
    fun getAllActiveShifts(): Flow<List<JobShiftEntity>>

    @Query("SELECT * FROM job_shifts WHERE id = :id")
    suspend fun getShiftById(id: String): JobShiftEntity?

    @Query("SELECT * FROM job_shifts WHERE isDeleted = 0 AND shiftDateEpochMs >= :fromEpochMs ORDER BY shiftDateEpochMs ASC")
    fun getUpcomingShifts(fromEpochMs: Long = System.currentTimeMillis()): Flow<List<JobShiftEntity>>

    @Query("SELECT * FROM job_shifts WHERE isDeleted = 0 AND shiftDateEpochMs BETWEEN :startEpochMs AND :endEpochMs ORDER BY shiftDateEpochMs ASC")
    fun getShiftsBetween(startEpochMs: Long, endEpochMs: Long): Flow<List<JobShiftEntity>>

    @Query("SELECT * FROM job_shifts WHERE isDeleted = 0 AND workplaceName = :workplaceName ORDER BY shiftDateEpochMs ASC")
    fun getShiftsByWorkplace(workplaceName: String): Flow<List<JobShiftEntity>>

    @Query("SELECT * FROM job_shifts")
    suspend fun getAllForSync(): List<JobShiftEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShift(shift: JobShiftEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShifts(shifts: List<JobShiftEntity>)

    @Update
    suspend fun updateShift(shift: JobShiftEntity)

    @Query("UPDATE job_shifts SET status = :newStatus, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun updateShiftStatus(id: String, newStatus: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE job_shifts SET isDeleted = 1, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM job_shifts WHERE id = :id")
    suspend fun hardDelete(id: String)
}
