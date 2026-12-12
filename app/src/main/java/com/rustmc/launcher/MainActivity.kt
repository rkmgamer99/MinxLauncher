package com.rustmc.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rustmc.launcher.ui.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.sin

@Serializable
data class McVersionInfo(
    val id: String,
    val type: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MinxLauncherRoot()
        }
    }
}

@Composable
fun MinxLogoBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val hexPath = Path().apply {
            moveTo(w * 0.5f, h * 0.05f)
            lineTo(w * 0.92f, h * 0.28f)
            lineTo(w * 0.92f, h * 0.72f)
            lineTo(w * 0.5f, h * 0.95f)
            lineTo(w * 0.08f, h * 0.72f)
            lineTo(w * 0.08f, h * 0.28f)
            close()
        }
        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(listOf(Color(0xFF00F5D4), Color(0xFF2563EB)))
        )
        drawPath(
            path = hexPath,
            color = Color.White.copy(alpha = 0.6f),
            style = Stroke(width = 3f)
        )
        // Inner Minecraft Cube Emblem
        drawRect(
            color = Color(0xFF071019),
            topLeft = Offset(w * 0.30f, h * 0.30f),
            size = Size(w * 0.40f, h * 0.40f)
        )
        drawRect(
            color = Color(0xFF00F5D4),
            topLeft = Offset(w * 0.37f, h * 0.37f),
            size = Size(w * 0.26f, h * 0.26f)
        )
    }
}

