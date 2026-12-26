use super::*;
use crate::model::*;
use std::{
    collections::HashMap,
    io::Read,
    sync::Mutex,
    time::{Duration, UNIX_EPOCH},
};
use url::Url;

pub const DEX: &str = "https://holodex.net/api/v2/";
pub const AUDIENCE: &str = "https://holo-spotify-stats.jirikunes.eu/stats.json";
pub const SCHEDULE: &str = "https://schedule.hololive.tv/";
pub const CHART: &str = "https://vtuber.lunaety.com/v/";
pub const HOLO: &str = "https://hololive.hololivepro.com/en/talents/";
pub const CHANNEL_ROOT: &str = "https://digitalcreators.jp/channel/";
pub const DAILY: &str = "https://digitalcreators.jp/channel/ja/";
const MAX_BYTES: u64 = 12 * 1024 * 1024;
pub fn retry_seconds(raw: Option<&str>, now: i64) -> i64 {
    let raw = raw.unwrap_or_default().trim();
    if let Ok(n) = raw.parse::<i64>() {
        if n > 0 {
            return n;
        }
    }
    httpdate::parse_http_date(raw)
        .ok()
        .and_then(|d| d.duration_since(UNIX_EPOCH).ok())
        .map(|d| (d.as_secs() as i64).saturating_sub(now))
        .filter(|n| *n > 0)
        .unwrap_or(60)
}
pub fn permitted(uri: &str, with_key: bool) -> bool {
    if uri.contains(['\\', '\r', '\n', '#', '@'])
        || uri.contains("..")
        || uri.contains("%2e")
        || uri.contains("%2E")
    {
        return false;
    }
    let Ok(url) = Url::parse(uri) else {
        return false;
    };
    if url.scheme() != "https"
        || url.port().is_some()
        || !url.username().is_empty()
        || url.password().is_some()
    {
        return false;
    }
    if with_key {
        return uri.starts_with(DEX)
            && matches!(
                url.path(),
                "/api/v2/channels"
                    | "/api/v2/live"
                    | "/api/v2/videos"
                    | "/api/v2/songs/latest"
                    | "/api/v2/musicdex/elasticsearch/search"
            );
    }
    let canonical = uri
        .strip_prefix(CHANNEL_ROOT)
        .and_then(|s| s.strip_suffix('/'))
        .is_some_and(channel);
    canonical
        || uri == AUDIENCE
        || uri == SCHEDULE
        || [DAILY, HOLO, CHART]
            .iter()
            .any(|base| uri.starts_with(base))
}
pub fn valid_key(v: &str) -> bool {
    (1..=512).contains(&v.len()) && v.bytes().all(|b| b.is_ascii_graphic())
}

