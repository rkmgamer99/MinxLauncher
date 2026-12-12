package com.rustmc.launcher.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rustmc.launcher.controls.ControlManager
import kotlin.math.roundToInt

data class DraggableControlItem(
    val id: Int,
    var label: String,
    var keycode: Int,
    var offsetX: Float,
    var offsetY: Float,
    var widthDp: Float = 62f,
    var heightDp: Float = 62f,
    var opacity: Float = 0.8f
)

@Composable
fun ControlEditorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val controlManager = remember { ControlManager(context) }

    val buttons = remember {
        mutableStateListOf(
            DraggableControlItem(1, "JUMP", 32, 720f, 340f, 75f, 75f),
            DraggableControlItem(2, "SNEAK", 340, 720f, 240f, 65f, 65f),
            DraggableControlItem(3, "INV (E)", 69, 420f, 410f, 55f, 55f),
            DraggableControlItem(4, "F5", 294, 490f, 410f, 55f, 55f),
            DraggableControlItem(5, "CHAT", 84, 560f, 410f, 55f, 55f)
        )
    }

    var selectedButtonId by remember { mutableIntStateOf(1) }
    var statusMessage by remember { mutableStateOf("Drag buttons to move • Tap to customize") }

    val jsonPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val result = controlManager.importControlJson(it, "imported_custom")
            result.onSuccess { data ->
                buttons.clear()
                data.mControlDataList.forEachIndexed { index, btn ->
                    buttons.add(
                        DraggableControlItem(
                            id = index + 1,
                            label = btn.name,
                            keycode = btn.keycodes.firstOrNull() ?: 0,
                            offsetX = 120f + (index * 45f),
                            offsetY = 180f,
                            widthDp = btn.width.coerceIn(40f, 120f),
                            heightDp = btn.height.coerceIn(40f, 120f),
                            opacity = btn.opacity
                        )
                    )
                }
                statusMessage = "Imported ${data.mControlDataList.size} custom buttons!"
            }.onFailure { err ->
                statusMessage = "Import Error: ${err.message}"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
    ) {
        buttons.forEach { btn ->
            val isSelected = btn.id == selectedButtonId
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset { IntOffset(btn.offsetX.roundToInt(), btn.offsetY.roundToInt()) }
                    .size(btn.widthDp.dp, btn.heightDp.dp)
                    .background(
                        color = Color(0xFF1E293B).copy(alpha = btn.opacity),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) Color(0xFF00F5D4) else Color.White.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .pointerInput(btn.id) {
                        detectDragGestures(
                            onDragStart = { selectedButtonId = btn.id },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                btn.offsetX += dragAmount.x
                                btn.offsetY += dragAmount.y
                            }
                        )
                    }
            ) {
                Text(
                    text = btn.label,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF111827).copy(alpha = 0.9f))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(statusMessage, color = Color(0xFF00F5D4), fontSize = 12.sp, fontWeight = FontWeight.Bold)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { jsonPickerLauncher.launch("application/json") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("IMPORT .JSON", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        val nextId = (buttons.maxOfOrNull { it.id } ?: 0) + 1
                        buttons.add(
                            DraggableControlItem(nextId, "CUSTOM", 82, 300f, 200f)
                        )
                        selectedButtonId = nextId
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("+ ADD BTN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F5D4)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("SAVE & EXIT", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        val activeBtn = buttons.find { it.id == selectedButtonId }
        if (activeBtn != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xFF111827).copy(alpha = 0.92f))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Editing: ${activeBtn.label}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text("Size", color = Color.Gray, fontSize = 11.sp)
                    Slider(
                        value = activeBtn.widthDp,
                        onValueChange = {
                            activeBtn.widthDp = it
                            activeBtn.heightDp = it
                        },
                        valueRange = 40f..110f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFF00F5D4), activeTrackColor = Color(0xFF00F5D4))
                    )
                }

                TextButton(onClick = { buttons.remove(activeBtn) }) {
                    Text("DELETE", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}
