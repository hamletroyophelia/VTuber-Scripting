//! Network work is detached from the UI mutex. Check the active request epoch
//! between pages, and discard all obsolete results before committing them.
use crate::{
    cache::Store,
    model::*,
    sources::{chart, dex, history, holo, transport::*, Problem, Result},
};
use chrono::{DateTime, SecondsFormat};
use serde_json::json;
use std::collections::HashSet;
use url::form_urlencoded::Serializer;

#[derive(Debug, Clone, PartialEq, Eq)]
pub enum Work {
    History(String),
    Audience,
    ChartIndex,
    Songs(Artist),
    Releases(Artist),
    Directory,
    Activity,
    Live,
    Performances(Artist, Kind, usize),
}
pub enum Update {
    History(String, history::History),
    Audience(history::Audience),
    ChartIndex(chart::Index),
    Songs(String, chart::Catalogue),
    Releases(String, Vec<Release>),
    Directory(Vec<dex::Channel>, bool),
    Activity(Activity),
    Live(Vec<Event>, bool),
    Performances(Vec<Track>, usize, bool),
}

fn dex_list(
    client: &dyn Transport,
    org: usize,
    key: &str,
    work: &Work,
    now: i64,
    active: &dyn Fn() -> bool,
) -> Result<Update> {
    let organization = GROUPS.get(org).ok_or(Problem::Format)?;
    let from = now - 30 * DAY;
    let iso = |s| {
        DateTime::from_timestamp(s, 0)
            .unwrap_or(DateTime::UNIX_EPOCH)
            .to_rfc3339_opts(SecondsFormat::Secs, true)
    };
    let mut q = Serializer::new(String::new());
    q.append_pair("org", organization);
    let (route, limit, cap) = match work {
        Work::Directory => {
            q.extend_pairs([("type", "vtuber"), ("sort", "suborg")]);
            ("channels", 100, 20)
        }
        Work::Activity => {
            q.extend_pairs([
                ("type", "stream"),
                ("status", "past"),
                ("include", "live_info"),
                ("sort", "available_at"),
                ("order", "desc"),
                ("paginated", "true"),
                ("from", &iso(from)),
                ("to", &iso(now)),
            ]);
            ("videos", 50, 80)
        }
        Work::Live => {
            q.extend_pairs([("max_upcoming_hours", "72"), ("include", "live_info")]);
            ("live", 50, 5)
        }
        _ => return Err(Problem::Format),
    };
    let base = format!("{DEX}{route}?{}&limit={limit}", q.finish());
    let mut seen = HashSet::new();
    let mut rows = Vec::new();
    let mut offset = 0;
    let mut complete = false;
    for _ in 0..cap {
        if !active() {
            return Err(Problem::Partial);
        }
        let url = format!("{base}&offset={offset}");
        let page = match client
            .request(&url, Some(key), None)
            .and_then(|s| dex::page(&s, offset))
        {
            Ok(p) => p,
            Err(Problem::Offline | Problem::Partial | Problem::Http(_)) if !rows.is_empty() => {
                break
            }
            Err(e) => return Err(e),
        };
        let before = seen.len();
        let received = page.rows.len();
        for row in page.rows {
            let Some(id) = row["id"].as_str().filter(|s| {
                if *work == Work::Directory {
                    channel(s)
                } else {
                    video(s)
                }
            }) else {
                return Err(Problem::Format);
            };
            if seen.insert(id.to_string()) {
                rows.push(row)
            }
        }
        if received > 0 && seen.len() == before {
            break;
        }
        if !page.more {
            complete = true;
            break;
        }
        offset = page.next;
    }
    match work {
        Work::Directory => {
            let list = dex::directory(&rows);
            if list.is_empty() {
                return Err(Problem::Format);
            }
            Ok(Update::Directory(list, !complete))
        }
        Work::Activity => Ok(Update::Activity(Activity {
            at: now,
            from,
            complete,
            events: dex::streams(&rows, now, from),
        })),
        _ => Ok(Update::Live(dex::schedule(&rows, now), !complete)),
    }
}
fn performances(
    client: &dyn Transport,
    artist: &Artist,
    kind: Kind,
    offset: usize,
    key: &str,
    end: Day,
) -> Result<Update> {
    if !artist.valid() || offset > 9960 {
        return Err(Problem::Partial);
    }
    let (path, body) = if kind == Kind::All {
        (
            "songs/latest",
            json!({"channel_id":artist.id,"limit":40,"offset":offset,"paginated":true}).to_string(),
        )
    } else {
        let q = json!({"size":30,"from":offset,"sort":[{"available_at":"desc"}],
            "query":{"bool":{"filter":[{"term":{"is_mv":kind!=Kind::Karaoke}},{"term":{"channel_id":artist.id}}]}}});
        (
            "musicdex/elasticsearch/search",
            format!("{{\"index\":\"songs_db\"}}\n{q}\n"),
        )
    };
    let page = dex::page(
        &client.request(&format!("{DEX}{path}"), Some(key), Some(&body))?,
        offset,
    )?;
    let tracks = page
        .rows
        .iter()
        .filter_map(|t| dex::song(t, artist, end))
        .collect();
    Ok(Update::Performances(tracks, page.next, page.more))
}
impl Work {
    pub fn execute(
        &self,
        client: &dyn Transport,
        org: usize,
        key: &str,
        now: i64,
        active: &dyn Fn() -> bool,
    ) -> Result<Update> {
        let end = today(now);
        match self {
            Self::ChartIndex => Ok(Update::ChartIndex(chart::directory(&client.get(CHART)?)?)),
            Self::Audience => Ok(Update::Audience(history::audience(
                &client.get(AUDIENCE)?,
                &bundled(),
                end,
            )?)),
            Self::History(id) if channel(id) => {
                let body = client.get(&format!("{DAILY}{id}/"))?;
                Ok(Update::History(id.clone(), history::daily(&body, id, end)?))
            }
            Self::Songs(a) => Ok(Update::Songs(
                a.id.clone(),
                read_songs(client, a, end, active)?,
            )),
            Self::Releases(a) if slug(&a.official) => {
                let page = client.get(&format!("{HOLO}{}/", a.official))?;
                Ok(Update::Releases(a.id.clone(), holo::releases(&page, a)?))
            }
            Self::Live if org == 0 && key.is_empty() => Ok(Update::Live(
                holo::schedule(&client.get(SCHEDULE)?, now)?,
                false,
            )),
            Self::Performances(..) | Self::Directory | Self::Live | Self::Activity
                if key.is_empty() =>
            {
                Err(Problem::NoKey)
            }
            Self::Directory | Self::Live | Self::Activity => {
                dex_list(client, org, key, self, now, active)
            }
            Self::Performances(a, k, off) => performances(client, a, *k, *off, key, end),
            _ => Err(Problem::Format),
        }
    }
}
impl Update {
    pub fn apply(self, store: &mut Store, now: i64) -> Result<()> {
        match self {
            Self::History(id, values) => {
                let p = store.profile_mut(&id)?;
                if values.is_empty() && p.history_at > 0 {
                    return Err(Problem::Format);
                }
                for (metric, series) in values {
                    for (day, sample) in series {
                        p.add(metric, day, sample)
                    }
                }
                let old = p.history_at;
                p.history_at = now;
                if let Err(e) = store.save_profile(&id) {
                    store.profile_mut(&id)?.history_at = old;
                    return Err(e);
                }
            }
            Self::ChartIndex(index) => store.update_index(now, index)?,
            Self::Audience(items) => store.update_audience(now, items)?,
            Self::Songs(id, collection) => {
                let p = store.profile_mut(&id)?;
                if collection.tracks.is_empty() && !p.songs.is_empty() {
                    return Err(Problem::Format);
                }
                if let Some(total) = collection.total {
                    p.add(Metric::Originals, today(now), Sample(total, None));
                    p.original_count = collection.originals;
                }
                let incomplete = collection.originals > 0 && collection.total.is_none();
                p.songs = collection.tracks;
                let old = p.songs_at;
                if !incomplete {
                    p.songs_at = now
                }
                if let Err(e) = store.save_profile(&id) {
                    store.profile_mut(&id)?.songs_at = old;
                    return Err(e);
                }
                if incomplete {
                    return Err(Problem::Partial);
                }
            }
            Self::Releases(id, list) => {
                let p = store.profile_mut(&id)?;
                if list.is_empty() && !p.releases.is_empty() {
                    return Err(Problem::Format);
                }
                p.releases = list;
                let old = p.releases_at;
                p.releases_at = now;
                if let Err(e) = store.save_profile(&id) {
                    store.profile_mut(&id)?.releases_at = old;
                    return Err(e);
                }
            }
            Self::Directory(list, partial) => store.update_roster(now, list, partial)?,
            Self::Activity(stats) => store.update_activity(stats)?,
            Self::Live(events, partial) => store.update_live(now, events, partial)?,
            Self::Performances(..) => return Err(Problem::Format),
        }
        Ok(())
    }
}
