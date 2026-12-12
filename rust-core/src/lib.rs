use jni::objects::{JClass, JString};
use jni::sys::jstring;
use jni::JNIEnv;
use tokio::runtime::Runtime;

pub mod downloader;
pub mod jvm_optimizer;
pub mod modrinth;
pub mod version_manager;

use modrinth::ModrinthClient;
use version_manager::VersionManager;

#[no_mangle]
pub extern "system" fn Java_com_rustmc_launcher_RustBridge_fetchVersionsJson<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    include_snapshots: jni::sys::jboolean,
) -> jstring {
    let rt = Runtime::new().unwrap();
    let vm = VersionManager::new();
    let snapshots = include_snapshots != 0;

    let result_json = rt.block_on(async {
        match vm.fetch_all_vanilla_versions(snapshots).await {
            Ok(list) => serde_json::to_string(&list).unwrap_or_else(|_| "[]".to_string()),
            Err(_) => "[]".to_string(),
        }
    });

    env.new_string(result_json)
        .expect("Failed to create JNI string")
        .into_raw()
}

#[no_mangle]
pub extern "system" fn Java_com_rustmc_launcher_RustBridge_searchModrinthJson<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    query: JString<'local>,
    project_type: JString<'local>,
    mc_version: JString<'local>,
) -> jstring {
    let q_str: String = env.get_string(&query).map(|s| s.into()).unwrap_or_default();
    let type_str: String = env.get_string(&project_type).map(|s| s.into()).unwrap_or_default();
    let ver_str: String = env.get_string(&mc_version).map(|s| s.into()).unwrap_or_default();

    let rt = Runtime::new().unwrap();
    let client = ModrinthClient::new();

    let json_out = rt.block_on(async {
        let loader = if type_str == "mod" { Some("fabric") } else { None };
        match client.search(&q_str, &type_str, &ver_str, loader).await {
            Ok(res) => serde_json::to_string(&res.hits).unwrap_or_else(|_| "[]".to_string()),
            Err(_) => "[]".to_string(),
        }
    });

    env.new_string(json_out)
        .expect("Failed to create JNI string")
        .into_raw()
}

#[no_mangle]
pub extern "system" fn Java_com_rustmc_launcher_RustBridge_getOptimizedJvmArgs<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    ram_mb: i32,
    res_scale: i32,
    custom_args: JString<'local>,
) -> jstring {
    let custom_str: String = env.get_string(&custom_args).map(|s| s.into()).unwrap_or_default();

    let cfg = jvm_optimizer::LaunchConfig {
        ram_mb: ram_mb as u32,
        resolution_scale: res_scale as u8,
        renderer: "opengles2".to_string(),
        custom_jvm_args: custom_str,
    };

    let flags = jvm_optimizer::build_optimized_jvm_args(&cfg).join(" ");
    env.new_string(flags)
        .expect("Failed to create JNI string")
        .into_raw()
}
