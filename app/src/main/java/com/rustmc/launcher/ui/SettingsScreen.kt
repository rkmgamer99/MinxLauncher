package com.rustmc.launcher.ui

import android.app.ActivityManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LauncherSettingsState(
    val renderer: String = "GL4ES 1.1.4 (Best for PowerVR / A04e)",
    val resolutionScale: Float = 72f,
    val ramAllocationMb: Float = 1650f,
    val javaVersion: String = "Java 21 / 25 (MC 1.20.5 - 1.26.3+)",
    val customJvmArgs: String = "-XX:+UseG1GC -XX:MaxGCPauseMillis=35 -Dfml.earlyprogresswindow=false",
    val sustainedPerformance: Boolean = true,
    val ignoreNotch: Boolean = true,
    val autoInjectFpsMods: Boolean = true,
    val enableGyroscope: Boolean = false,
    val mouseSpeed: Float = 1.0f,
    val buttonOpacity: Float = 0.85f,
    val controlScale: Float = 100f
)

fun getDeviceTotalRamMb(context: Context): Int {
    return try {
        val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actManager.getMemoryInfo(memInfo)
        (memInfo.totalMem / (1024L * 1024L)).toInt()
    } catch (e: Exception) {
        4096
    }
}

@Composable
fun SettingsScreen(
    initialState: LauncherSettingsState = LauncherSettingsState(),
    onSaveSettings: (LauncherSettingsState) -> Unit
) {
    val context = LocalContext.current
    val totalDeviceRamMb = remember { getDeviceTotalRamMb(context) }
    val maxSafeRamMb = remember { (totalDeviceRamMb * 0.75f).coerceIn(1536f, 6144f) }

    var state by remember { mutableStateOf(initialState) }
    var selectedCategory by remember { mutableStateOf("JAVA & RAM") }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "MINX ENGINE SETTINGS",
                    color = Color(0xFF00F5D4),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Detected Phone RAM: ${totalDeviceRamMb} MB (~${(totalDeviceRamMb / 1024.0).let { String.format("%.1f", it) }} GB)",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        state = state.copy(
                            renderer = "GL4ES 1.1.4 (Best for PowerVR / A04e)",
                            resolutionScale = 68f,
                            ramAllocationMb = 1600f,
                            sustainedPerformance = true,
                            autoInjectFpsMods = true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("3GB/4GB A04e PRESET", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }

                Button(
                    onClick = {
                        state = state.copy(
                            renderer = "Holy GL4ES (Shaders & High FPS)",
                            resolutionScale = 85f,
                            ramAllocationMb = 3072f.coerceAtMost(maxSafeRamMb),
                            sustainedPerformance = true,
                            autoInjectFpsMods = true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F5D4)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("6GB+ PRO PRESET", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("JAVA & RAM", "VIDEO & RENDERER", "CONTROLS & MOUSE", "SMP & TWEAKS").forEach { tab ->
                FilterChip(
                    selected = selectedCategory == tab,
                    onClick = { selectedCategory = tab },
                    label = { Text(tab, fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF00F5D4),
                        selectedLabelColor = Color(0xFF071019),
                        containerColor = Color(0xFF151E32),
                        labelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedCategory) {
                "JAVA & RAM" -> {
                    SettingCard(title = "Memory Allocation (Pojav-Style RAM Slider): ${state.ramAllocationMb.toInt()} MB") {
                        Text(
                            text = "Safe Limit for Your Device: 768 MB to ${maxSafeRamMb.toInt()} MB (3GB/4GB Phone: ~1600 MB • 6GB Phone: ~3072 MB)",
                            color = Color(0xFF00F5D4),
                            fontSize = 11.sp
                        )
                        Slider(
                            value = state.ramAllocationMb.coerceIn(768f, maxSafeRamMb),
                            onValueChange = { state = state.copy(ramAllocationMb = (it / 64f).toInt() * 64f) },
                            valueRange = 768f..maxSafeRamMb,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF00F5D4),
                                activeTrackColor = Color(0xFF00F5D4)
                            )
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1024, 1536, 2048, 3072, 4096).filter { it <= maxSafeRamMb }.forEach { presetMb ->
                                OutlinedButton(
                                    onClick = { state = state.copy(ramAllocationMb = presetMb.toFloat()) },
                                    border = BorderStroke(1.dp, Color(0xFF00F5D4)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text("${presetMb} MB", color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    SettingCard(title = "Java Runtime Environment (JRE Selector)") {
                        listOf(
                            "Java 8 (MC 1.8.9 - 1.16.5)",
                            "Java 17 (MC 1.17 - 1.20.4)",
                            "Java 21 / 25 (MC 1.20.5 - 1.26.3+)"
                        ).forEach { jre ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = state.javaVersion == jre,
                                    onClick = { state = state.copy(javaVersion = jre) },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00F5D4))
                                )
                                Text(jre, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }

                    SettingCard(title = "Custom JVM Launch Arguments") {
                        OutlinedTextField(
                            value = state.customJvmArgs,
                            onValueChange = { state = state.copy(customJvmArgs = it) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF00F5D4)
                            )
                        )
                    }
                }

                "VIDEO & RENDERER" -> {
                    SettingCard(title = "Graphics Renderer (Glitch-Free Engine)") {
                        val renderers = listOf(
                            "GL4ES 1.1.4 (Best for PowerVR / A04e)",
                            "Holy GL4ES (Shaders & High FPS)",
                            "MobileGlues (OpenGL 4.0+)",
                            "Zink Vulkan (Snapdragon / Adreno)"
                        )
                        renderers.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = state.renderer == item,
                                    onClick = { state = state.copy(renderer = item) },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00F5D4))
                                )
                                Text(item, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }

                    SettingCard(title = "3D Resolution Scaler: ${state.resolutionScale.toInt()}%") {
                        Slider(
                            value = state.resolutionScale,
                            onValueChange = { state = state.copy(resolutionScale = it) },
                            valueRange = 25f..100f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF00F5D4), activeTrackColor = Color(0xFF00F5D4))
                        )
                    }

                    SettingSwitchRow(
                        title = "Sustained Performance Mode (Prevent Frame Drops)",
                        checked = state.sustainedPerformance,
                        onCheckedChange = { state = state.copy(sustainedPerformance = it) }
                    )
                    SettingSwitchRow(
                        title = "Ignore Display Notch (Full Edge-to-Edge Screen)",
                        checked = state.ignoreNotch,
                        onCheckedChange = { state = state.copy(ignoreNotch = it) }
                    )
                }

                "CONTROLS & MOUSE" -> {
                    SettingCard(title = "Active Control Profile: Dark_legendOP PvP Layout") {
                        Text(
                            "25 Custom Buttons Pre-Loaded (Hotbar 1-9, Shield, Zoom, F5, Sprint, Drop, Mod Menu)",
                            color = Color(0xFF10B981),
                            fontSize = 12.sp
                        )
                    }
                    SettingCard(title = "Mouse Sensitivity: ${String.format("%.1f", state.mouseSpeed)}x") {
                        Slider(
                            value = state.mouseSpeed,
                            onValueChange = { state = state.copy(mouseSpeed = it) },
                            valueRange = 0.2f..3.0f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF00F5D4), activeTrackColor = Color(0xFF00F5D4))
                        )
                    }
                    SettingCard(title = "Button Scale: ${state.controlScale.toInt()}%") {
                        Slider(
                            value = state.controlScale,
                            onValueChange = { state = state.copy(controlScale = it) },
                            valueRange = 50f..150f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF00F5D4), activeTrackColor = Color(0xFF00F5D4))
                        )
                    }
                    SettingSwitchRow(
                        title = "Enable Gyroscope Camera Aim",
                        checked = state.enableGyroscope,
                        onCheckedChange = { state = state.copy(enableGyroscope = it) }
                    )
                }

                "SMP & TWEAKS" -> {
                    SettingSwitchRow(
                        title = "Auto-Inject Sodium + Lithium + FerriteCore + ImmediatelyFast",
                        checked = state.autoInjectFpsMods,
                        onCheckedChange = { state = state.copy(autoInjectFpsMods = it) }
                    )
                    Text(
                        text = "Boosts FPS on crowded SMP servers and removes chest/entity rendering lag.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onSaveSettings(state) },
            modifier = Modifier.fillMaxWidth().height(46.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F5D4)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SAVE & APPLY SETTINGS", color = Color(0xFF071019), fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun SettingCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = Color(0xFF131B2E),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(width = 1.dp, color = Color(0xFF23304D)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            content()
        }
    }
}

@Composable
fun SettingSwitchRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(
        color = Color(0xFF131B2E),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(width = 1.dp, color = Color(0xFF23304D)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF071019), checkedTrackColor = Color(0xFF00F5D4))
            )
        }
    }
}
