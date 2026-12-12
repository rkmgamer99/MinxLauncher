package com.rustmc.launcher.ui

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LauncherSettingsState(
    val renderer: String = "GL4ES 1.1.4 (Best for PowerVR / A04e)",
    val resolutionScale: Float = 70f,
    val ramAllocationMb: Float = 1650f,
    val javaVersion: String = "Java 21 / 25 (MC 1.20.5 - 1.26.3+)",
    val customJvmArgs: String = "-XX:+UseG1GC -XX:MaxGCPauseMillis=35",
    val sustainedPerformance: Boolean = true,
    val ignoreNotch: Boolean = true,
    val autoInjectFpsMods: Boolean = true,
    val mouseSpeed: Float = 1.0f,
    val buttonOpacity: Float = 0.75f
)

@Composable
fun SettingsScreen(
    initialState: LauncherSettingsState = LauncherSettingsState(),
    onSaveSettings: (LauncherSettingsState) -> Unit
) {
    var state by remember { mutableStateOf(initialState) }
    var selectedCategory by remember { mutableStateOf("VIDEO") }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0F19))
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
                    text = "Pojav-Style Deep Customization",
                    color = Color(0xFF8E9BAE),
                    fontSize = 12.sp
                )
            }

            Button(
                onClick = {
                    state = state.copy(
                        renderer = "GL4ES 1.1.4 (Best for PowerVR / A04e)",
                        resolutionScale = 68f,
                        ramAllocationMb = 1600f,
                        sustainedPerformance = true,
                        autoInjectFpsMods = true,
                        customJvmArgs = "-XX:+UseG1GC -XX:MaxGCPauseMillis=30 -Dfml.earlyprogresswindow=false"
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F5D4)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("A04e SMP TURBO PRESET", color = Color(0xFF071019), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("VIDEO", "JAVA & RAM", "CONTROLS", "SMP BOOST").forEach { tab ->
                FilterChip(
                    selected = selectedCategory == tab,
                    onClick = { selectedCategory = tab },
                    label = { Text(tab, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF00F5D4),
                        selectedLabelColor = Color(0xFF071019),
                        containerColor = Color(0xFF161D2F),
                        labelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedCategory) {
                "VIDEO" -> {
                    SettingCard(title = "Graphics Renderer (Glitch-Free)") {
                        val renderers = listOf(
                            "GL4ES 1.1.4 (Best for PowerVR / A04e)",
                            "Holy GL4ES (Shaders Support)",
                            "MobileGlues (OpenGL 4.0+)",
                            "Zink Vulkan (Snapdragon Only)"
                        )
                        renderers.forEach { item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RadioButton(
                                    selected = state.renderer == item,
                                    onClick = { state = state.copy(renderer = item) },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00F5D4))
                                )
                                Text(item, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }

                    SettingCard(title = "Resolution Scale: ${state.resolutionScale.toInt()}% (Lower = Higher FPS)") {
                        Slider(
                            value = state.resolutionScale,
                            onValueChange = { state = state.copy(resolutionScale = it) },
                            valueRange = 25f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF00F5D4),
                                activeTrackColor = Color(0xFF00F5D4)
                            )
                        )
                    }

                    SettingSwitchRow(
                        title = "Sustained Performance Mode (Prevent Thermal Drops)",
                        checked = state.sustainedPerformance,
                        onCheckedChange = { state = state.copy(sustainedPerformance = it) }
                    )
                    SettingSwitchRow(
                        title = "Ignore Display Notch (Full Screen)",
                        checked = state.ignoreNotch,
                        onCheckedChange = { state = state.copy(ignoreNotch = it) }
                    )
                }

                "JAVA & RAM" -> {
                    SettingCard(title = "Memory Allocation (RAM): ${state.ramAllocationMb.toInt()} MB") {
                        Text(
                            "Recommended for 3GB / 4GB Phones: 1500 MB - 1800 MB",
                            color = Color(0xFF00F5D4),
                            fontSize = 11.sp
                        )
                        Slider(
                            value = state.ramAllocationMb,
                            onValueChange = { state = state.copy(ramAllocationMb = it) },
                            valueRange = 768f..3072f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF00F5D4),
                                activeTrackColor = Color(0xFF00F5D4)
                            )
                        )
                    }

                    SettingCard(title = "Java Runtime Environment (JRE)") {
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

                    SettingCard(title = "Custom JVM Arguments") {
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

                "CONTROLS" -> {
                    SettingCard(title = "Mouse Sensitivity: ${String.format("%.1f", state.mouseSpeed)}x") {
                        Slider(
                            value = state.mouseSpeed,
                            onValueChange = { state = state.copy(mouseSpeed = it) },
                            valueRange = 0.2f..3.0f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF00F5D4), activeTrackColor = Color(0xFF00F5D4))
                        )
                    }
                    SettingCard(title = "Default Control Opacity: ${(state.buttonOpacity * 100).toInt()}%") {
                        Slider(
                            value = state.buttonOpacity,
                            onValueChange = { state = state.copy(buttonOpacity = it) },
                            valueRange = 0.1f..1.0f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF00F5D4), activeTrackColor = Color(0xFF00F5D4))
                        )
                    }
                }

                "SMP BOOST" -> {
                    SettingSwitchRow(
                        title = "Auto-Inject Sodium + Lithium + FerriteCore + ImmediatelyFast",
                        checked = state.autoInjectFpsMods,
                        onCheckedChange = { state = state.copy(autoInjectFpsMods = it) }
                    )
                    Text(
                        text = "Automatically reduces multiplayer entity rendering, chunk updates, and chest lag on SMP servers.",
                        color = Color(0xFF8E9BAE),
                        fontSize = 12.sp
                    )
                }
            }
        }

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
        color = Color(0xFF151C2E),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(width = 1.dp, color = Color(0xFF232E47)),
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
        color = Color(0xFF151C2E),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(width = 1.dp, color = Color(0xFF232E47)),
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
