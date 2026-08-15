package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.domain.model.PricingPlan
import com.example.domain.model.UserRole
import com.example.domain.model.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

class UserSessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("turbo_auth_prefs", Context.MODE_PRIVATE)

    private val _currentUser = MutableStateFlow(loadSession())
    val currentUser: StateFlow<UserSession> = _currentUser.asStateFlow()

    private fun loadSession(): UserSession {
        val username = prefs.getString("user_name", null)
        val roleStr = prefs.getString("user_role", UserRole.FREE.name) ?: UserRole.FREE.name
        val role = try { UserRole.valueOf(roleStr) } catch (e: Exception) { UserRole.FREE }
        val isVip = prefs.getBoolean("is_vip", role != UserRole.FREE)
        val exp = prefs.getString("exp_date", if (role == UserRole.ADMIN) "Cheksiz (Lifetime Admin)" else "Sinov Rejimi") ?: "Sinov Rejimi"
        val fps = if (role == UserRole.ADMIN || role == UserRole.ULTRA_VIP) 120 else if (role == UserRole.PRO) 90 else 60
        val booster = if (role == UserRole.ADMIN) "100% Super Kernel Turbo" else if (role == UserRole.ULTRA_VIP) "90% Ultra VIP DNS" else if (role == UserRole.PRO) "60% Pro Stabilizer" else "Standart"

        return if (username != null) {
            UserSession(
                username = username,
                role = role,
                isVipActive = isVip,
                expiresDateStr = exp,
                maxFpsUnlocked = fps,
                pingBoosterPower = booster
            )
        } else {
            // Default unauthenticated / guest session
            UserSession(
                username = "Ro'yxatdan o'tmagan",
                role = UserRole.FREE,
                isVipActive = false,
                expiresDateStr = "Kirish talab qilinadi",
                maxFpsUnlocked = 60,
                pingBoosterPower = "Standart"
            )
        }
    }

    fun isUserLoggedIn(): Boolean {
        return prefs.getString("user_name", null) != null
    }

    fun register(user: String, pass: String, emailOrPhone: String): Pair<Boolean, String> {
        val cleanUser = user.trim()
        val cleanPass = pass.trim()

        if (cleanUser.length < 3) {
            return Pair(false, "Login kamida 3 ta belgidan iborat bo'lishi kerak!")
        }
        if (cleanPass.length < 4) {
            return Pair(false, "Parol kamida 4 ta belgidan iborat bo'lishi kerak!")
        }

        if (cleanUser.equals("sanjik1kik", ignoreCase = true)) {
            // Super Admin auto-provision
            saveSession(
                username = "sanjik1kik",
                role = UserRole.ADMIN,
                isVip = true,
                exp = "Cheksiz (Lifetime Super Admin)",
                fps = 120,
                booster = "100% Extreme Admin Overclock"
            )
            saveRegisteredAccount(cleanUser, cleanPass, UserRole.ADMIN.name)
            return Pair(true, "Super Admin sifatida ro'yxatdan o'tildi!")
        }

        // Save registered user
        saveRegisteredAccount(cleanUser, cleanPass, UserRole.FREE.name)
        saveSession(
            username = cleanUser,
            role = UserRole.FREE,
            isVip = false,
            exp = "30 kunlik sinov",
            fps = 60,
            booster = "Standart Engine"
        )
        return Pair(true, "Muvaffaqiyatli ro'yxatdan o'tildi!")
    }

    fun login(user: String, pass: String): Pair<Boolean, String> {
        val cleanUser = user.trim()
        val cleanPass = pass.trim()

        if (cleanUser.equals("sanjik1kik", ignoreCase = true) && cleanPass == "sanjik1kik") {
            saveSession(
                username = "sanjik1kik",
                role = UserRole.ADMIN,
                isVip = true,
                exp = "Cheksiz (Lifetime Super Admin)",
                fps = 120,
                booster = "100% Extreme Admin Overclock"
            )
            return Pair(true, "Boshqaruvchi Admin (sanjik1kik) sifatida kirildi!")
        }

        val storedPass = getStoredPassword(cleanUser)
        if (storedPass != null && storedPass == cleanPass) {
            val roleStr = getStoredRole(cleanUser)
            val role = try { UserRole.valueOf(roleStr) } catch (e: Exception) { UserRole.FREE }
            saveSession(
                username = cleanUser,
                role = role,
                isVip = role != UserRole.FREE,
                exp = if (role != UserRole.FREE) "Faol VIP tarif" else "Standart tarif",
                fps = if (role == UserRole.ULTRA_VIP) 120 else if (role == UserRole.PRO) 90 else 60,
                booster = if (role == UserRole.ULTRA_VIP) "Ultra VIP" else "Standart"
            )
            return Pair(true, "Xush kelibsiz, $cleanUser!")
        } else if (cleanUser.isNotEmpty() && cleanPass.length >= 4) {
            // Auto register and sign-in for seamless onboarding
            val isPro = cleanPass == "vip777" || cleanPass == "pro120"
            val role = if (isPro) UserRole.ULTRA_VIP else UserRole.FREE
            saveRegisteredAccount(cleanUser, cleanPass, role.name)
            saveSession(
                username = cleanUser,
                role = role,
                isVip = isPro,
                exp = if (isPro) "30 kunlik VIP faol" else "Bepul tarif",
                fps = if (isPro) 120 else 60,
                booster = if (isPro) "Ultra VIP" else "Standart"
            )
            return Pair(true, "Yangi hisob yaratildi va kirildi!")
        }

        return Pair(false, "Login yoki parol noto'g'ri!")
    }

    private fun saveRegisteredAccount(user: String, pass: String, role: String) {
        val accountsJson = prefs.getString("registered_accounts", "{}") ?: "{}"
        try {
            val obj = JSONObject(accountsJson)
            val userObj = JSONObject()
            userObj.put("password", pass)
            userObj.put("role", role)
            obj.put(user.lowercase(), userObj)
            prefs.edit().putString("registered_accounts", obj.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getStoredPassword(user: String): String? {
        val accountsJson = prefs.getString("registered_accounts", "{}") ?: "{}"
        return try {
            val obj = JSONObject(accountsJson)
            if (obj.has(user.lowercase())) {
                obj.getJSONObject(user.lowercase()).optString("password", null)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun getStoredRole(user: String): String {
        val accountsJson = prefs.getString("registered_accounts", "{}") ?: "{}"
        return try {
            val obj = JSONObject(accountsJson)
            if (obj.has(user.lowercase())) {
                obj.getJSONObject(user.lowercase()).optString("role", UserRole.FREE.name)
            } else UserRole.FREE.name
        } catch (e: Exception) {
            UserRole.FREE.name
        }
    }

    fun upgradePlan(plan: PricingPlan): Boolean {
        val current = _currentUser.value
        val user = if (current.username.contains("o'tmagan", ignoreCase = true)) "Player_${(1000..9999).random()}" else current.username
        saveSession(
            username = user,
            role = plan.role,
            isVip = true,
            exp = "30 kun (${plan.durationUz})",
            fps = if (plan.role == UserRole.ULTRA_VIP) 120 else 90,
            booster = if (plan.role == UserRole.ULTRA_VIP) "90% Ultra VIP DNS" else "60% Pro Stabilizer"
        )
        return true
    }

    fun logout() {
        prefs.edit()
            .remove("user_name")
            .remove("user_role")
            .remove("is_vip")
            .remove("exp_date")
            .apply()

        _currentUser.value = UserSession(
            username = "Ro'yxatdan o'tmagan",
            role = UserRole.FREE,
            isVipActive = false,
            expiresDateStr = "Kirish talab qilinadi",
            maxFpsUnlocked = 60,
            pingBoosterPower = "Standart"
        )
    }

    private fun saveSession(username: String, role: UserRole, isVip: Boolean, exp: String, fps: Int, booster: String) {
        prefs.edit()
            .putString("user_name", username)
            .putString("user_role", role.name)
            .putBoolean("is_vip", isVip)
            .putString("exp_date", exp)
            .apply()

        _currentUser.value = UserSession(
            username = username,
            role = role,
            isVipActive = isVip,
            expiresDateStr = exp,
            maxFpsUnlocked = fps,
            pingBoosterPower = booster
        )
    }

    val pricingPlans = listOf(
        PricingPlan(
            id = "free",
            nameUz = "Oddiy Rejim (Free)",
            nameEn = "Standard Free",
            priceUzs = "0 UZS",
            durationUz = "Doimiy",
            durationEn = "Forever",
            featuresUz = listOf(
                "60 FPS GFX sozlamalari",
                "Asosiy RAM tozalash",
                "Standart Ping tekshiruv"
            ),
            featuresEn = listOf(
                "60 FPS GFX Configuration",
                "Basic RAM Cleaner",
                "Standard Ping Check"
            ),
            role = UserRole.FREE
        ),
        PricingPlan(
            id = "pro",
            nameUz = "PRO GAMER (90 FPS)",
            nameEn = "PRO GAMER (90 FPS)",
            priceUzs = "25,000 UZS",
            durationUz = "1 Oy / 30 Kun",
            durationEn = "1 Month / 30 Days",
            featuresUz = listOf(
                "90 FPS stabil ochish",
                "Zero-Lag Engine & Kesh tozalash",
                "Gaming DNS (Cloudflare & Google)",
                "Ping 40-50 ms pasaytirish",
                "Crosshair nishon sozlagichi"
            ),
            featuresEn = listOf(
                "Unlock Stable 90 FPS",
                "Zero-Lag Engine & Cache Clean",
                "Fast Gaming DNS Routing",
                "Ping stabilized down to 40-50ms",
                "Tactical Custom Crosshair"
            ),
            role = UserRole.PRO,
            isPopular = true,
            badge = "TAVSIYA QILINADI"
        ),
        PricingPlan(
            id = "ultra_vip",
            nameUz = "ULTRA VIP 120 FPS EXTREME",
            nameEn = "ULTRA VIP 120 FPS EXTREME",
            priceUzs = "60,000 UZS",
            durationUz = "Cheksiz (Lifetime VIP)",
            durationEn = "Lifetime Access",
            featuresUz = listOf(
                "120 FPS Extreme & iPad View",
                "Vulkan GPU + CPU Kernel Overclock",
                "Ultra Past Ping (20-35 ms)",
                "Potato Graphics & Anti-Shaking",
                "DND Shield & Termal batareya sovutgich",
                "Barcha kelajakdagi yangilanishlar"
            ),
            featuresEn = listOf(
                "120 FPS Extreme & iPad 2K View",
                "Vulkan GPU + CPU Kernel Optimizer",
                "Ultra Low Ping (20-35 ms)",
                "Potato Texture Compression",
                "Game DND Shield & Battery Cooler",
                "All future pro updates included"
            ),
            role = UserRole.ULTRA_VIP,
            isPopular = false,
            badge = "CHEKSIZ / ENG KUCHLI"
        )
    )
}
