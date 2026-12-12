package com.rustmc.launcher

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import androidx.compose.ui.draw.rotate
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
import kotlin.math.cos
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
fun rememberDeviceTiltParallax(): Pair<Float, Float> {
    val context = LocalContext.current
    var targetX by remember { mutableFloatStateOf(0f) }
    var targetY by remember { mutableFloatStateOf(0f) }

    val smoothX by animateFloatAsState(
        targetValue = targetX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "tiltX"
    )
    val smoothY by animateFloatAsState(
        targetValue = targetY,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "tiltY"
    )

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event != null) {
                    // Map device tilt/shake smoothly into screen pixel offsets
                    val rawX = (event.values[1] * 14f).coerceIn(-90f, 90f)
                    val rawY = ((event.values[0] - 5f) * 12f).coerceIn(-75f, 75f)
                    targetX = rawX
                    targetY = rawY
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (accelerometer != null) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    return Pair(smoothX, smoothY)
}

@Composable
fun MinxLogoBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Outer Hexagon Shield
        val hexPath = Path().apply {
            moveTo(w * 0.5f, h * 0.04f)
            lineTo(w * 0.93f, h * 0.27f)
            lineTo(w * 0.93f, h * 0.73f)
            lineTo(w * 0.5f, h * 0.96f)
            lineTo(w * 0.07f, h * 0.73f)
            lineTo(w * 0.07f, h * 0.27f)
            close()
        }
        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(listOf(Color(0xFF00F5D4), Color(0xFF2563EB)))
        )
        drawPath(
            path = hexPath,
            color = Color.White.copy(alpha = 0.7f),
            style = Stroke(width = 3f)
        )

        // Inner Dark Shield
        val innerHex = Path().apply {
            moveTo(w * 0.5f, h * 0.12f)
            lineTo(w * 0.86f, h * 0.31f)
            lineTo(w * 0.86f, h * 0.69f)
            lineTo(w * 0.5f, h * 0.88f)
            lineTo(w * 0.14f, h * 0.69f)
            lineTo(w * 0.14f, h * 0.31f)
            close()
        }
        drawPath(path = innerHex, color = Color(0xFF070E1C))

        // Isometric 3D Minecraft Cube
        val topFace = Path().apply {
            moveTo(w * 0.5f, h * 0.23f)
            lineTo(w * 0.74f, h * 0.36f)
            lineTo(w * 0.5f, h * 0.49f)
            lineTo(w * 0.26f, h * 0.36f)
            close()
        }
        drawPath(path = topFace, color = Color(0xFF00F5D4))

        val leftFace = Path().apply {
            moveTo(w * 0.26f, h * 0.39f)
            lineTo(w * 0.48f, h * 0.51f)
            lineTo(w * 0.48f, h * 0.76f)
            lineTo(w * 0.26f, h * 0.64f)
            close()
        }
        drawPath(path = leftFace, color = Color(0xFF0284C7))

        val rightFace = Path().apply {
            moveTo(w * 0.74f, h * 0.39f)
            lineTo(w * 0.52f, h * 0.51f)
            lineTo(w * 0.52f, h * 0.76f)
            lineTo(w * 0.74f, h * 0.64f)
            close()
        }
        drawPath(path = rightFace, color = Color(0xFF10B981))
    }
}

@Composable
fun MinecraftAnimatedCharacter(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "charIdle")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    val swordSwing by infiniteTransition.animateFloat(
        initialValue = -18f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sword"
    )

    Box(modifier = modifier.offset(y = floatOffset.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Helmet Head
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(Color(0xFF1E293B), RoundedCornerShape(6.dp))
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(15.dp).background(Color(0xFF00F5D4)))
                Row(
                    modifier = Modifier.align(Alignment.Center).padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(modifier = Modifier.size(9.dp, 6.dp).background(Color(0xFF00F5D4)))
                    Box(modifier = Modifier.size(9.dp, 6.dp).background(Color(0xFF00F5D4)))
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            // Torso + Arms + Enchanted Diamond Blade
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(66.dp)
                        .background(Color(0xFF334155), RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.width(2.dp))
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(68.dp)
                        .background(Color(0xFF0F172A), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(Color(0xFF00F5D4).copy(alpha = 0.9f), RoundedCornerShape(3.dp))
                    )
                }
                Spacer(modifier = Modifier.width(2.dp))
                Box(contentAlignment = Alignment.BottomCenter) {
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(66.dp)
                            .background(Color(0xFF334155), RoundedCornerShape(4.dp))
                    )
                    // Glowing Enchanted Diamond Sword
                    Box(
                        modifier = Modifier
                            .offset(x = 18.dp, y = (-12).dp)
                            .rotate(swordSwing)
                            .width(10.dp)
                            .height(64.dp)
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF00F5D4), Color(0xFF38BDF8), Color(0xFF92400E))),
                                RoundedCornerShape(3.dp)
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            // Legs
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(modifier = Modifier.width(22.dp).height(64.dp).background(Color(0xFF1E293B), RoundedCornerShape(4.dp)))
                Box(modifier = Modifier.width(22.dp).height(64.dp).background(Color(0xFF1E293B), RoundedCornerShape(4.dp)))
            }
        }
    }
}

