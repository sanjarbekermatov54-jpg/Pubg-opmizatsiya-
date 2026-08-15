package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pubg_config_presets")
data class PubgConfigPreset(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val presetName: String,
    val gameVersion: String = "Global", // Global, KR, BGMI, VN, TW, Lite
    val resolution: String = "1080p (FHD)", // 720p, 1080p, 1440p, 2K iPad View
    val graphics: String = "Smooth", // Smooth, Balanced, HD, HDR, Ultra HD
    val fpsTarget: String = "90 FPS", // 60 FPS, 90 FPS, 120 FPS Extreme
    val antiAliasing: String = "Close", // Close, 2X, 4X
    val style: String = "Classic", // Classic, Colorful, Realistic, Soft, Movie
    val shadows: Boolean = false,
    val vulkanGpu: Boolean = true,
    val zeroLagMode: Boolean = true,
    val potatoGraphics: Boolean = false,
    val soundQuality: String = "Ultra", // Low, High, Ultra
    val isCustom: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
