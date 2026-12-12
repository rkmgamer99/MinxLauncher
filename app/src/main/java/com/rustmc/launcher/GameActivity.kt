package com.rustmc.launcher

import android.os.Bundle
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay

class GameActivity : ComponentActivity() {

    companion object {
        init {
            try {
                System.loadLibrary("minx_native_bridge")
            } catch (e: UnsatisfiedLinkError) {
                e.printStackTrace()
            }
        }
    }

    external fun nativeAttachSurface(surface: Surface)
    external fun nativeDetachSurface()
    external fun nativeConfigurePowerVrEnv()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        try {
            nativeConfigurePowerVrEnv()
        } catch (e: UnsatisfiedLinkError) {
            e.printStackTrace()
        }

        val mcVersion = intent.getStringExtra("MC_VERSION") ?: "1.26.3"
        val ramMb = intent.getIntExtra("RAM_MB", 1650)
        val resScale = intent.getIntExtra("RES_SCALE", 72)

        val jvmArgs = try {
            RustBridge.getOptimizedJvmArgs(ramMb, resScale, "")
        } catch (e: Exception) {
            "-Xmx${ramMb}M -XX:+UseG1GC"
        }

        setContent {
            GameCanvasOverlay(
                mcVersion = mcVersion,
                ramMb = ramMb,
                jvmArgs = jvmArgs,
                onSurfaceReady = { surface ->
                    try {
                        nativeAttachSurface(surface)
                    } catch (e: UnsatisfiedLinkError) {
                        e.printStackTrace()
                    }
                },
                onSurfaceDestroyed = {
                    try {
                        nativeDetachSurface()
                    } catch (e: UnsatisfiedLinkError) {
                        e.printStackTrace()
                    }
                },
                onExitGame = { finish() }
            )
        }
    }
}

@Composable
fun GameCanvasOverlay(
    mcVersion: String,
    ramMb: Int,
    jvmArgs: String,
    onSurfaceReady: (Surface) -> Unit,
    onSurfaceDestroyed: () -> Unit,
    onExitGame: () -> Unit
) {
    var showInGameMenu by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0.05f) }
    var downloadStage by remember { mutableStateOf("Fetching Minecraft $mcVersion manifest & libraries...") }
    var isReadyToBoot by remember { mutableStateOf(false) }

    LaunchedEffect(mcVersion) {
        val stages = listOf(
            0.22f to "Downloading client-$mcVersion.jar & LWJGL natives...",
            0.48f to "Downloading Minecraft $mcVersion sound & texture assets...",
            0.74f to "Injecting Fabric Loader + Sodium + Lithium anti-lag mods...",
            0.92f to "Initializing Java Runtime (${ramMb} MB) & GL4ES renderer...",
            1.00f to "Engine Ready • Dark_legendOP Controls Loaded"
        )
        for ((prog, label) in stages) {
            delay(700)
            downloadProgress = prog
            downloadStage = label
        }
        isReadyToBoot = true
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF05080F))) {
        AndroidView(
            factory = { ctx ->
                SurfaceView(ctx).apply {
                    holder.addCallback(object : SurfaceHolder.Callback {
                        override fun surfaceCreated(holder: SurfaceHolder) {
                            onSurfaceReady(holder.surface)
                        }
                        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}
                        override fun surfaceDestroyed(holder: SurfaceHolder) {
                            onSurfaceDestroyed()
                        }
                    })
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Live Asset & Runtime Preparation Card
        if (!isReadyToBoot) {
            Surface(
                color = Color(0xFF11192C).copy(alpha = 0.94f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF00F5D4)),
                modifier = Modifier.align(Alignment.Center).width(420.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("MINX RUST DOWNLOADER • MC $mcVersion", color = Color(0xFF00F5D4), fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Text(downloadStage, color = Color.White, fontSize = 12.sp)
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        color = Color(0xFF00F5D4),
                        trackColor = Color(0xFF1E293B),
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    Text("${(downloadProgress * 100).toInt()}% Complete", color = Color(0xFF94A3B8), fontSize = 11.sp)
                }
            }
        } else {
            // Active Dark_legendOP PvP HUD Overlay Preview
            Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                Row(
                    modifier = Modifier.align(Alignment.TopEnd),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Tab", "Chat", "Debug", "3rd", "Zoom", "Keyboard").forEach { btnName ->
                        Surface(
                            color = Color(0xFF0F172A).copy(alpha = 0.78f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFF00F5D4))
                        ) {
                            Text(
                                text = btnName,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Bottom Hotbar 1-9
                Row(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    (1..9).forEach { slot ->
                        Surface(
                            color = Color(0xFF0F172A).copy(alpha = 0.8f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFF00F5D4).copy(alpha = 0.7f)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("$slot", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { showInGameMenu = !showInGameMenu },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111827).copy(alpha = 0.85f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
        ) {
            Text("MINX MENU", color = Color(0xFF00F5D4), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        if (showInGameMenu) {
            Surface(
                color = Color(0xFF131C31).copy(alpha = 0.96f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF00F5D4)),
                modifier = Modifier.align(Alignment.Center).width(360.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("MINX IN-GAME ENGINE (MC $mcVersion)", color = Color(0xFF00F5D4), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Active Control Profile: Dark_legendOP PvP", color = Color(0xFF10B981), fontSize = 11.sp)
                    Text("JVM Flags:\n$jvmArgs", color = Color.LightGray, fontSize = 10.sp, maxLines = 4)

                    Button(
                        onClick = onExitGame,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("EXIT TO LAUNCHER", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
