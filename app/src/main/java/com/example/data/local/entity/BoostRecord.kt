package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "boost_records")
data class BoostRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val freedRamMb: Int,
    val beforeRamUsedMb: Int,
    val afterRamUsedMb: Int,
    val pingMs: Int,
    val batteryTempCelsius: Float,
    val boostMode: String,
    val message: String
)
