//! VTUBER CHART LOG. Parse the visible sections and public counters as data.
//! No scripts are evaluated. No iframe, sound, video or player URL is fetched.
use super::*;
use crate::model::*;
use regex::Regex;
use scraper::Html;
use std::{
    collections::{HashMap, HashSet},
    sync::LazyLock,
};

#[derive(Default, Debug)]
pub struct Page {
    pub tracks: Vec<Track>,
    pub more: bool,
}
#[derive(Default, Debug)]
pub struct Catalogue {
    pub tracks: Vec<Track>,
    pub total: Option<i64>,
    pub originals: u32,
}
static VALUE: LazyLock<Regex> =
    LazyLock::new(|| Regex::new(r#""id":"([\w-]{11})","initial":([0-9]+)"#).unwrap());
static DATE: LazyLock<Regex> =
    LazyLock::new(|| Regex::new(r"(\d{4})年\s*(\d{1,2})月\s*(\d{1,2})日").unwrap());
fn date(s: &str, end: Day) -> Option<Day> {
    let c = DATE.captures(s)?;
    Day::from_ymd_opt(c[1].parse().ok()?, c[2].parse().ok()?, c[3].parse().ok()?)
        .filter(|d| *d <= end)
}
fn movie(path: &str) -> Option<&str> {
    path.strip_prefix("/mv/")?
        .strip_suffix('/')
        .filter(|s| video(s))
}
fn canonical(page: &Html, path: &str) -> bool {
    let url = format!("https://vtuber.lunaety.com{path}");
    page.select(&css("link[rel=canonical]"))
        .any(|e| e.attr("href") == Some(&url))
}

fn songs_in_block(
    node: ElementRef<'_>,
    kind: Kind,
    views: &HashMap<&str, i64>,
    end: Day,
) -> Option<Track> {
    let (id, title) = node.select(&css("a[href]")).find_map(|a| {
        let id = movie(a.attr("href")?)?;
        let title = text(a);
        (!title.is_empty()).then_some((id, title))
    })?;
    let t = Track {
        video: id.into(),
        title,
        kind,
        date: date(&text(node), end),
        views: views.get(id).copied(),
        ..Track::default()
    };
    t.valid().then_some(t)
}
fn karaoke(page: &Html, payload: &str, end: Day) -> Vec<Track> {
    let mut rows = Vec::new();
    // Anchor the list to the video explicitly embedded in the singing section.
    let Some(frame) = page.select(&css("section#sing iframe")).next() else {
        return rows;
    };
    let Some(id) = frame
        .attr("src")
        .and_then(|s| s.strip_prefix("https://www.youtube.com/embed/"))
        .and_then(|s| s.split('?').next())
        .filter(|id| video(id))
    else {
        return rows;
    };
    let start = format!(r#""rows":[{{"id":"{id}""#);
    if let Some(i) = payload.find(&start) {
        let mut stream =
            serde_json::Deserializer::from_str(&payload[i + 7..]).into_iter::<Vec<Value>>();
        if let Some(Ok(items)) = stream.next() {
            for item in items {
                if let (Some(v), Some(name)) = (item["id"].as_str(), item["title"].as_str()) {
                    let t = Track {
                        video: v.into(),
                        title: name.into(),
                        date: item["day"].as_str().and_then(|s| date(s, end)),
                        kind: Kind::Karaoke,
                        ..Track::default()
                    };
                    if t.valid() {
                        rows.push(t)
                    }
                }
            }
        }
    }
    if rows.is_empty() {
        let t = Track {
            video: id.into(),
            title: frame.attr("title").unwrap_or_default().into(),
            kind: Kind::Karaoke,
            ..Track::default()
        };
        if t.valid() {
            rows.push(t)
        }
    }
    rows
}
pub fn profile(body: &str, artist: &Artist, end: Day) -> Result<Page> {
    let page = Html::parse_document(body);
    let path = format!("/v/{}/", artist.chart);
    if !slug(&artist.chart) || !canonical(&page, &path) {
        return Err(Problem::Format);
    }
    let channel_url = format!("https://www.youtube.com/channel/{}", artist.id);
    if !page
        .select(&css("a[href]"))
        .any(|a| a.attr("href") == Some(&channel_url))
    {
        return Err(Problem::Format);
    }
    let payload = body.replace(r#"\""#, "\"");
    let mut tracks = karaoke(&page, &payload, end);
    let more = page
        .select(&css("a[href]"))
        .any(|e| e.attr("href") == Some(&format!("{path}songs/")));
    if !more {
        let v = values(&payload);
        for (s, kind) in [
            ("section#original tr", Kind::Original),
            ("section#cover tr", Kind::Cover),
        ] {
            for row in page.select(&css(s)) {
                if row.select(&css("a[href^='/mv/']")).next().is_some() {
                    tracks.push(songs_in_block(row, kind, &v, end).ok_or(Problem::Format)?);
                }
            }
        }
    }
    Ok(Page { tracks, more })
}
fn values(raw: &str) -> HashMap<&str, i64> {
    VALUE
        .captures_iter(raw)
        .filter_map(|m| {
            let id = m.get(1)?.as_str();
            let n = m[2].parse().ok()?;
            (video(id) && (0..=MAX_COUNT).contains(&n)).then_some((id, n))
        })
        .collect()
}
pub fn song_page(body: &str, artist: &Artist, num: u32, end: Day) -> Result<Page> {
    let page = Html::parse_document(body);
    let base = format!("/v/{}/songs/", artist.chart);
    let path = if num == 1 {
        base.clone()
    } else {
        format!("{base}{num}/")
    };
    if !slug(&artist.chart) || !canonical(&page, &path) {
        return Err(Problem::Format);
    }
    let payload = body.replace(r#"\""#, "\"");
    let views = values(&payload);
    let mut tracks = Vec::new();
    for item in page.select(&css("[data-kind]")) {
        let kind = match item.attr("data-kind") {
            Some("original") => Kind::Original,
            Some("cover") => Kind::Cover,
            _ => Kind::Unknown,
        };
        tracks.push(songs_in_block(item, kind, &views, end).ok_or(Problem::Format)?);
    }
    if tracks.is_empty() {
        return Err(Problem::Format);
    }
    let next = format!("{base}{}/", num + 1);
    let more = page
        .select(&css("a[href]"))
        .any(|e| e.attr("href") == Some(&next));
    Ok(Page { tracks, more })
}
// Publish a daily original-song total only for a complete, unambiguous collection.
// Never publish partial sums. A missing counter does not make the track disappear.
pub fn finish(mut tracks: Vec<Track>) -> Result<Catalogue> {
    let mut seen = HashSet::new();
    let mut unique = HashMap::new();
    for t in &tracks {
        if !t.valid() {
            return Err(Problem::Format);
        }
        if let Some(kind) = unique.insert(t.key(), t.kind) {
            if kind != t.kind {
                return Err(Problem::Format);
            }
        }
    }
    // Match musicTrend.collect's Map.set. If page boundaries overlap and a
    // counter has changed between requests, keep the latest observation.
    tracks.reverse();
    tracks.retain(|t| seen.insert((t.video.clone(), t.start)));
    tracks.reverse();
    tracks.sort_by(|a, b| b.date.cmp(&a.date));
    let original: Vec<_> = tracks.iter().filter(|t| t.kind == Kind::Original).collect();
    let originals = original.len() as u32;
    let total = original
        .iter()
        .try_fold(0i64, |n, t| n.checked_add(t.views?))
        .filter(|n| originals > 0 && *n <= MAX_COUNT);
    Ok(Catalogue {
        tracks,
        total,
        originals,
    })
}

/// Slugs are candidates, never identities. The profile parser must also find the
/// exact channel link before accepting any songs or totals for this artist.
pub type Index = std::collections::BTreeMap<String, String>;
pub fn directory(body: &str) -> Result<Index> {
    let page = Html::parse_document(body);
    if !canonical(&page, "/v/") {
        return Err(Problem::Format);
    }
    let mut out = Index::new();
    for node in page.select(&css("a[href^='/v/']")) {
        let Some(id) = node
            .attr("href")
            .and_then(|p| p.strip_prefix("/v/"))
            .and_then(|p| p.strip_suffix('/'))
            .filter(|s| slug(s))
        else {
            continue;
        };
        let label = text(node);
        if !label.is_empty() {
            out.insert(id.to_string(), label);
        }
    }
    if out.is_empty() {
        return Err(Problem::Format);
    }
    Ok(out)
}

static DECORATION: LazyLock<Regex> = LazyLock::new(|| Regex::new("【[^】]*】").unwrap());
pub fn unique(index: &Index, artist: &Artist) -> Option<String> {
    let mut keys = HashSet::new();
    for raw in [&artist.name, &artist.alias] {
        keys.insert(norm(raw));
        let stripped = DECORATION.replace_all(raw, "");
        keys.insert(norm(&stripped));
        for piece in stripped.split(['/', '／']) {
            keys.insert(norm(piece));
        }
    }
    keys.remove("");
    let mut matches = index.iter().filter(|(id, label)| {
        slug(id)
            && (keys.contains(&norm(label))
                || keys.contains(&norm(id))
                || keys.contains(&norm(&id.split('-').rev().collect::<String>())))
    });
    let first = matches.next()?.0;
    matches.next().is_none().then(|| first.clone())
}
