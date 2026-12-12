use serde::{Deserialize, Serialize};
use std::fs;
use std::path::Path;

#[derive(Serialize, Deserialize, Debug, Clone)]
pub struct MojangManifest {
    pub latest: LatestVersions,
    pub versions: Vec<VersionEntry>,
}

#[derive(Serialize, Deserialize, Debug, Clone)]
pub struct LatestVersions {
    pub release: String,
    pub snapshot: String,
}

#[derive(Serialize, Deserialize, Debug, Clone)]
pub struct VersionEntry {
    pub id: String,
    #[serde(rename = "type")]
    pub version_type: String,
    pub url: String,
    pub sha1: String,
}

#[derive(Serialize, Deserialize, Debug)]
pub struct FabricLoaderVersion {
    pub loader: FabricLoaderMeta,
}

#[derive(Serialize, Deserialize, Debug)]
pub struct FabricLoaderMeta {
    pub version: String,
    pub stable: bool,
}

pub struct VersionManager {
    client: reqwest::Client,
}

impl VersionManager {
    pub fn new() -> Self {
        let client = reqwest::Client::builder()
            .user_agent("MinxLauncher-Rust/1.0 (Android)")
            .build()
            .unwrap();
        Self { client }
    }

    pub async fn fetch_all_vanilla_versions(
        &self,
        include_snapshots: bool,
    ) -> Result<Vec<VersionEntry>, String> {
        let url = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";
        let res = self
            .client
            .get(url)
            .send()
            .await
            .map_err(|e| format!("Network Error: {}", e))?
            .json::<MojangManifest>()
            .await
            .map_err(|e| format!("JSON Parse Error: {}", e))?;

        let filtered: Vec<VersionEntry> = res
            .versions
            .into_iter()
            .filter(|v| include_snapshots || v.version_type == "release")
            .collect();

        Ok(filtered)
    }

    pub async fn fetch_fabric_loaders(
        &self,
        mc_version: &str,
    ) -> Result<Vec<String>, String> {
        let url = format!(
            "https://meta.fabricmc.net/v2/versions/loader/{}",
            mc_version
        );
        let loaders = self
            .client
            .get(&url)
            .send()
            .await
            .map_err(|e| format!("Fabric Meta Error: {}", e))?
            .json::<Vec<FabricLoaderVersion>>()
            .await
            .map_err(|e| format!("Fabric JSON Error: {}", e))?;

        Ok(loaders.into_iter().map(|l| l.loader.version).collect())
    }

    pub fn prepare_instance_directory(
        &self,
        base_dir: &str,
        instance_name: &str,
    ) -> Result<String, String> {
        let instance_path = Path::new(base_dir).join("instances").join(instance_name);
        let subdirs = ["mods", "shaderpacks", "resourcepacks", "config", "saves"];

        for sub in subdirs {
            let full = instance_path.join(sub);
            fs::create_dir_all(&full)
                .map_err(|e| format!("Failed creating {}: {}", sub, e))?;
        }

        Ok(instance_path.to_string_lossy().to_string())
    }
}
