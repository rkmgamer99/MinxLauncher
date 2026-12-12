package com.rustmc.launcher

import android.os.Bundle
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
        val ramMb = intent.getIntExtra("RAM_MB", 1600)
        val resScale = intent.getIntExtra("RES_SCALE", 70)

        val jvmArgs = try {
            RustBridge.getOptimizedJvmArgs(ramMb, resScale, "")
        } catch (e: Exception) {
            "-Xmx${ramMb}M -XX:+UseG1GC"
        }

        setContent {
            GameCanvasOverlay(
                mcVersion = mcVersion,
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
    jvmArgs: String,
    onSurfaceReady: (Surface) -> Unit,
    onSurfaceDestroyed: () -> Unit,
    onExitGame: () -> Unit
) {
    var showInGameMenu by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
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

        Button(
            onClick = { showInGameMenu = !showInGameMenu },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111827).copy(alpha = 0.7f)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
        ) {
            Text("MINX MENU", color = Color(0xFF00F5D4), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        if (showInGameMenu) {
            Surface(
                color = Color(0xFF151C2E).copy(alpha = 0.95f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.align(Alignment.Center).width(340.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("MINX IN-GAME ENGINE (MC $mcVersion)", color = Color(0xFF00F5D4), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Active JVM Flags:\n$jvmArgs", color = Color.LightGray, fontSize = 10.sp, maxLines = 4)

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
