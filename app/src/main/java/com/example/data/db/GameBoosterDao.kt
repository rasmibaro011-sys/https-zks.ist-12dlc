package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameBoosterDao {
    @Query("SELECT * FROM game_profiles ORDER BY isPinnedGame DESC, lastBoostedAt DESC, appName ASC")
    fun observeAllProfiles(): Flow<List<GameProfileEntity>>

    @Query("SELECT * FROM game_profiles WHERE packageName = :packageName LIMIT 1")
    suspend fun getProfile(packageName: String): GameProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: GameProfileEntity)

    @Query("DELETE FROM game_profiles WHERE packageName = :packageName")
    suspend fun deleteProfile(packageName: String)

    @Query("SELECT * FROM boost_sessions ORDER BY timestamp DESC LIMIT 20")
    fun observeRecentSessions(): Flow<List<BoostSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: BoostSessionEntity)

    @Query("SELECT COALESCE(SUM(ramFreedMb), 0) FROM boost_sessions")
    fun observeTotalRamFreedMb(): Flow<Int>

    @Query("SELECT COUNT(*) FROM boost_sessions")
    fun observeTotalBoostCount(): Flow<Int>
}
