package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.PubgConfigPreset
import com.example.ui.MainViewModel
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
fun GfxToolScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val presets by viewModel.presetsList.collectAsState()
    val isUzbek by viewModel.isUzbekLanguage.collectAsState()

    var selectedGameVersion by remember { mutableStateOf("Global") }
    var selectedResolution by remember { mutableStateOf("720p (HD)") }
    var selectedGraphics by remember { mutableStateOf("Smooth") }
    var selectedFps by remember { mutableStateOf("90 FPS") }
    var selectedStyle by remember { mutableStateOf("Colorful") }
    var selectedAntiAliasing by remember { mutableStateOf("Close") }
    var selectedSound by remember { mutableStateOf("Ultra") }
    var shadowsEnabled by remember { mutableStateOf(false) }
    var vulkanGpuEnabled by remember { mutableStateOf(true) }
    var zeroLagModeEnabled by remember { mutableStateOf(true) }
    var potatoGraphicsEnabled by remember { mutableStateOf(false) }

    fun loadPreset(preset: PubgConfigPreset) {
        selectedGameVersion = preset.gameVersion
        selectedResolution = preset.resolution
        selectedGraphics = preset.graphics
        selectedFps = preset.fpsTarget
        selectedStyle = preset.style
        selectedAntiAliasing = preset.antiAliasing
        selectedSound = preset.soundQuality
        shadowsEnabled = preset.shadows
        vulkanGpuEnabled = preset.vulkanGpu
        zeroLagModeEnabled = preset.zeroLagMode
        potatoGraphicsEnabled = preset.potatoGraphics
    }

    val currentWorkingPreset = PubgConfigPreset(
        presetName = "$selectedFps $selectedGraphics Custom",
        gameVersion = selectedGameVersion,
        resolution = selectedResolution,
        graphics = selectedGraphics,
        fpsTarget = selectedFps,
        antiAliasing = selectedAntiAliasing,
        style = selectedStyle,
        shadows = shadowsEnabled,
        vulkanGpu = vulkanGpuEnabled,
        zeroLagMode = zeroLagModeEnabled,
        potatoGraphics = potatoGraphicsEnabled,
        soundQuality = selectedSound
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 95.dp)
    ) {
        // Title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "GFX Tool",
                            tint = NeonCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PUBG GFX OPTIMIZER",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = if (isUzbek) "90/120 FPS ochish va grafikani eng yuqori darajada tezlashtirish" else "Unlock 90/120 FPS & customize graphics",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Fast Preset Selector Chips
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CyberCardBg),
                border = BorderStroke(1.dp, CyberCardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isUzbek) "TAYYOR PRO PRESETLAR" else "PRO GAME PRESETS",
                        color = NeonGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(presets) { preset ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selectedFps == preset.fpsTarget && selectedGraphics == preset.graphics) NeonGreen.copy(alpha = 0.2f) else CyberSurface)
                                    .border(
                                        1.dp,
                                        if (selectedFps == preset.fpsTarget && selectedGraphics == preset.graphics) NeonGreen else CyberCardBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { loadPreset(preset) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Column {
                                    Text(
                                        text = preset.presetName,
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${preset.fpsTarget} • ${preset.resolution}",
                                        color = NeonCyan,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 1: Game Version & Frame Rate (FPS)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CyberCardBg),
                border = BorderStroke(1.dp, CyberCardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isUzbek) "O'YIN VERSIYASI VA FPS DARAJASI" else "GAME VERSION & FRAME RATE",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isUzbek) "Versiya:" else "Version:",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val versions = listOf("Global", "KR", "BGMI", "VN", "TW", "Lite")
                        items(versions) { ver ->
                            FilterChip(
                                selected = selectedGameVersion == ver,
                                onClick = { selectedGameVersion = ver },
                                label = { Text(ver, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = NeonCyan
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isUzbek) "Kadrlar tezligi (FPS Unlock):" else "Frame Rate (FPS Target):",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val fpsList = listOf("60 FPS", "90 FPS", "120 FPS Extreme")
                        items(fpsList) { fps ->
                            FilterChip(
                                selected = selectedFps == fps,
                                onClick = { selectedFps = fps },
                                label = { Text(fps, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonGreen.copy(alpha = 0.2f),
                                    selectedLabelColor = NeonGreen
                                )
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Resolution & Graphics Quality
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CyberCardBg),
                border = BorderStroke(1.dp, CyberCardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isUzbek) "REZOLYUTSIYA VA GRAFIKA" else "RESOLUTION & GRAPHICS",
                        color = NeonGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isUzbek) "Ekran rezolyutsiyasi:" else "Display Resolution:",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val resList = listOf("540p (qHD)", "720p (HD)", "1080p (FHD)", "1440p (2K iPad View)")
                        items(resList) { res ->
                            FilterChip(
                                selected = selectedResolution == res,
                                onClick = { selectedResolution = res },
                                label = { Text(res, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonGreen.copy(alpha = 0.2f),
                                    selectedLabelColor = NeonGreen
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isUzbek) "Grafika sifati:" else "Graphics Quality:",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val gfxList = listOf("Smooth", "Balanced", "HD", "HDR", "Ultra HD")
                        items(gfxList) { gfx ->
                            FilterChip(
                                selected = selectedGraphics == gfx,
                                onClick = { selectedGraphics = gfx },
                                label = { Text(gfx, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = NeonCyan
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isUzbek) "Rang uslubi (Style):" else "Color Style:",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val styles = listOf("Classic", "Colorful", "Realistic", "Soft", "Movie")
                        items(styles) { style ->
                            FilterChip(
                                selected = selectedStyle == style,
                                onClick = { selectedStyle = style },
                                label = { Text(style, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonAmber.copy(alpha = 0.2f),
                                    selectedLabelColor = NeonAmber
                                )
                            )
                        }
                    }
                }
            }
        }

        // Section 3: Advanced Hardware Optimizers (Vulkan, Zero Lag, Potato, Shadows)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CyberCardBg),
                border = BorderStroke(1.dp, CyberCardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isUzbek) "ILG'OR OPTIMIZATSIYA DARAJASI" else "ADVANCED HARDWARE BOOSTERS",
                        color = NeonAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Zero Lag Mode Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Zero Lag Engine (Qotishni yo'qotish)",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isUzbek) "Kesh to'lib qolishini oldini oladi va barqaror FPS beradi" else "Prevents cache thrashing & maintains solid framerate",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = zeroLagModeEnabled,
                            onCheckedChange = { zeroLagModeEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonGreen,
                                checkedTrackColor = NeonGreen.copy(alpha = 0.4f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Vulkan GPU Acceleration
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Vulkan GPU Acceleration",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isUzbek) "GPU render qilish yukini kamaytiradi" else "Reduces CPU driver overhead via Vulkan API",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = vulkanGpuEnabled,
                            onCheckedChange = { vulkanGpuEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonCyan,
                                checkedTrackColor = NeonCyan.copy(alpha = 0.4f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Potato Graphics for Low End
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Potato Graphics (Kuchsiz telefonlar uchun)",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isUzbek) "Teksturalarni siqib, FPSni maksimal darajaga ko'taradi" else "Compresses textures for max FPS on budget devices",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = potatoGraphicsEnabled,
                            onCheckedChange = { potatoGraphicsEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonAmber,
                                checkedTrackColor = NeonAmber.copy(alpha = 0.4f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Shadows
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isUzbek) "Soyalar (Shadows)" else "Shadows",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isUzbek) "O'chirilganda +15-20 FPS ko'proq beradi" else "Disabling yields +15-20 FPS gain",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = shadowsEnabled,
                            onCheckedChange = { shadowsEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonGreen,
                                checkedTrackColor = NeonGreen.copy(alpha = 0.4f)
                            )
                        )
                    }
                }
            }
        }

        // Action Buttons: Apply & Launch PUBG
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.applyAndCopyConfig(currentWorkingPreset)
                        val targetPackage = when (selectedGameVersion) {
                            "KR" -> "com.pubg.krmobile"
                            "BGMI" -> "com.pubg.imobile"
                            "VN" -> "com.vng.pubgmobile"
                            "TW" -> "com.rekoo.pubgm"
                            else -> "com.tencent.ig"
                        }
                        viewModel.launchGame(targetPackage)
                    },
                    modifier = Modifier
                        .testTag("apply_and_launch_button")
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Apply & Launch",
                        tint = Color(0xFF090D16)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isUzbek) "SOZLAMANI QO'LLASH VA PUBG NI OCHISH" else "APPLY CONFIG & LAUNCH PUBG",
                        color = Color(0xFF090D16),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.applyAndCopyConfig(currentWorkingPreset) },
                        modifier = Modifier
                            .testTag("copy_config_button")
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonCyan)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUzbek) "Nusxalash" else "Copy INI",
                            color = NeonCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.saveCustomPreset(currentWorkingPreset) },
                        modifier = Modifier
                            .testTag("save_preset_button")
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonAmber)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Save",
                            tint = NeonAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUzbek) "Preset Saqlash" else "Save Preset",
                            color = NeonAmber,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
