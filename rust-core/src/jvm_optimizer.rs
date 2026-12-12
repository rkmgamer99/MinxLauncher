pub struct LaunchConfig {
    pub ram_mb: u32,
    pub resolution_scale: u8,
    pub renderer: String,
    pub custom_jvm_args: String,
}

pub fn build_optimized_jvm_args(cfg: &LaunchConfig) -> Vec<String> {
    let mut args = vec![
        format!("-Xms{}M", cfg.ram_mb.min(1024)),
        format!("-Xmx{}M", cfg.ram_mb),
        // Low-RAM & SMP lag-spike prevention flags
        "-XX:+UseG1GC".to_string(),
        "-XX:+ParallelRefProcEnabled".to_string(),
        "-XX:MaxGCPauseMillis=35".to_string(),
        "-XX:+UnlockExperimentalVMOptions".to_string(),
        "-XX:+DisableExplicitGC".to_string(),
        "-XX:G1NewSizePercent=20".to_string(),
        "-XX:G1ReservePercent=15".to_string(),
        "-XX:G1HeapRegionSize=16M".to_string(),
        // PowerVR / GL4ES Glitch Prevention for Samsung Galaxy A04e
        "-Dorg.lwjgl.opengl.libname=libgl4es_114.so".to_string(),
        format!("-Dpojav.resolution.scale={}", cfg.resolution_scale as f32 / 100.0),
        "-Dfml.earlyprogresswindow=false".to_string(),
    ];

    if !cfg.custom_jvm_args.trim().is_empty() {
        for flag in cfg.custom_jvm_args.split_whitespace() {
            args.push(flag.to_string());
        }
    }

    args
}
