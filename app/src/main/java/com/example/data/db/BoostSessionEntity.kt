package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "boost_sessions")
data class BoostSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val packageName: String,
    val appName: String,
    val ramFreedMb: Int,
    val modeUsed: String,
    val tempCelsius: Float,
    val timestamp: Long = System.currentTimeMillis()
)
