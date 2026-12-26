use super::*;
use crate::model::*;
use chrono::DateTime;
use scraper::Html;
use std::collections::HashSet;

pub fn schedule(body: &str, now: i64) -> Result<Vec<Event>> {
    let page = Html::parse_document(body);
    let (stamp, names) = (css("[data-start-time]"), css(".name"));
    let mut recognized = false;
    let mut events = Vec::new();
    let mut seen = HashSet::new();
    for a in page.select(&css("a[href]")) {
        let Some(id) = a
            .attr("href")
            .and_then(|s| s.strip_prefix("https://www.youtube.com/watch?v="))
            .filter(|s| video(s))
        else {
            continue;
        };
        let Some(time) = a
            .select(&stamp)
            .next()
            .and_then(|e| e.attr("data-start-time"))
            .and_then(|d| DateTime::parse_from_rfc3339(d).ok())
        else {
            continue;
        };
        let Some(artist) = a.select(&names).next().map(text).filter(|s| !s.is_empty()) else {
            continue;
        };
        let style = a
            .attr("style")
            .unwrap_or_default()
            .split_whitespace()
            .collect::<String>();
        let live =
            style.contains("pxredsolid") || a.text().any(|t| matches!(t.trim(), "LIVE" | "配信中"));
        let start = time.timestamp();
        recognized = true;
        if (!live && start <= now) || !seen.insert(id) {
            continue;
        }
        events.push(Event {
            video: id.to_owned(),
            artist,
            start,
            live,
            title: String::new(),
        })
    }
    if !recognized {
        return Err(Problem::Format);
    }
    events.sort_by_key(|e| (!e.live, e.start));
    Ok(events)
}
pub fn releases(body: &str, artist: &Artist) -> Result<Vec<Release>> {
    let page = Html::parse_document(body);
    let mut seen = HashSet::new();
    let mut list = Vec::new();
    let (txt, img, kind) = (css("p.txt"), css("img"), css(".v_cat"));
    let canon = format!(
        "https://hololive.hololivepro.com/en/talents/{}/",
        artist.official
    );
    if !page
        .select(&css("[rel=canonical], meta[property='og:url']"))
        .any(|e| {
            e.attr("href")
                .or_else(|| e.attr("content"))
                .is_some_and(|v| v.trim_end_matches('/') == canon.trim_end_matches('/'))
        })
    {
        return Err(Problem::Format);
    }
    for link in page.select(&css("a[href]")) {
        let Some(path) = link
            .attr("href")
            .and_then(|s| s.strip_prefix("https://hololive.hololivepro.com/en/music/"))
            .map(|v| v.trim_end_matches('/'))
            .filter(|s| slug(s))
        else {
            continue;
        };
        let Some(cover) = link
            .select(&img)
            .next()
            .and_then(|e| e.attr("src"))
            .filter(|v| v.starts_with("https://hololive.hololivepro.com/wp-content/"))
        else {
            continue;
        };
        let Some(title) = link.select(&txt).next().map(text).filter(|v| !v.is_empty()) else {
            continue;
        };
        if link.select(&kind).any(|e| text(e) == "idol-project") || !seen.insert(path) {
            continue;
        }
        list.push(Release {
            slug: path.into(),
            title,
            cover: cover.into(),
        })
    }
    Ok(list)
}
