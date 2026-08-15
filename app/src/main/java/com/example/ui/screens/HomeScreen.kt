package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.UserRole
import com.example.ui.MainViewModel
import com.example.ui.components.CyberDial
import com.example.ui.components.DownloadApkDialog
import com.example.ui.components.LoginDialog
import com.example.ui.components.PricingPlansDialog
import com.example.ui.components.PulseTurboButton
import com.example.ui.theme.CyberCardBg
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToGfx: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.deviceStats.collectAsState()
    val isBoosting by viewModel.isBoosting.collectAsState()
    val boostProgress by viewModel.boostProgress.collectAsState()
    val boostStepText by viewModel.boostStepText.collectAsState()
    val lastBoost by viewModel.lastBoostRecord.collectAsState()
    val games by viewModel.installedGames.collectAsState()
    val isUzbek by viewModel.isUzbekLanguage.collectAsState()
    val user by viewModel.currentUser.collectAsState()
    val showAuth by viewModel.showAuthDialog.collectAsState()
    val showTariff by viewModel.showTariffDialog.collectAsState()
    val showDownload by viewModel.showDownloadDialog.collectAsState()

    if (showAuth) {
        LoginDialog(
            onDismiss = { viewModel.closeAuthDialog() },
            onLogin = { u, p -> viewModel.login(u, p) },
            onRegister = { u, p, e -> viewModel.register(u, p, e) },
            isUzbek = isUzbek
        )
    }

    if (showTariff) {
        PricingPlansDialog(
            plans = viewModel.pricingPlans,
            currentUser = user,
            onSelectPlan = { viewModel.upgradeToTariff(it) },
            onDismiss = { viewModel.closeTariffDialog() },
            isUzbek = isUzbek
        )
    }

    if (showDownload) {
        DownloadApkDialog(
            onDismiss = { viewModel.closeDownloadDialog() },
            isUzbek = isUzbek
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
    ) {
        // Top Bar & App Header with User Account Buttons & Download Icon
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "GAME TURBO",
                            color = NeonGreen,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (user.role == UserRole.ADMIN) NeonAmber.copy(alpha = 0.2f) else NeonCyan.copy(alpha = 0.2f))
                                .border(1.dp, if (user.role == UserRole.ADMIN) NeonAmber else NeonCyan, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (user.role == UserRole.ADMIN) "ADMIN" else "PRO PUBG",
                                color = if (user.role == UserRole.ADMIN) NeonAmber else NeonCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = if (isUzbek) "Ultra FPS & Ping Stabilizator" else "Ultra FPS & Ping Stabilizer",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Download APK button in top bar
                    IconButton(
                        onClick = { viewModel.openDownloadDialog() },
                        modifier = Modifier
                            .testTag("download_apk_top_button")
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(NeonGreen.copy(alpha = 0.15f))
                            .border(1.dp, NeonGreen, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download APK",
                            tint = NeonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Pricing Plan / VIP Upgrade Icon
                    IconButton(
                        onClick = { viewModel.openTariffDialog() },
                        modifier = Modifier
                            .testTag("open_tariffs_button")
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(NeonAmber.copy(alpha = 0.15f))
                            .border(1.dp, NeonAmber, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Diamond,
                            contentDescription = "Tariflar",
                            tint = NeonAmber,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Login / Account Icon
                    IconButton(
                        onClick = { viewModel.openAuthDialog() },
                        modifier = Modifier
                            .testTag("open_login_button")
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CyberSurface)
                            .border(1.dp, if (user.role == UserRole.ADMIN) NeonAmber else CyberCardBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (user.role == UserRole.ADMIN) Icons.Default.Shield else Icons.Default.AccountCircle,
                            contentDescription = "Profil",
                            tint = if (user.role == UserRole.ADMIN) NeonAmber else NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Language Switcher
                    IconButton(
                        onClick = { viewModel.toggleLanguage() },
                        modifier = Modifier
                            .testTag("toggle_language_button")
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CyberSurface)
                            .border(1.dp, CyberCardBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Tilni o'zgartirish",
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Active Account & VIP Status Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.openTariffDialog() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CyberCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (user.role == UserRole.ADMIN) NeonAmber else NeonCyan.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (user.role == UserRole.ADMIN) NeonAmber.copy(alpha = 0.2f) else NeonCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (user.role == UserRole.ADMIN) Icons.Default.Shield else Icons.Default.Star,
                                contentDescription = "VIP Status",
                                tint = if (user.role == UserRole.ADMIN) NeonAmber else NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = user.username,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isUzbek) user.role.displayNameUz else user.role.displayNameEn,
                                    color = if (user.role == UserRole.ADMIN) NeonAmber else NeonCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${user.maxFpsUnlocked} FPS Limit | ${user.pingBoosterPower}",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (user.role == UserRole.ADMIN) NeonAmber.copy(alpha = 0.2f) else NeonCyan.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (user.role == UserRole.ADMIN) "BOSHQARUVCHI" else if (isUzbek) "Tariflar" else "Plans",
                                color = if (user.role == UserRole.ADMIN) NeonAmber else NeonCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "Chiqish",
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Highlighted Download APK & Web App Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.openDownloadDialog() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F261C)),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, NeonGreen)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(NeonGreen.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Download",
                                tint = NeonGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = if (isUzbek) "DOWNLOAD / APK NI YUKLAB OLISH" else "DOWNLOAD APP / APK",
                                color = NeonGreen,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = if (isUzbek) "Android APK fayli va Sayt havolasini olish" else "Get direct APK file & web installation",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NeonGreen)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isUzbek) "YUKLASH" else "DOWNLOAD",
                            color = Color(0xFF090D16),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        // Hero Card with Cyber Aesthetic
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CyberCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberCardBorder)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.pubg_booster_hero_1786768135561),
                        contentDescription = "Game Turbo Hero",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xEE090D16),
                                        Color(0x88090D16),
                                        Color(0x33090D16)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(NeonGreen)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stats.deviceModel,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${stats.refreshRateHz} Hz Display",
                                color = NeonCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = if (isUzbek) "TARMOQ HOLATI" else "NETWORK STATUS",
                                    color = TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = stats.networkType,
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF00E676).copy(alpha = 0.2f))
                                    .border(1.dp, NeonGreen, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "TURBO ENGINE ON",
                                    color = NeonGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Hardware HUD Dials Grid
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CyberCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberCardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUzbek) "JONLI APPARAT STATISTIKASI" else "LIVE HARDWARE TELEMETRY",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(NeonGreen)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "LIVE",
                                color = NeonGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // RAM Dial
                        CyberDial(
                            value = stats.ramUsagePercent.toFloat(),
                            maxValue = 100f,
                            displayValue = "${stats.ramUsagePercent}",
                            unit = "%",
                            title = "RAM",
                            primaryColor = if (stats.ramUsagePercent > 80) NeonRed else if (stats.ramUsagePercent > 60) NeonAmber else NeonCyan
                        )

                        // Temperature Dial
                        CyberDial(
                            value = stats.batteryTempCelsius,
                            maxValue = 60f,
                            displayValue = "${stats.batteryTempCelsius.toInt()}",
                            unit = "°C",
                            title = if (isUzbek) "HARORAT" else "TEMP",
                            primaryColor = if (stats.batteryTempCelsius > 44) NeonRed else if (stats.batteryTempCelsius > 39) NeonAmber else NeonGreen
                        )

                        // Ping Dial
                        CyberDial(
                            value = stats.pingMs.toFloat(),
                            maxValue = 150f,
                            displayValue = "${stats.pingMs}",
                            unit = "ms",
                            title = "PING",
                            primaryColor = if (stats.pingMs < 45) NeonGreen else if (stats.pingMs < 90) NeonAmber else NeonRed
                        )
                    }
                }
            }
        }

        // Center Pulsing Turbo Button
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                PulseTurboButton(
                    isBoosting = isBoosting,
                    progress = boostProgress,
                    onClick = { viewModel.executeTurboBoost() }
                )
            }
        }

        // Boosting Progress Text
        item {
            AnimatedVisibility(
                visible = isBoosting,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = boostStepText,
                        color = NeonCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { boostProgress },
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = NeonGreen,
                        trackColor = CyberSurface
                    )
                }
            }
        }

        // Last Boost Record Summary Banner
        lastBoost?.let { record ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CyberSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonGreen.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(NeonGreen.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Muvaffaqiyatli",
                                    tint = NeonGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isUzbek) "Oxirgi Turbo Optimallashtirish" else "Last Turbo Boost Result",
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isUzbek)
                                        "+${record.freedRamMb} MB bo'shatildi | Ping: ${record.pingMs} ms | ${record.batteryTempCelsius.toInt()}°C"
                                    else
                                        "+${record.freedRamMb} MB freed | Ping: ${record.pingMs} ms | ${record.batteryTempCelsius.toInt()}°C",
                                    color = NeonCyan,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        // Detected Games Launcher Row
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CyberCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberCardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUzbek) "O'RNATILGAN PUBG O'YINLARI" else "DETECTED PUBG CLIENTS",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )

                        IconButton(
                            onClick = { viewModel.refreshGames() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Yangilash",
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(games) { game ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CyberSurface)
                                    .border(
                                        1.dp,
                                        if (game.isInstalled) NeonGreen.copy(alpha = 0.5f) else CyberCardBorder,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { viewModel.launchGame(game.packageName) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(if (game.isInstalled) NeonGreen.copy(alpha = 0.2f) else CyberCardBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Launch",
                                            tint = if (game.isInstalled) NeonGreen else TextMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = game.appName,
                                            color = TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (game.isInstalled)
                                                (if (isUzbek) "O'rnatilgan (Turbo tayyor)" else "Installed (Turbo Ready)")
                                            else
                                                (if (isUzbek) "Play Marketda ko'rish" else "View on Store"),
                                            color = if (game.isInstalled) NeonCyan else TextMuted,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick GFX Tool Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToGfx() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141C2E)),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NeonCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = "GFX Tool",
                                tint = NeonCyan,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = if (isUzbek) "PUBG GFX & 90/120 FPS Sozlamalari" else "PUBG GFX & 90/120 FPS Tool",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isUzbek) "Grafika, rezolyutsiya va Zero Lag rejimini sozlash" else "Configure resolution, graphics & Zero Lag",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NeonCyan)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isUzbek) "OCHISH" else "OPEN",
                            color = Color(0xFF090D16),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}