@Composable
fun MinxLauncherRoot() {
    var showSplash by remember { mutableStateOf(true) }
    val logoScale = remember { Animatable(0.2f) }
    val logoRotation = remember { Animatable(-25f) }
    val ringScale = remember { Animatable(0.5f) }

    LaunchedEffect(Unit) {
        launch {
            logoScale.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            logoRotation.animateTo(
                targetValue = 0f,
                animationSpec = tween(900, easing = FastOutSlowInEasing)
            )
        }
        launch {
            ringScale.animateTo(
                targetValue = 1.6f,
                animationSpec = tween(1400, easing = LinearOutSlowInEasing)
            )
        }
        delay(1750)
        showSplash = false
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF050811))) {
        MinxLauncherApp()

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(550))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF132A4A), Color(0xFF070C18), Color(0xFF04060C))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Expanding Neon Shockwave Ring
                Canvas(modifier = Modifier.size(220.dp).scale(ringScale.value)) {
                    drawCircle(
                        color = Color(0xFF00F5D4).copy(alpha = (1.65f - ringScale.value).coerceIn(0f, 0.5f)),
                        style = Stroke(width = 4f)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .scale(logoScale.value)
                        .rotate(logoRotation.value)
                ) {
                    MinxLogoBadge(modifier = Modifier.size(104.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "MINX LAUNCHER",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 3.sp
                    )
                    Text(
                        text = "ULTRA-FPS RUST CLIENT • MC 1.26.3 READY",
                        color = Color(0xFF00F5D4),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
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

    // Live Phone Shake/Tilt Parallax Offsets
    val (tiltX, tiltY) = rememberDeviceTiltParallax()

    val infiniteTransition = rememberInfiniteTransition(label = "bgAnim")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(animation = tween(8000, easing = LinearEasing)),
        label = "wave"
    )
    val cloudDrift by infiniteTransition.animateFloat(
        initialValue = -120f,
        targetValue = 120f,
        animationSpec = infiniteRepeatable(animation = tween(12000, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "clouds"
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
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF060B19), Color(0xFF0F2142), Color(0xFF0A1626))
                )
            )
    ) {
        // Multi-Layer 3D Gyro/Shake-Reactive Animated Minecraft World Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Layer 1: Aurora Sky Glow (Moves slowly with phone tilt)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF00F5D4).copy(alpha = 0.22f), Color.Transparent)
                ),
                radius = w * 0.45f,
                center = Offset(w * 0.65f + (tiltX * 0.5f), h * 0.25f + (tiltY * 0.5f))
            )

            // Layer 2: Drifting Minecraft Blocky Clouds
            for (c in 0..4) {
                val cx = ((c * 240f) + cloudDrift + (tiltX * 0.8f)) % (w + 180f) - 60f
                val cy = h * (0.12f + (c % 3) * 0.08f) + (tiltY * 0.6f)
                drawRect(
                    color = Color.White.copy(alpha = 0.08f),
                    topLeft = Offset(cx, cy),
                    size = Size(130f, 26f)
                )
            }

            // Layer 3: Distant Voxel Mountains (Medium Parallax)
            val mountainPath = Path().apply {
                moveTo(-120f, h)
                lineTo(-120f, h * 0.68f + (tiltY * 1.1f))
                lineTo(w * 0.22f + (tiltX * 1.2f), h * 0.48f + (tiltY * 1.1f))
                lineTo(w * 0.48f + (tiltX * 1.2f), h * 0.64f + (tiltY * 1.1f))
                lineTo(w * 0.78f + (tiltX * 1.2f), h * 0.44f + (tiltY * 1.1f))
                lineTo(w + 120f, h * 0.62f + (tiltY * 1.1f))
                lineTo(w + 120f, h)
                close()
            }
            drawPath(
                path = mountainPath,
                brush = Brush.verticalGradient(listOf(Color(0xFF16325C), Color(0xFF091324)))
            )

            // Layer 4: Floating Sky Island (Strong Parallax when phone moves!)
            val islandX = w * 0.56f + (tiltX * 1.9f)
            val islandY = h * 0.34f + (tiltY * 1.9f) + (sin(wavePhase) * 10f)
            // Grass Top
            drawRect(
                color = Color(0xFF10B981).copy(alpha = 0.65f),
                topLeft = Offset(islandX, islandY),
                size = Size(110f, 16f)
            )
            // Dirt Base
            drawRect(
                color = Color(0xFF78350F).copy(alpha = 0.7f),
                topLeft = Offset(islandX + 12f, islandY + 16f),
                size = Size(86f, 26f)
            )

            // Layer 5: Foreground Neon Emerald & Cyan Particles
            for (i in 1..18) {
                val px = ((i * 89) % w.toInt()).toFloat() + (tiltX * 2.3f)
                val py = ((i * 47) % h.toInt()).toFloat() + (sin(wavePhase + i) * 16f) + (tiltY * 2.3f)
                drawRect(
                    color = if (i % 2 == 0) Color(0xFF00F5D4).copy(alpha = 0.24f) else Color(0xFF10B981).copy(alpha = 0.24f),
                    topLeft = Offset(px, py),
                    size = Size(9f, 9f)
                )
            }
        }

        Row(modifier = Modifier.fillMaxSize()) {
            // Left Glass Navigation Sidebar
            Surface(
                color = Color(0xFF0C1424).copy(alpha = 0.90f),
                border = BorderStroke(1.dp, Color(0xFF1E2E4D)),
                modifier = Modifier.width(106.dp).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MinxLogoBadge(modifier = Modifier.size(42.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("MINX", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        Text("RUST V2.5", color = Color(0xFF00F5D4), fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        SidebarNavButton("PLAY", currentScreen == "PLAY") { currentScreen = "PLAY" }
                        SidebarNavButton("HUB & MODS", currentScreen == "HUB") { currentScreen = "HUB" }
                        SidebarNavButton("SKINS", currentScreen == "SKINS") { currentScreen = "SKINS" }
                        SidebarNavButton("CONTROLS", currentScreen == "CONTROLS") { currentScreen = "CONTROLS" }
                        SidebarNavButton("SETTINGS", currentScreen == "SETTINGS") { currentScreen = "SETTINGS" }
                    }

                    Surface(
                        color = Color(0xFF122C30),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFF10B981))
                    ) {
                        Text(
                            text = "3D MOTION",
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color(0xFF101A2E).copy(alpha = 0.85f),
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
                                            text = "ONLINE • $activeUsername",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Surface(
                                    color = Color(0xFF14213B),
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
                                        text = "Tilt Phone for 3D World Parallax",
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Surface(
                                            color = Color(0xFF10192D).copy(alpha = 0.86f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color(0xFF233457)),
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
                                            color = Color(0xFF10192D).copy(alpha = 0.86f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color(0xFF233457)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text("PVP & FPS ADDONS", color = Color(0xFF10B981), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("Sodium + Lithium Stack", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("Dark_legendOP Controls", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                // Right Side Full Animated Character Card
                                Surface(
                                    color = Color(0xFF0E172B).copy(alpha = 0.78f),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, Color(0xFF00F5D4).copy(alpha = 0.5f)),
                                    modifier = Modifier.width(185.dp).fillMaxHeight()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(activeUsername, color = Color(0xFF00F5D4), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        MinecraftAnimatedCharacter()
                                        Text("Tap Skins to Customize", color = Color(0xFF94A3B8), fontSize = 9.sp)
                                    }
                                }
                            }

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
        modifier = Modifier.width(90.dp).clickable { onClick() }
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
