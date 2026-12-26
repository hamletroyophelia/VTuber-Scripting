//! Optional public image cache shared by the foreground app and the local
//! integration tool. No access token, media streams or arbitrary input URLs.
use crate::{
    model::{channel, video},
    sources::{transport::Http, Problem, Result},
};
use std::{
    collections::hash_map::DefaultHasher,
    fs,
    hash::{Hash, Hasher},
    io::Read,
    path::{Path, PathBuf},
    sync::Mutex,
    time::{Duration, SystemTime},
};
const LIMIT: u64 = 3 * 1024 * 1024;
const STORAGE: u64 = 24 * 1024 * 1024;
static SAVE: Mutex<()> = Mutex::new(());
pub fn allowed(s: &str) -> bool {
    if s.len() > 1024
        || s.contains(['?', '#', '\\', '@', '\r', '\n'])
        || s.contains("..")
        || s.to_lowercase().contains("%2e")
    {
        return false;
    }
    if let Some(id) = s
        .strip_prefix("https://i.ytimg.com/vi/")
        .and_then(|v| v.strip_suffix("/mqdefault.jpg"))
    {
        return video(id);
    }
    if let Some(id) = s
        .strip_prefix("https://holodex.net/statics/channelImg/")
        .and_then(|s| s.strip_suffix("/200.png"))
    {
        return channel(id);
    }
    s.starts_with("https://hololive.hololivepro.com/wp-content/uploads/")
        && [".png", ".jpg", ".jpeg", ".webp"]
            .iter()
            .any(|suf| s.to_lowercase().ends_with(suf))
}
fn prune(root: &Path) -> std::io::Result<()> {
    let mut list: Vec<_> = fs::read_dir(root)?
        .flatten()
        .filter_map(|f| {
            let m = f.metadata().ok()?;
            if !m.is_file() || f.path().extension()?.to_str()? != "img" {
                return None;
            }
            Some((m.modified().ok()?, f.path(), m.len()))
        })
        .collect();
    list.sort_unstable_by(|a, b| b.0.cmp(&a.0));
    let mut bytes = 0;
    for (i, (time, path, len)) in list.into_iter().enumerate() {
        bytes += len;
        if i >= 240 || bytes > STORAGE || time.elapsed().is_ok_and(|age| age.as_secs() > 14 * 86400)
        {
            fs::remove_file(path)?
        }
    }
    Ok(())
}
fn path(dir: &Path, uri: &str) -> PathBuf {
    let mut hasher = DefaultHasher::new();
    uri.hash(&mut hasher);
    dir.join(format!("{:016x}.img", hasher.finish()))
}
pub fn image_file(http: &Http, dir: &Path, uri: &str) -> Result<PathBuf> {
    if !allowed(uri) {
        return Err(Problem::Refused);
    }
    let dir = dir.join("art");
    let file = path(&dir, uri);
    let age = file
        .metadata()
        .and_then(|v| v.modified())
        .ok()
        .and_then(|t| SystemTime::now().duration_since(t).ok());
    let ttl = if uri.starts_with("https://i.ytimg.com/") {
        86400
    } else {
        7 * 86400
    };
    if age.is_some_and(|v| v.as_secs() < ttl) {
        return Ok(file);
    }
    let load = || -> Result<()> {
        let r = http
            .client
            .get(uri)
            .timeout(Duration::from_secs(9))
            .call()
            .map_err(|_| Problem::Offline)?;
        if r.status() != 200
            || !r
                .header("Content-Type")
                .is_some_and(|s| s.starts_with("image/"))
        {
            return Err(Problem::Format);
        }
        let mut bytes = Vec::new();
        r.into_reader()
            .take(LIMIT + 1)
            .read_to_end(&mut bytes)
            .map_err(|_| Problem::Offline)?;
        if bytes.len() as u64 > LIMIT {
            return Err(Problem::TooLarge);
        }
        if !(bytes.starts_with(b"\x89PNG\r\n\x1a\n")
            || bytes.starts_with(b"\xff\xd8\xff")
            || (bytes.starts_with(b"RIFF") && bytes.get(8..12) == Some(b"WEBP")))
        {
            return Err(Problem::Format);
        }
        let _lock = SAVE.lock().unwrap();
        fs::create_dir_all(&dir).map_err(|_| Problem::Storage)?;
        let tmp = file.with_extension("tmp");
        fs::write(&tmp, bytes)
            .and_then(|_| fs::rename(tmp, &file))
            .and_then(|_| prune(&dir))
            .map_err(|_| Problem::Storage)?;
        Ok(())
    };
    match load() {
        Ok(()) => Ok(file),
        Err(_) if age.is_some_and(|v| v.as_secs() < 14 * 86400) => Ok(file),
        Err(err) => Err(err),
    }
}
