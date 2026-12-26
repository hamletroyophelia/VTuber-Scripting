//! Holodex API v2 (including Musicdex).
//! Public license, access limits, attribution and disclaimer of warranties:
//! https://docs.holodex.net/#section/LICENSE . The service and its data are
//! provided as-is. This independent client is not endorsed by Holodex.
use super::*;
use crate::model::*;
use chrono::DateTime;
use regex::Regex;
use serde::{Deserialize, Serialize};
use std::{
    collections::{BTreeMap, HashSet},
    sync::LazyLock,
};

fn field<'a>(item: &'a Value, key: &str) -> &'a str {
    item[key].as_str().unwrap_or_default().trim()
}
static COVER: LazyLock<Regex> = LazyLock::new(|| {
    Regex::new(r"(?i)(?-u:\b)cover(?:ed)?(?-u:\b)|歌ってみた|翻唱|カバー").unwrap()
});
static ALIAS: LazyLock<Regex> = LazyLock::new(|| {
    Regex::new(r"(?i)\s+(?:Channel(?-u:\b)|Ch(?-u:\b)\.?)\s*|\s+/\s+|【").unwrap()
});
static COLLAB: LazyLock<Regex> =
    LazyLock::new(|| Regex::new(r"(?i)[、,&＆×]|(?-u:\b)feat\.").unwrap());
pub fn classify(mode: Option<bool>, title: &str, original: &str, names: &[&str]) -> Kind {
    match mode {
        None => return Kind::Unknown,
        Some(false) => return Kind::Karaoke,
        _ => {}
    }
    if COVER.is_match(title) {
        return Kind::Cover;
    }
    let credit = norm(original);
    if matches!(
        credit.as_str(),
        "" | "unknown" | "不明" | "原唱不明" | "n/a" | "未登録"
    ) {
        return Kind::Unknown;
    }
    let mut named = false;
    for name in names {
        if name.trim().is_empty() {
            continue;
        }
        named = true;
        if norm(name) == credit || ALIAS.split(name).any(|n| norm(n) == credit) {
            return Kind::Original;
        }
    }
    if !named || COLLAB.is_match(original) {
        return Kind::Unknown;
    }
    Kind::Cover
}
pub fn song(row: &Value, a: &Artist, end: Day) -> Option<Track> {
    let channel_id = row["channel"]["id"]
        .as_str()
        .unwrap_or_else(|| field(row, "channel_id"));
    if channel_id != a.id
        || (!field(row, "channel_id").is_empty() && field(row, "channel_id") != a.id)
        || !matches!(field(row, "status"), "" | "ok")
    {
        return None;
    }
    let start = if row["start"].is_null() {
        0
    } else {
        u32::try_from(count(&row["start"])?).ok()?
    };
    let stop = count(&row["end"])
        .and_then(|n| u32::try_from(n).ok())
        .filter(|v| *v > start);
    let title = field(row, "name");
    let credit = field(row, "original_artist");
    let kind = classify(
        row["is_mv"].as_bool(),
        title,
        credit,
        &[
            &a.name,
            &a.alias,
            field(&row["channel"], "name"),
            field(&row["channel"], "english_name"),
        ],
    );
    let date = field(row, "available_at")
        .get(..10)
        .and_then(|s| parse_day(s, end));
    let track = Track {
        video: field(row, "video_id").into(),
        title: title.into(),
        start,
        end: stop,
        kind,
        date,
        credit: credit.into(),
        views: None,
    };
    track.valid().then_some(track)
}

pub struct Page {
    pub rows: Vec<Value>,
    pub next: usize,
    pub more: bool,
}
/// Offset is measured before filtering and deduplication. A short page can be
/// followed by another page. A total with relation "gte" is only a lower bound.
pub fn page(body: &str, offset: usize) -> Result<Page> {
    let root = json(body)?;
    let hits = &root["responses"][0]["hits"];
    let search = hits["hits"].is_array();
    let rows: Vec<Value> = if search {
        hits["hits"]
            .as_array()
            .unwrap()
            .iter()
            .map(|v| v["_source"].clone())
            .collect()
    } else {
        root.as_array()
            .or_else(|| root["items"].as_array())
            .ok_or(Problem::Format)?
            .to_vec()
    };
    if rows.iter().any(|item| !item.is_object()) {
        return Err(Problem::Format);
    }
    let raw = if search {
        &hits["total"]
    } else {
        &root["total"]
    };
    let total = if raw["relation"] == "gte" {
        None
    } else {
        count(raw).or_else(|| count(&raw["value"]))
    };
    let next = offset.checked_add(rows.len()).ok_or(Problem::Format)?;
    if let Some(n) = total {
        if n < (next as i64) || (rows.is_empty() && (next as i64) < n) {
            return Err(Problem::Partial);
        }
    }
    let more = !rows.is_empty() && total != Some(next as i64);
    Ok(Page { rows, next, more })
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct Channel {
    pub artist: Artist,
    pub subs: Option<i64>,
    pub views: Option<i64>,
}
pub fn directory(rows: &[Value]) -> Vec<Channel> {
    let mut out = BTreeMap::new();
    for v in rows {
        let id = field(v, "id");
        let name = field(v, "name");
        if !channel(id) || name.is_empty() {
            continue;
        }
        let artist = Artist {
            id: id.into(),
            name: name.into(),
            alias: field(v, "english_name").into(),
            avatar: format!("https://holodex.net/statics/channelImg/{id}/200.png"),
            ..Artist::default()
        };
        out.insert(
            id,
            Channel {
                artist,
                subs: count(&v["subscriber_count"]),
                views: count(&v["view_count"]),
            },
        );
    }
    out.into_values().collect()
}
fn ts(d: &Value) -> Option<i64> {
    DateTime::parse_from_rfc3339(d.as_str()?)
        .ok()
        .map(|time| time.timestamp())
}
pub fn streams(rows: &[Value], at: i64, from: i64) -> Vec<Stream> {
    let mut result = BTreeMap::new();
    for item in rows {
        if item["type"] != "stream" || item["status"] != "past" {
            continue;
        }
        let id = field(&item["channel"], "id");
        let v = field(item, "id");
        if !channel(id) || !video(v) {
            continue;
        }
        let Some(start) = ts(&item["start_actual"])
            .or_else(|| ts(&item["live_info"]["start_actual"]))
            .filter(|n| (from..=at).contains(n))
        else {
            continue;
        };
        let duration = count(&item["duration"])
            .and_then(|v| u32::try_from(v).ok())
            .filter(|v| *v > 0);
        result.insert(
            v,
            Stream {
                video: v.into(),
                id: id.into(),
                start,
                duration,
            },
        );
    }
    result.into_values().collect()
}
pub fn schedule(rows: &[Value], now: i64) -> Vec<Event> {
    let mut seen = HashSet::new();
    let mut events = Vec::new();
    for item in rows {
        let id = field(item, "id");
        let artist = field(&item["channel"], "name");
        if !video(id) || artist.is_empty() || !matches!(field(item, "status"), "live" | "upcoming")
        {
            continue;
        }
        let live = item["status"] == "live";
        let Some(start) = ["start_actual", "start_scheduled", "available_at"]
            .iter()
            .find_map(|k| ts(&item[k]).or_else(|| ts(&item["live_info"][k])))
        else {
            continue;
        };
        if (!live && start <= now) || !seen.insert(id) {
            continue;
        }
        events.push(Event {
            video: id.into(),
            artist: artist.into(),
            title: field(item, "title").into(),
            start,
            live,
        });
    }
    events.sort_by_key(|e| (!e.live, e.start));
    events
}
