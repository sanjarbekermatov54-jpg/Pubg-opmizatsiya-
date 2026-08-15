package com.example.domain.model

data class DeviceStats(
    val totalRamMb: Long = 0,
    val usedRamMb: Long = 0,
    val freeRamMb: Long = 0,
    val ramUsagePercent: Int = 0,
    val batteryPercent: Int = 100,
    val batteryTempCelsius: Float = 32.0f,
    val isCharging: Boolean = false,
    val thermalStatus: ThermalLevel = ThermalLevel.NORMAL,
    val refreshRateHz: Int = 60,
    val cpuLoadPercent: Int = 24,
    val pingMs: Int = 38,
    val jitterMs: Int = 4,
    val packetLossPercent: Int = 0,
    val networkType: String = "Wi-Fi 5GHz",
    val deviceModel: String = "Android",
    val androidVersion: String = "14",
    val totalStorageGb: Float = 128f,
    val freeStorageGb: Float = 45f
)

enum class ThermalLevel(val labelUz: String, val labelEn: String, val colorHex: Long) {
    COOL("Sovuq (Optimal)", "Cool (Optimal)", 0xFF00E676),
    NORMAL("Normal", "Normal", 0xFF00E5FF),
    WARM("Iliq (Diqqat)", "Warm (Caution)", 0xFFFFAB00),
    OVERHEATED("Qizigan (Trottling)", "Overheated (Throttling)", 0xFFFF1744)
}

data class GamingServer(
    val id: String,
    val nameUz: String,
    val nameEn: String,
    val region: String,
    val host: String,
    val port: Int = 80,
    var pingMs: Int = -1,
    var status: String = "Ready"
)

data class DnsConfig(
    val name: String,
    val primaryIp: String,
    val secondaryIp: String,
    val tag: String,
    val bestFor: String
)

data class CrosshairSetting(
    val shape: CrosshairShape = CrosshairShape.CLASSIC_CROSS,
    val colorHex: Long = 0xFF00E676,
    val sizeDp: Int = 28,
    val thicknessDp: Int = 3,
    val dotSizeDp: Int = 4,
    val opacity: Float = 0.9f,
    val isEnabled: Boolean = false
)

enum class CrosshairShape(val title: String) {
    CLASSIC_CROSS("Classic Cross (+)"),
    DOT_ONLY("Center Dot (•)"),
    CIRCLE_DOT("Tactical Circle (⊙)"),
    DIAMOND("Cyber Diamond (◇)"),
    T_SHAPE("T-Reticule (⊤)")
}

data class InstalledGame(
    val packageName: String,
    val appName: String,
    val isInstalled: Boolean,
    val versionTag: String,
    val iconRes: Int? = null
)
