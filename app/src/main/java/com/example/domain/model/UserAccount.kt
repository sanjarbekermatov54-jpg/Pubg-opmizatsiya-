package com.example.domain.model

enum class UserRole(val displayNameUz: String, val displayNameEn: String) {
    FREE("Oddiy Foydalanuvchi", "Free Gamer"),
    PRO("PRO GAMER VIP", "PRO GAMER VIP"),
    ULTRA_VIP("ULTRA VIP (120 FPS)", "ULTRA VIP (120 FPS)"),
    ADMIN("BOSHQARUVCHI ADMIN", "SUPER ADMIN")
}

data class UserSession(
    val username: String,
    val role: UserRole,
    val isVipActive: Boolean,
    val expiresDateStr: String,
    val maxFpsUnlocked: Int,
    val pingBoosterPower: String
)

data class PricingPlan(
    val id: String,
    val nameUz: String,
    val nameEn: String,
    val priceUzs: String,
    val durationUz: String,
    val durationEn: String,
    val featuresUz: List<String>,
    val featuresEn: List<String>,
    val role: UserRole,
    val isPopular: Boolean = false,
    val badge: String? = null
)
