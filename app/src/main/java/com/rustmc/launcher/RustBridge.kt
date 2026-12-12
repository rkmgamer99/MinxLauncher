package com.rustmc.launcher

object RustBridge {
    init {
        System.loadLibrary("rust_launcher_core")
    }

    // Mojang se 1.26.3 se lekar 1.0 tak saare versions JSON mein laana
    external fun fetchVersionsJson(includeSnapshots: Boolean): String

    // Modrinth se Mods, Shaders, Modpacks, Resource Packs search karna
    external fun searchModrinthJson(
        query: String,
        projectType: String,
        mcVersion: String
    ): String

    // Galaxy A04e (PowerVR) ke liye optimized JVM flags banana
    external fun getOptimizedJvmArgs(
        ramMb: Int,
        resScale: Int,
        customArgs: String
    ): String
}