pub trait Transport: Send + Sync {
    fn request(&self, url: &str, key: Option<&str>, body: Option<&str>) -> Result<String>;
    fn get(&self, url: &str) -> Result<String> {
        self.request(url, None, None)
    }
}
pub struct Http {
    pub(crate) client: ureq::Agent,
    retry: Mutex<HashMap<String, i64>>,
}
impl Default for Http {
    fn default() -> Self {
        let b = ureq::AgentBuilder::new()
            .user_agent(
                "VTuber-Android/0.1 (+https://github.com/hamletroyophelia/VTuber-Now-Music)",
            )
            .redirects(0)
            .timeout_connect(Duration::from_secs(6))
            .timeout(Duration::from_secs(14))
            .timeout_read(Duration::from_secs(10))
            .max_idle_connections_per_host(2);
        #[cfg(not(target_os = "android"))]
        let b = b.try_proxy_from_env(true);
        Self {
            client: b.build(),
            retry: Mutex::new(HashMap::new()),
        }
    }
}
impl Transport for Http {
    fn request(&self, uri: &str, key: Option<&str>, body: Option<&str>) -> Result<String> {
        if !permitted(uri, key.is_some()) || (body.is_some() && key.is_none()) {
            return Err(Problem::Refused);
        }
        let host = Url::parse(uri)
            .ok()
            .and_then(|url| url.host_str().map(str::to_owned))
            .ok_or(Problem::Refused)?;
        let now = chrono::Utc::now().timestamp();
        if let Some(&until) = self.retry.lock().unwrap().get(&host) {
            if until > now {
                return Err(Problem::Limited(until - now));
            }
        }
        let mut req = self
            .client
            .request(if body.is_some() { "POST" } else { "GET" }, uri);
        if let Some(key) = key {
            if !valid_key(key) {
                return Err(Problem::NoKey);
            }
            req = req.set("X-APIKEY", key).set("Accept", "application/json")
        }
        let response = if let Some(data) = body {
            let ty = if uri.ends_with("/search") {
                "application/x-ndjson"
            } else {
                "application/json"
            };
            req.set("Content-Type", ty).send_string(data)
        } else {
            req.call()
        };
        let response = match response {
            Ok(r) if r.status() == 200 => r,
            Ok(r)
                if key.is_none()
                    && matches!(r.status(), 301 | 302 | 307 | 308)
                    && uri.starts_with(DAILY) =>
            {
                let id = uri[DAILY.len()..]
                    .strip_suffix('/')
                    .filter(|v| channel(v))
                    .ok_or(Problem::Refused)?;
                let path = format!("/channel/{id}/");
                let canonical = format!("{CHANNEL_ROOT}{id}/");
                match r.header("Location") {
                    Some(loc) if loc == path || loc == canonical => return self.get(&canonical),
                    _ => return Err(Problem::Refused),
                }
            }
            Ok(r) => return Err(Problem::Http(r.status())),
            Err(ureq::Error::Status(401 | 403, _)) => return Err(Problem::Refused),
            Err(ureq::Error::Status(429, r)) => {
                let now = chrono::Utc::now().timestamp();
                let delay = retry_seconds(r.header("Retry-After"), now);
                self.retry
                    .lock()
                    .unwrap()
                    .insert(host, now.saturating_add(delay));
                return Err(Problem::Limited(delay));
            }
            Err(ureq::Error::Status(status, _)) => return Err(Problem::Http(status)),
            Err(_) => return Err(Problem::Offline),
        };
        let ct = response.header("Content-Type").unwrap_or_default();
        if ct.starts_with("audio/") || ct.starts_with("video/") {
            return Err(Problem::Format);
        }
        let mut bytes = Vec::new();
        response
            .into_reader()
            .take(MAX_BYTES + 1)
            .read_to_end(&mut bytes)
            .map_err(|_| Problem::Offline)?;
        if bytes.len() as u64 > MAX_BYTES {
            return Err(Problem::TooLarge);
        }
        String::from_utf8(bytes).map_err(|_| Problem::Format)
    }
}

pub fn read_songs(
    client: &dyn Transport,
    artist: &Artist,
    end: Day,
    active: &dyn Fn() -> bool,
) -> Result<chart::Catalogue> {
    if !slug(&artist.chart) {
        return Err(Problem::Format);
    }
    let base = format!("{CHART}{}/", artist.chart);
    let info = chart::profile(&client.get(&base)?, artist, end)?;
    let mut tracks = info.tracks;
    if info.more {
        let mut seen = std::collections::HashSet::new();
        for num in 1..=10 {
            if !active() {
                return Err(Problem::Partial);
            }
            let path = if num == 1 {
                "songs/".to_owned()
            } else {
                format!("songs/{num}/")
            };
            let page = chart::song_page(&client.get(&format!("{base}{path}"))?, artist, num, end)?;
            let before = seen.len();
            seen.extend(page.tracks.iter().map(|t| t.video.clone()));
            if seen.len() == before {
                return Err(Problem::Partial);
            }
            tracks.extend(page.tracks);
            if !page.more {
                break;
            }
            if num == 10 {
                return Err(Problem::Partial);
            }
        }
    }
    chart::finish(tracks)
}