@Composable
fun MinecraftAnimatedCharacter(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "charIdle")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    Column(
        modifier = modifier.offset(y = floatOffset.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Head (Diamond Armor Helmet)
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Color(0xFF1E293B), RoundedCornerShape(6.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .background(Color(0xFF00F5D4))
            )
            // Eyes
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.size(8.dp, 6.dp).background(Color(0xFF00F5D4)))
                Box(modifier = Modifier.size(8.dp, 6.dp).background(Color(0xFF00F5D4)))
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        // Torso + Arms + Enchanted Sword
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(64.dp)
                    .background(Color(0xFF334155), RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(2.dp))
            Box(
                modifier = Modifier
                    .width(46.dp)
                    .height(66.dp)
                    .background(Color(0xFF0F172A), RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(Color(0xFF00F5D4).copy(alpha = 0.85f), RoundedCornerShape(3.dp))
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(64.dp)
                    .background(Color(0xFF334155), RoundedCornerShape(4.dp))
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        // Legs
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .width(21.dp)
                    .height(62.dp)
                    .background(Color(0xFF1E293B), RoundedCornerShape(4.dp))
            )
            Box(
                modifier = Modifier
                    .width(21.dp)
                    .height(62.dp)
                    .background(Color(0xFF1E293B), RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
fun MinxLauncherRoot() {
    var showSplash by remember { mutableStateOf(true) }
    val logoScale = remember { Animatable(0.4f) }

    LaunchedEffect(Unit) {
        logoScale.animateTo(
            targetValue = 1.0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
        delay(1400)
        showSplash = false
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF060911))) {
        MinxLauncherApp()

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(500))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF11223A), Color(0xFF060911))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.scale(logoScale.value)
                ) {
                    MinxLogoBadge(modifier = Modifier.size(92.dp))
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "MINX LAUNCHER",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "RUST ENGINE • NEXT-GEN MINECRAFT CLIENT",
                        color = Color(0xFF00F5D4),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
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
    var activeUsername by remember { mutableStateOf("minx_gamer") }

    val infiniteTransition = rememberInfiniteTransition(label = "bgAnim")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(animation = tween(7000, easing = LinearEasing)),
        label = "wave"
    )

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
                    colors = listOf(Color(0xFF070B14), Color(0xFF101B33), Color(0xFF091220))
                )
            )
    ) {
        // Animated Minecraft Panorama Sky & Floating Blocks Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Horizon Glow
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0xFF00F5D4).copy(alpha = 0.08f), Color(0xFF10B981).copy(alpha = 0.14f)),
                    startY = h * 0.45f,
                    endY = h
                )
            )
            // Floating Pixel Particles
            for (i in 1..14) {
                val px = ((i * 79) % w.toInt()).toFloat()
                val py = ((i * 53) % h.toInt()).toFloat() + (sin(wavePhase + i) * 14f)
                drawRect(
                    color = Color(0xFF00F5D4).copy(alpha = 0.16f),
                    topLeft = Offset(px, py),
                    size = Size(8f, 8f)
                )
            }
        }

        Row(modifier = Modifier.fillMaxSize()) {
            // Left Glass Navigation Sidebar
            Surface(
                color = Color(0xFF0D1424).copy(alpha = 0.92f),
                border = BorderStroke(1.dp, Color(0xFF1E2B47)),
                modifier = Modifier.width(104.dp).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MinxLogoBadge(modifier = Modifier.size(38.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("MINX", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
                        Text("RUST V2", color = Color(0xFF00F5D4), fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        SidebarNavButton("PLAY", currentScreen == "PLAY") { currentScreen = "PLAY" }
                        SidebarNavButton("HUB & MODS", currentScreen == "HUB") { currentScreen = "HUB" }
                        SidebarNavButton("SKINS", currentScreen == "SKINS") { currentScreen = "SKINS" }
                        SidebarNavButton("CONTROLS", currentScreen == "CONTROLS") { currentScreen = "CONTROLS" }
                        SidebarNavButton("SETTINGS", currentScreen == "SETTINGS") { currentScreen = "SETTINGS" }
                    }

                    Surface(
                        color = Color(0xFF132A2E),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFF10B981))
                    ) {
                        Text(
                            text = "FPS GUARD",
                            color = Color(0xFF10B981),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                when (currentScreen) {
                    "PLAY" -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Top Status & Version Selector Bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color(0xFF111A2E).copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, Color(0xFF00F5D4).copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.size(8.dp).background(Color(0xFF10B981), CircleShape))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "ENGINE ONLINE • PLAYER: $activeUsername",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Surface(
                                    color = Color(0xFF142038),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFF00F5D4)),
                                    modifier = Modifier.clickable { showVersionModal = true }
                                ) {
                                    Text(
                                        text = "MC $selectedVersion • $selectedLoader ▼",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                    )
                                }
                            }

                            // Center Hero Area: Left Info Cards + Right Full Animated Character
                            Row(
                                modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "MINX LAUNCHER • NEXT-GEN CLIENT",
                                        color = Color(0xFF00F5D4),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Smooth SMP & High-FPS Java Engine",
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Surface(
                                            color = Color(0xFF11192C).copy(alpha = 0.88f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color(0xFF233252)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text("PERFORMANCE MATRIX", color = Color(0xFF00F5D4), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("RAM: ${settingsState.ramAllocationMb.toInt()} MB", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("Scale: ${settingsState.resolutionScale.toInt()}% • GL4ES", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                            }
                                        }

                                        Surface(
                                            color = Color(0xFF11192C).copy(alpha = 0.88f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color(0xFF233252)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text("ACTIVE ADDONS", color = Color(0xFF10B981), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("Sodium + Lithium FPS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("Dark_legendOP Controls", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                // Right Side Full Animated Minecraft Character Card
                                Surface(
                                    color = Color(0xFF0F172A).copy(alpha = 0.78f),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, Color(0xFF00F5D4).copy(alpha = 0.45f)),
                                    modifier = Modifier.width(175.dp).fillMaxHeight()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(activeUsername, color = Color(0xFF00F5D4), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        MinecraftAnimatedCharacter()
                                        Text("Click Skins to Change", color = Color(0xFF94A3B8), fontSize = 9.sp)
                                    }
                                }
                            }

                            // Bottom Launch Bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "JRE: ${settingsState.javaVersion.substringBefore("(").trim()}",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 12.sp
                                )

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
                                    modifier = Modifier.height(50.dp).width(220.dp)
                                ) {
                                    Text("LAUNCH MINECRAFT", color = Color(0xFF061019), fontWeight = FontWeight.Black, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                    "HUB" -> ContentHubScreen(selectedMcVersion = selectedVersion)
                    "SKINS" -> SkinStudioScreen(currentUsername = activeUsername) { newSkin, _ ->
                        if (newSkin.startsWith("elyby:")) {
                            activeUsername = newSkin.removePrefix("elyby:")
                        }
                    }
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
                containerColor = Color(0xFF131C31),
                title = { Text("Select Minecraft Version & Loader", color = Color.White, fontWeight = FontWeight.Bold) },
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
        modifier = Modifier.width(88.dp).clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 9.dp)) {
            Text(
                text = label,
                color = if (isSelected) Color.Black else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
    }
}
