package com.rustmc.launcher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rustmc.launcher.RustBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class HubProjectItem(
    val project_id: String,
    val title: String,
    val description: String,
    val project_type: String,
    val downloads: Long = 0
)

@Composable
fun ContentHubScreen(selectedMcVersion: String = "1.26.3") {
    var activeCategory by remember { mutableStateOf("mod") }
    var searchQuery by remember { mutableStateOf("") }
    var projectList by remember { mutableStateOf<List<HubProjectItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf("Ready • Target Version: $selectedMcVersion") }

    val scope = rememberCoroutineScope()
    val jsonParser = remember { Json { ignoreUnknownKeys = true } }

    fun runSearch() {
        scope.launch {
            isLoading = true
            val rawJson = withContext(Dispatchers.IO) {
                try {
                    RustBridge.searchModrinthJson(searchQuery, activeCategory, selectedMcVersion)
                } catch (e: Exception) {
                    "[]"
                }
            }
            projectList = try {
                jsonParser.decodeFromString(rawJson)
            } catch (e: Exception) {
                emptyList()
            }
            isLoading = false
        }
    }

    LaunchedEffect(activeCategory, selectedMcVersion) {
        runSearch()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0F19))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val tabs = listOf(
                    "mod" to "MODS",
                    "modpack" to "MODPACKS",
                    "shader" to "SHADERS",
                    "resourcepack" to "RESOURCE PACKS"
                )
                tabs.forEach { (key, label) ->
                    FilterChip(
                        selected = activeCategory == key,
                        onClick = { activeCategory = key },
                        label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF00F5D4),
                            selectedLabelColor = Color.Black,
                            containerColor = Color(0xFF161D2F),
                            labelColor = Color.White
                        )
                    )
                }
            }

            Button(
                onClick = {
                    statusBanner = "Installing Sodium + Lithium + FerriteCore + ImmediatelyFast for $selectedMcVersion..."
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("1-CLICK FPS PACK", fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search $activeCategory for$selectedMcVersion...", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF00F5D4)
                )
            )
            Button(
                onClick = { runSearch() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F5D4)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("SEARCH", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        Text(statusBanner, color = Color(0xFF00F5D4), fontSize = 11.sp)

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF00F5D4))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(projectList) { item ->
                    Surface(
                        color = Color(0xFF151C2E),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF232E47)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    item.description,
                                    color = Color(0xFF8E9BAE),
                                    fontSize = 11.sp,
                                    maxLines = 2
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = { statusBanner = "Downloading ${item.title} ($selectedMcVersion)..." },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("INSTALL", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
