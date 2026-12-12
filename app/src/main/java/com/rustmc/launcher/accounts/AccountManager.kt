package com.rustmc.launcher.accounts

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

@Serializable
data class MinxAccount(
    val id: String = UUID.randomUUID().toString(),
    val username: String,
    val accountType: String = "OFFLINE",
    val skinUrl: String = "",
    val isSlimModel: Boolean = false,
    val accessToken: String = "0"
)

class AccountManager(context: Context) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val accountsFile = File(context.filesDir, "minx_accounts.json")

    fun loadAccounts(): MutableList<MinxAccount> {
        if (!accountsFile.exists()) {
            val defaultAccount = MinxAccount(
                username = "minx_gamer",
                accountType = "ELYBY"
            )
            saveAccounts(listOf(defaultAccount))
            return mutableListOf(defaultAccount)
        }
        return try {
            json.decodeFromString<List<MinxAccount>>(accountsFile.readText()).toMutableList()
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun saveAccounts(list: List<MinxAccount>) {
        accountsFile.writeText(json.encodeToString(list))
    }

    fun addAccount(username: String, type: String = "OFFLINE"): MinxAccount {
        val list = loadAccounts()
        val offlineUuid = UUID.nameUUIDFromBytes("OfflinePlayer:$username".toByteArray()).toString()
        val newAcc = MinxAccount(
            id = offlineUuid,
            username = username,
            accountType = type
        )
        list.removeAll { it.username.equals(username, ignoreCase = true) }
        list.add(0, newAcc)
        saveAccounts(list)
        return newAcc
    }
}
