use serde::{Deserialize, Serialize};

#[derive(Serialize, Deserialize, Debug)]
pub struct ModrinthSearchResult {
    pub hits: Vec<ModrinthProject>,
    pub total_hits: u32,
}

#[derive(Serialize, Deserialize, Debug, Clone)]
pub struct ModrinthProject {
    pub project_id: String,
    pub slug: String,
    pub title: String,
    pub description: String,
    pub project_type: String,
    pub downloads: u64,
    pub icon_url: Option<String>,
}

pub struct ModrinthClient {
    client: reqwest::Client,
}

impl ModrinthClient {
    pub fn new() -> Self {
        let client = reqwest::Client::builder()
            .user_agent("MinxLauncher-Rust/1.0")
            .build()
            .unwrap();
        Self { client }
    }

    pub async fn search(
        &self,
        query: &str,
        project_type: &str,
        mc_version: &str,
        loader: Option<&str>,
    ) -> Result<ModrinthSearchResult, String> {
        let mut facet_parts = vec![
            format!("[\"project_type:{}\"]", project_type),
            format!("[\"versions:{}\"]", mc_version),
        ];
        if let Some(ldr) = loader {
            facet_parts.push(format!("[\"categories:{}\"]", ldr));
        }

        let facets = format!("[{}]", facet_parts.join(","));
        let url = format!(
            "https://api.modrinth.com/v2/search?query={}&facets={}&limit=25",
            urlencoding::encode(query),
            urlencoding::encode(&facets)
        );

        self.client
            .get(&url)
            .send()
            .await
            .map_err(|e| e.to_string())?
            .json::<ModrinthSearchResult>()
            .await
            .map_err(|e| e.to_string())
    }
}
