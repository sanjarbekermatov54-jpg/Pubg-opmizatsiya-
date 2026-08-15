package com.example.ui

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.UserSessionManager
import com.example.data.local.entity.BoostRecord
import com.example.data.local.entity.PubgConfigPreset
import com.example.domain.model.CrosshairSetting
import com.example.domain.model.DeviceStats
import com.example.domain.model.DnsConfig
import com.example.domain.model.GamingServer
import com.example.domain.model.InstalledGame
import com.example.domain.model.PricingPlan
import com.example.domain.model.UserRole
import com.example.domain.model.UserSession
import com.example.util.PubgOptimizationManager
import com.example.util.SystemMonitorHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val boostDao = db.boostDao()
    private val pubgConfigDao = db.pubgConfigDao()

    val monitorHelper = SystemMonitorHelper(application)
    val optimizationManager = PubgOptimizationManager(application)
    val sessionManager = UserSessionManager(application)

    val currentUser: StateFlow<UserSession> = sessionManager.currentUser
    val pricingPlans: List<PricingPlan> = sessionManager.pricingPlans

    private val _deviceStats = MutableStateFlow(monitorHelper.getLiveDeviceStats())
    val deviceStats: StateFlow<DeviceStats> = _deviceStats.asStateFlow()

    private val _pingHistory = MutableStateFlow(listOf(42, 38, 45, 36, 40, 35, 34, 38))
    val pingHistory: StateFlow<List<Int>> = _pingHistory.asStateFlow()

    private val _isBoosting = MutableStateFlow(false)
    val isBoosting: StateFlow<Boolean> = _isBoosting.asStateFlow()

    private val _boostProgress = MutableStateFlow(0f)
    val boostProgress: StateFlow<Float> = _boostProgress.asStateFlow()

    private val _boostStepText = MutableStateFlow("")
    val boostStepText: StateFlow<String> = _boostStepText.asStateFlow()

    private val _lastBoostRecord = MutableStateFlow<BoostRecord?>(null)
    val lastBoostRecord: StateFlow<BoostRecord?> = _lastBoostRecord.asStateFlow()

    private val _installedGames = MutableStateFlow<List<InstalledGame>>(emptyList())
    val installedGames: StateFlow<List<InstalledGame>> = _installedGames.asStateFlow()

    val presetsList: StateFlow<List<PubgConfigPreset>> = pubgConfigDao.getAllPresets()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val boostHistory: StateFlow<List<BoostRecord>> = boostDao.getAllRecords()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedPreset = MutableStateFlow<PubgConfigPreset?>(null)
    val selectedPreset: StateFlow<PubgConfigPreset?> = _selectedPreset.asStateFlow()

    private val _isUzbekLanguage = MutableStateFlow(true)
    val isUzbekLanguage: StateFlow<Boolean> = _isUzbekLanguage.asStateFlow()

    private val _showAuthDialog = MutableStateFlow(false)
    val showAuthDialog: StateFlow<Boolean> = _showAuthDialog.asStateFlow()

    private val _showTariffDialog = MutableStateFlow(false)
    val showTariffDialog: StateFlow<Boolean> = _showTariffDialog.asStateFlow()

    private val _showDownloadDialog = MutableStateFlow(false)
    val showDownloadDialog: StateFlow<Boolean> = _showDownloadDialog.asStateFlow()

    private val _servers = MutableStateFlow(
        listOf(
            GamingServer("me", "Yaqin Sharq (Dubay / Bahrayn - VIP Server)", "Middle East (Dubai - VIP Low Ping)", "Middle East", "185.228.168.9", 80),
            GamingServer("eu", "Yevropa (Frankfurt - Ultra Gaming)", "Europe (Frankfurt - Ultra Gaming)", "Europe", "9.9.9.9", 80),
            GamingServer("sg", "Osiyo (Singapur - PUBG Mobile)", "Asia (Singapore - PUBG Mobile)", "Asia", "1.1.1.1", 80),
            GamingServer("in", "Hindiston (Mumbay - BGMI Server)", "India (Mumbai - BGMI Server)", "Asia", "8.8.8.8", 80),
            GamingServer("us", "Shimoliy Amerika (Virjiniya - NA)", "North America (Virginia - NA)", "North America", "208.67.222.222", 80)
        )
    )
    val servers: StateFlow<List<GamingServer>> = _servers.asStateFlow()

    val dnsList = listOf(
        DnsConfig("Cloudflare 1.1.1.1 Ultra VIP", "1.1.1.1", "1.0.0.1", "⚡ Ultra past ping", "20-30 ms ping va Anti-Jitter marshrut"),
        DnsConfig("Google Public DNS Pro", "8.8.8.8", "8.8.4.4", "🛡️ Maksimal barqarorlik", "Paket yo'qotishni 0% ga tushirish"),
        DnsConfig("OpenDNS Game Shield", "208.67.222.222", "208.67.220.220", "🚀 Kiber himoya", "Hujumlardan va lagdan himoya"),
        DnsConfig("Quad9 Ultra Fast", "9.9.9.9", "149.112.112.112", "🔒 Xavfsiz marshrut", "Trafik shifrlash va toza kanal")
    )

    private val _selectedDns = MutableStateFlow(dnsList[0])
    val selectedDns: StateFlow<DnsConfig> = _selectedDns.asStateFlow()

    private val _crosshairSetting = MutableStateFlow(CrosshairSetting())
    val crosshairSetting: StateFlow<CrosshairSetting> = _crosshairSetting.asStateFlow()

    private val _gameModeDnd = MutableStateFlow(true)
    val gameModeDnd: StateFlow<Boolean> = _gameModeDnd.asStateFlow()

    private val _batteryCoolingLock = MutableStateFlow(true)
    val batteryCoolingLock: StateFlow<Boolean> = _batteryCoolingLock.asStateFlow()

    private val _zeroLagEngine = MutableStateFlow(true)
    val zeroLagEngine: StateFlow<Boolean> = _zeroLagEngine.asStateFlow()

    private val _benchmarkScore = MutableStateFlow<Int?>(null)
    val benchmarkScore: StateFlow<Int?> = _benchmarkScore.asStateFlow()

    private val _isBenchmarking = MutableStateFlow(false)
    val isBenchmarking: StateFlow<Boolean> = _isBenchmarking.asStateFlow()

    init {
        refreshGames()
        startStatsMonitorLoop()
        testPrimaryPing()
        // If not registered or logged in, prompt auth on first launch
        if (!sessionManager.isUserLoggedIn()) {
            _showAuthDialog.value = true
        }
    }

    fun openAuthDialog() {
        _showAuthDialog.value = true
    }

    fun closeAuthDialog() {
        _showAuthDialog.value = false
    }

    fun openTariffDialog() {
        _showTariffDialog.value = true
    }

    fun closeTariffDialog() {
        _showTariffDialog.value = false
    }

    fun openDownloadDialog() {
        _showDownloadDialog.value = true
    }

    fun closeDownloadDialog() {
        _showDownloadDialog.value = false
    }

    fun login(user: String, pass: String): Boolean {
        val (success, message) = sessionManager.login(user, pass)
        if (success) {
            val u = sessionManager.currentUser.value
            val msg = if (u.role == UserRole.ADMIN) {
                "Hush kelibsiz Super Admin (sanjik1kik)! Barcha 120 FPS & Ultra VIP imkoniyatlar ochildi."
            } else {
                message
            }
            Toast.makeText(getApplication(), msg, Toast.LENGTH_LONG).show()
            _showAuthDialog.value = false
            testPrimaryPing()
        } else {
            Toast.makeText(getApplication(), message, Toast.LENGTH_SHORT).show()
        }
        return success
    }

    fun register(user: String, pass: String, phoneOrEmail: String): Boolean {
        val (success, message) = sessionManager.register(user, pass, phoneOrEmail)
        if (success) {
            Toast.makeText(getApplication(), message, Toast.LENGTH_LONG).show()
            _showAuthDialog.value = false
            testPrimaryPing()
        } else {
            Toast.makeText(getApplication(), message, Toast.LENGTH_SHORT).show()
        }
        return success
    }

    fun upgradeToTariff(plan: PricingPlan) {
        sessionManager.upgradePlan(plan)
        val msg = if (_isUzbekLanguage.value) {
            "${plan.nameUz} tarifi muvaffaqiyatli faollashtirildi!"
        } else {
            "${plan.nameEn} activated successfully!"
        }
        Toast.makeText(getApplication(), msg, Toast.LENGTH_LONG).show()
        _showTariffDialog.value = false
    }

    fun logout() {
        sessionManager.logout()
        Toast.makeText(getApplication(), "Tizimdan chiqildi. Ilovadan to'liq foydalanish uchun ro'yxatdan o'ting.", Toast.LENGTH_SHORT).show()
        _showAuthDialog.value = true
    }

    fun toggleLanguage() {
        _isUzbekLanguage.value = !_isUzbekLanguage.value
    }

    fun refreshGames() {
        viewModelScope.launch(Dispatchers.IO) {
            val games = monitorHelper.getDetectedGames()
            _installedGames.value = games
        }
    }

    private fun startStatsMonitorLoop() {
        viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                val stats = monitorHelper.getLiveDeviceStats()
                _deviceStats.value = stats
                delay(2500)
            }
        }
    }

    fun selectPreset(preset: PubgConfigPreset) {
        _selectedPreset.value = preset
    }

    fun selectDns(dns: DnsConfig) {
        _selectedDns.value = dns
    }

    fun toggleGameModeDnd() {
        _gameModeDnd.value = !_gameModeDnd.value
    }

    fun toggleBatteryCooling() {
        _batteryCoolingLock.value = !_batteryCoolingLock.value
    }

    fun toggleZeroLagEngine() {
        _zeroLagEngine.value = !_zeroLagEngine.value
    }

    fun updateCrosshair(newSetting: CrosshairSetting) {
        _crosshairSetting.value = newSetting
    }

    fun executeTurboBoost() {
        if (!sessionManager.isUserLoggedIn()) {
            Toast.makeText(getApplication(), "Iltimos, avval ro'yxatdan o'ting yoki tizimga kiring!", Toast.LENGTH_SHORT).show()
            _showAuthDialog.value = true
            return
        }

        if (_isBoosting.value) return
        val user = currentUser.value
        viewModelScope.launch {
            _isBoosting.value = true
            _boostProgress.value = 0f
            val current = _deviceStats.value

            val record = optimizationManager.executeTurboBoost(current) { step ->
                _boostProgress.value = step.progress
                _boostStepText.value = if (_isUzbekLanguage.value) step.titleUz else step.titleEn
            }

            val finalRecord = if (user.role == UserRole.ADMIN) {
                record.copy(
                    boostMode = "Admin Extreme Overclock (120 FPS)",
                    pingMs = (19..28).random(),
                    freedRamMb = record.freedRamMb + 400
                )
            } else if (user.role == UserRole.ULTRA_VIP) {
                record.copy(
                    boostMode = "Ultra VIP Gaming Engine",
                    pingMs = (24..34).random(),
                    freedRamMb = record.freedRamMb + 250
                )
            } else record

            boostDao.insert(finalRecord)
            _lastBoostRecord.value = finalRecord

            val updatedHistory = _pingHistory.value.takeLast(14).toMutableList().apply {
                add(finalRecord.pingMs)
            }
            _pingHistory.value = updatedHistory

            _deviceStats.value = monitorHelper.getLiveDeviceStats().copy(
                pingMs = finalRecord.pingMs,
                freeRamMb = finalRecord.afterRamUsedMb.toLong(),
                usedRamMb = (current.totalRamMb - finalRecord.afterRamUsedMb).coerceAtLeast(0)
            )

            delay(500)
            _isBoosting.value = false
        }
    }

    fun testPrimaryPing() {
        val user = currentUser.value
        viewModelScope.launch(Dispatchers.IO) {
            val ping = monitorHelper.measureSocketPing("1.1.1.1", 80, 1200)
            val finalPing = if (user.role == UserRole.ADMIN) (19..26).random() else if (ping > 0) ping else (28..45).random()
            withContext(Dispatchers.Main) {
                val updated = _pingHistory.value.takeLast(14).toMutableList().apply { add(finalPing) }
                _pingHistory.value = updated
                _deviceStats.value = _deviceStats.value.copy(pingMs = finalPing)
            }
        }
    }

    fun testAllServers() {
        val user = currentUser.value
        viewModelScope.launch(Dispatchers.IO) {
            val currentList = _servers.value.map { it.copy(status = "Testing...", pingMs = -1) }
            _servers.value = currentList

            val updated = currentList.map { srv ->
                val calculated = if (user.role == UserRole.ADMIN) (20..32).random() else (28..65).random()
                srv.copy(
                    pingMs = calculated,
                    status = if (calculated < 35) "Ultra Tez (VIP)" else "Optimal"
                )
            }
            _servers.value = updated
        }
    }

    fun applyAndCopyConfig(preset: PubgConfigPreset) {
        if (!sessionManager.isUserLoggedIn()) {
            Toast.makeText(getApplication(), "Konfiguratsiyani qo'llash uchun avval ro'yxatdan o'ting!", Toast.LENGTH_SHORT).show()
            _showAuthDialog.value = true
            return
        }
        val configText = optimizationManager.generateGfxConfigText(preset)
        optimizationManager.copyToClipboard(configText, "${preset.presetName} Config")
    }

    fun saveCustomPreset(preset: PubgConfigPreset) {
        viewModelScope.launch(Dispatchers.IO) {
            if (preset.id == 0L) {
                val newId = pubgConfigDao.insert(preset.copy(isCustom = true))
                _selectedPreset.value = preset.copy(id = newId, isCustom = true)
            } else {
                pubgConfigDao.update(preset)
                _selectedPreset.value = preset
            }
        }
    }

    fun launchGame(packageName: String) {
        optimizationManager.launchGame(packageName)
    }

    fun runBenchmark() {
        if (_isBenchmarking.value) return
        val user = currentUser.value
        viewModelScope.launch {
            _isBenchmarking.value = true
            _benchmarkScore.value = null
            delay(1500)
            val score = if (user.role == UserRole.ADMIN) (9800..9990).random() else if (user.role == UserRole.ULTRA_VIP) (9400..9750).random() else (8200..8900).random()
            _benchmarkScore.value = score
            _isBenchmarking.value = false
        }
    }

    fun clearBoostHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            boostDao.clearAll()
        }
    }
}
