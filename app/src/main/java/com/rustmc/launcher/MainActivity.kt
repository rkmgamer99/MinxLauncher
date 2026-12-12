package com.rustmc.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rustmc.launcher.ui.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class McVersionInfo(
    val id: String,
    val type: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MinxLauncherApp()
        }
    }
}

@Composable
fun MinxLauncherApp() {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf("PLAY") }
    var selectedVersion by remember { mutableStateOf("1.26.3") }
    var selectedLoader by remember { mutableStateOf("Fabric (Ultra FPS)") }
    var settingsState by remember { mutableStateOf(LauncherSettingsState()) }
    var showVersionModal by remember { mutableStateOf(false) }

    var allVersions by remember {
        mutableStateOf(
            listOf(
                McVersionInfo("1.26.3", "release"),
                McVersionInfo("1.26.2", "release"),
                McVersionInfo("1.26.1", "release"),
                McVersionInfo("1.26", "release"),
                McVersionInfo("1.25.1", "release"),
                McVersionInfo("1.24.4", "release"),
                McVersionInfo("1.21.4", "release"),
                McVersionInfo("1.20.4", "release"),
                McVersionInfo("1.20.1", "release"),
                McVersionInfo("1.19.4", "release"),
                McVersionInfo("1.18.2", "release"),
                McVersionInfo("1.16.5", "release"),
                McVersionInfo("1.12.2", "release"),
                McVersionInfo("1.8.9", "release")
            )
        )
    }

    val scope = rememberCoroutineScope()
    val json = remember { Json { ignoreUnknownKeys = true } }

    LaunchedEffect(Unit) {
        scope.launch {
            val raw = withContext(Dispatchers.IO) {
                try {
                    RustBridge.fetchVersionsJson(false)
                } catch (e: Exception) {
                    "[]"
                }
            }
            val parsed = try {
                json.decodeFromString<List<McVersionInfo>>(raw)
            } catch (e: Exception) {
                emptyList()
            }
            if (parsed.isNotEmpty()) {
                allVersions = parsed
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF080B12), Color(0xFF111827), Color(0xFF070A10))
                )
            )
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .width(92.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF0F1626))
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("MINX\nRUST", color = Color(0xFF00F5D4), fontWeight = FontWeight.Black, fontSize = 14.sp)

                Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    SidebarNavButton("PLAY", currentScreen == "PLAY") { currentScreen = "PLAY" }
                    SidebarNavButton("HUB", currentScreen == "HUB") { currentScreen = "HUB" }
                    SidebarNavButton("SKINS", currentScreen == "SKINS") { currentScreen = "SKINS" }
                    SidebarNavButton("CONTROLS", currentScreen == "CONTROLS") { currentScreen = "CONTROLS" }
                    SidebarNavButton("SETTINGS", currentScreen == "SETTINGS") { currentScreen = "SETTINGS" }
                }

                Text("A04e\nTURBO", color = Color(0xFF10B981), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                when (currentScreen) {
                    "PLAY" -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("MINX LAUNCHER • RUST EDITION", color = Color(0xFF00F5D4), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("SMP High-FPS & Glitch-Free Engine", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                }

                                Surface(
                                    color = Color(0xFF161F33),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFF00F5D4)),
                                    modifier = Modifier.clickable { showVersionModal = true }
                                ) {
                                    Text(
                                        text = "MC $selectedVersion • $selectedLoader ▼",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Surface(
                                    color = Color(0xFF151C2E),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Color(0xFF232E47)),
                                    modifier = Modifier.weight(1f).height(150.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                        Text("ACTIVE PERFORMANCE ENGINE", color = Color(0xFF00F5D4), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text("Renderer: ${settingsState.renderer}", color = Color.White, fontSize = 13.sp)
                                        Text("RAM: ${settingsState.ramAllocationMb.toInt()} MB | Scale: ${settingsState.resolutionScale.toInt()}%", color = Color(0xFF8E9BAE), fontSize = 12.sp)
                                    }
                                }

                                Surface(
                                    color = Color(0xFF151C2E),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Color(0xFF232E47)),
                                    modifier = Modifier.weight(1f).height(150.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                        Text("MODS & CONTROLS", color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text("SMP Anti-Lag Stack: ${if (settingsState.autoInjectFpsMods) "ENABLED" else "OFF"}", color = Color.White, fontSize = 13.sp)
                                        Text("Custom Pojav Controls: Ready", color = Color(0xFF8E9BAE), fontSize = 12.sp)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("PowerVR Glitch-Free Guard Active", color = Color(0xFF8E9BAE), fontSize = 12.sp)

                                Button(
                                    onClick = {
                                        val intent = Intent(context, GameActivity::class.java).apply {
                                            putExtra("MC_VERSION", selectedVersion)
                                            putExtra("RAM_MB", settingsState.ramAllocationMb.toInt())
                                            putExtra("RES_SCALE", settingsState.resolutionScale.toInt())
                                        }
                                        context.startActivity(intent)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F5D4)),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.height(52.dp).width(210.dp)
                                ) {
                                    Text("LAUNCH MINECRAFT", color = Color(0xFF071019), fontWeight = FontWeight.Black, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                    "HUB" -> ContentHubScreen(selectedMcVersion = selectedVersion)
                    "SKINS" -> SkinStudioScreen { _, _ -> }
                    "CONTROLS" -> ControlEditorScreen(onBack = { currentScreen = "PLAY" })
                    "SETTINGS" -> SettingsScreen(initialState = settingsState) { updated ->
                        settingsState = updated
                        currentScreen = "PLAY"
                    }
                }
            }
        }

        if (showVersionModal) {
            AlertDialog(
                onDismissRequest = { showVersionModal = false },
                containerColor = Color(0xFF151C2E),
                title = { Text("Select Version & Mod Loader", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.height(270.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Vanilla", "Fabric (Ultra FPS)", "Forge", "Quilt").forEach { ldr ->
                                FilterChip(
                                    selected = selectedLoader == ldr,
                                    onClick = { selectedLoader = ldr },
                                    label = { Text(ldr, fontSize = 10.sp) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyColumn {
                            items(allVersions) { ver ->
                                TextButton(
                                    onClick = {
                                        selectedVersion = ver.id
                                        showVersionModal = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Minecraft ${ver.id} (${ver.type})",
                                        color = if (ver.id == selectedVersion) Color(0xFF00F5D4) else Color.White
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showVersionModal = false }) {
                        Text("CLOSE", color = Color(0xFF00F5D4))
                    }
                }
            )
        }
    }
}

@Composable
fun SidebarNavButton(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (isSelected) Color(0xFF00F5D4) else Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.width(76.dp).clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
            Text(
                text = label,
                color = if (isSelected) Color.Black else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
    }
}
