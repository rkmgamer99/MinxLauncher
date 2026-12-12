package com.rustmc.launcher.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class SkinPreset(
    val name: String,
    val styleTag: String,
    val accentHex: Long
)

@Composable
fun SkinStudioScreen(
    currentUsername: String = "minx_gamer",
    onApplySkin: (skinSource: String, isSlimAlexModel: Boolean) -> Unit
) {
    var elyUsername by remember { mutableStateOf(currentUsername) }
    var isSlimModel by remember { mutableStateOf(false) }
    var activeSkinLabel by remember { mutableStateOf("Ely.by: $currentUsername") }

    val coolSkins = remember {
        listOf(
            SkinPreset("Cyber Neon Assassin", "PvP / Bedwars", 0xFF00F5D4),
            SkinPreset("Shadow Ninja X", "Stealth SMP", 0xFF8B5CF6),
            SkinPreset("Inferno Dragon Knight", "Fantasy RPG", 0xFFEF4444),
            SkinPreset("FrostByte Hacker", "Tech Hoodie", 0xFF3B82F6),
            SkinPreset("Golden Samurai", "Anime Action", 0xFFF59E0B),
            SkinPreset("Void Walker", "End Dimension", 0xFFEC4899)
        )
    }

    val pngPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            activeSkinLabel = "Custom Gallery Skin (${it.lastPathSegment})"
            onApplySkin(it.toString(), isSlimModel)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0F19))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            color = Color(0xFF151C2E),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF00F5D4).copy(alpha = 0.4f)),
            modifier = Modifier
                .width(230.dp)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("ACTIVE SKIN", color = Color(0xFF00F5D4), fontWeight = FontWeight.Black, fontSize = 13.sp)

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(130.dp)
                        .background(Color(0xFF0E1320), RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = "3D SKIN\nPREVIEW",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Text(activeSkinLabel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Slim Arms (Alex)", color = Color(0xFF8E9BAE), fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = isSlimModel,
                        onCheckedChange = { isSlimModel = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF00F5D4))
                    )
                }

                Button(
                    onClick = { pngPicker.launch("image/png") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F5D4)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("UPLOAD .PNG SKIN", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 11.sp)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = Color(0xFF151C2E),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF232E47))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = elyUsername,
                        onValueChange = { elyUsername = it },
                        label = { Text("Ely.by Username", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF00F5D4)
                        )
                    )
                    Button(
                        onClick = {
                            activeSkinLabel = "Ely.by: $elyUsername"
                            onApplySkin("elyby:$elyUsername", isSlimModel)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("SYNC ELY.BY", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Text("COOL PRO SKINS COLLECTION", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(coolSkins) { skin ->
                    Surface(
                        color = Color(0xFF151C2E),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(skin.accentHex).copy(alpha = 0.5f)),
                        modifier = Modifier.clickable {
                            activeSkinLabel = skin.name
                            onApplySkin("preset:${skin.name}", isSlimModel)
                        }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(skin.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(skin.styleTag, color = Color(skin.accentHex), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
