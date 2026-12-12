use futures_util::stream::{self, StreamExt};
use sha1::{Digest, Sha1};
use std::fs::{self, File};
use std::io::{Read, Write};
use std::path::Path;
use std::sync::Arc;
use tokio::sync::Mutex;

#[derive(Clone, Debug)]
pub struct DownloadTask {
    pub url: String,
    pub destination_path: String,
    pub expected_sha1: Option<String>,
}

pub struct FastParallelDownloader {
    client: reqwest::Client,
    max_concurrent: usize,
}

impl FastParallelDownloader {
    pub fn new(max_concurrent: usize) -> Self {
        let client = reqwest::Client::builder()
            .user_agent("MinxLauncher-Rust/1.0")
            .pool_max_idle_per_host(max_concurrent)
            .build()
            .unwrap();

        Self {
            client,
            max_concurrent,
        }
    }

    pub fn verify_sha1(path: &Path, expected: &str) -> bool {
        if !path.exists() {
            return false;
        }
        let mut file = match File::open(path) {
            Ok(f) => f,
            Err(_) => return false,
        };
        let mut hasher = Sha1::new();
        let mut buffer = [0u8; 8192];
        loop {
            match file.read(&mut buffer) {
                Ok(0) => break,
                Ok(n) => hasher.update(&buffer[..n]),
                Err(_) => return false,
            }
        }
        let result = format!("{:x}", hasher.finalize());
        result.eq_ignore_ascii_case(expected)
    }

    pub async fn download_batch<F>(
        &self,
        tasks: Vec<DownloadTask>,
        on_progress: F,
    ) -> Result<(), String>
    where
        F: Fn(usize, usize) + Send + Sync + 'static,
    {
        let total = tasks.len();
        let completed = Arc::new(Mutex::new(0usize));
        let callback = Arc::new(on_progress);
        let client = self.client.clone();

        let results = stream::iter(tasks)
            .map(|task| {
                let client = client.clone();
                let completed = Arc::clone(&completed);
                let callback = Arc::clone(&callback);

                async move {
                    let dest = Path::new(&task.destination_path);

                    if let Some(ref sha) = task.expected_sha1 {
                        if Self::verify_sha1(dest, sha) {
                            let mut count = completed.lock().await;
                            *count += 1;
                            callback(*count, total);
                            return Ok::<(), String>(());
                        }
                    }

                    if let Some(parent) = dest.parent() {
                        fs::create_dir_all(parent).map_err(|e| e.to_string())?;
                    }

                    let bytes = client
                        .get(&task.url)
                        .send()
                        .await
                        .map_err(|e| format!("Download failed {}: {}", task.url, e))?
                        .bytes()
                        .await
                        .map_err(|e| e.to_string())?;

                    let mut out_file = File::create(dest).map_err(|e| e.to_string())?;
                    out_file.write_all(&bytes).map_err(|e| e.to_string())?;

                    let mut count = completed.lock().await;
                    *count += 1;
                    callback(*count, total);
                    Ok(())
                }
            })
            .buffer_unordered(self.max_concurrent)
            .collect::<Vec<_>>()
            .await;

        for res in results {
            res?;
        }
        Ok(())
    }
}
