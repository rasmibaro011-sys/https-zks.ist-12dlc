package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.PerformanceMode

@Entity(tableName = "game_profiles")
data class GameProfileEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val isPinnedGame: Boolean = true,
    val performanceMode: String = PerformanceMode.RISE.name,
    val targetFps: Int = 120,
    val floatingHudEnabled: Boolean = true,
    val crosshairEnabled: Boolean = false,
    val lastBoostedAt: Long = 0L,
    val boostCount: Int = 0
)
