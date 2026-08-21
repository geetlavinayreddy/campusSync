package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 'primary_profile' LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 'primary_profile' LIMIT 1")
    suspend fun getUserProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfileEntity)

    @Update
    suspend fun updateUserProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET syncKey = :newSyncKey, updatedAtEpochMs = :updatedAt WHERE id = 'primary_profile'")
    suspend fun updateSyncKey(newSyncKey: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE user_profile SET lastSyncEpochMs = :syncEpochMs WHERE id = 'primary_profile'")
    suspend fun updateLastSync(syncEpochMs: Long)
}
