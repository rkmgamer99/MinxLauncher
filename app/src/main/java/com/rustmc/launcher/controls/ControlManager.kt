package com.rustmc.launcher.controls

import android.content.Context
import android.net.Uri
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class PojavControlData(
    val version: Int = 6,
    val mControlDataList: List<ControlButton> = emptyList(),
    val scaledAt: Float = 100f
)

@Serializable
data class ControlButton(
    val name: String,
    val keycodes: List<Int>,
    val dynamicX: String = "0",
    val dynamicY: String = "0",
    val width: Float = 60f,
    val height: Float = 60f,
    val opacity: Float = 0.8f,
    val passThruEnabled: Boolean = false,
    val isToggle: Boolean = false
)

class ControlManager(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val controlsDir = File(context.filesDir, "controlmap").apply { mkdirs() }

    fun importControlJson(uri: Uri, profileName: String): Result<PojavControlData> {
        return try {
            val rawJson = context.contentResolver.openInputStream(uri)
                ?.bufferedReader()?.use { it.readText() }
                ?: return Result.failure(Exception("File read nahi ho payi"))

            val parsed = json.decodeFromString<PojavControlData>(rawJson)
            val savedFile = File(controlsDir, "$profileName.json")
            savedFile.writeText(json.encodeToString(PojavControlData.serializer(), parsed))
            Result.success(parsed)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getSavedProfiles(): List<String> {
        return controlsDir.listFiles()?.map { it.nameWithoutExtension } ?: emptyList()
    }
}
