//! All identities and statistics are public metadata. A performance is identified by
//! video + start second, never the title or the order of rows in the feed.
use chrono::{DateTime, NaiveDate};
use serde::{Deserialize, Serialize};
use std::collections::{BTreeMap, BTreeSet};
use unicode_normalization::UnicodeNormalization;

pub type Day = NaiveDate;
pub type Series = BTreeMap<Day, Sample>;
pub const DAY: i64 = 86_400;
pub const MAX_COUNT: i64 = 9_007_199_254_740_991;
pub const GROUPS: [&str; 8] = [
    "Hololive",
    "Nijisanji",
    "774inc",
    "Riot Music",
    "KAMITSUBAKI",
    "GuildCQ",
    "ReAcT",
    "Independents",
];

pub fn today(now: i64) -> Day {
    DateTime::from_timestamp(now, 0)
        .unwrap_or(DateTime::UNIX_EPOCH)
        .date_naive()
}
pub fn parse_day(raw: &str, end: Day) -> Option<Day> {
    if raw.len() != 10 {
        return None;
    }
    let d = Day::parse_from_str(raw, "%Y-%m-%d").ok()?;
    (d <= end && d.to_string() == raw).then_some(d)
}
pub fn video(id: &str) -> bool {
    id.len() == 11 && token(id)
}
pub fn channel(id: &str) -> bool {
    id.len() == 24 && id.starts_with("UC") && token(id)
}
pub fn token(id: &str) -> bool {
    !id.is_empty()
        && id
            .bytes()
            .all(|v| v.is_ascii_alphanumeric() || b"-_".contains(&v))
}
pub fn slug(id: &str) -> bool {
    token(id) && id.len() <= 100 && !id.contains('_') && id.to_ascii_lowercase() == id
}
pub fn spotify_id(id: &str) -> bool {
    id.len() == 22 && id.bytes().all(|v| v.is_ascii_alphanumeric())
}
pub fn norm(name: &str) -> String {
    name.nfkc()
        .flat_map(char::to_lowercase)
        .filter(|c| !c.is_whitespace() && !"·・.‐’'-".contains(*c))
        .collect()
}

#[derive(Clone, Copy, Debug, PartialEq, Eq, PartialOrd, Ord, Deserialize, Serialize, Default)]
#[serde(rename_all = "lowercase")]
pub enum Metric {
    #[default]
    Subs,
    Views,
    Listeners,
    Followers,
    Originals,
    Streams,
    Duration,
}
impl Metric {
    pub fn music(self) -> bool {
        matches!(self, Self::Listeners | Self::Followers | Self::Originals)
    }
    pub fn activity(self) -> bool {
        matches!(self, Self::Streams | Self::Duration)
    }
    pub fn audience(self) -> bool {
        matches!(self, Self::Listeners | Self::Followers)
    }
}
#[derive(Clone, Debug, Default, Serialize, Deserialize, PartialEq, Eq)]
#[serde(default)]
pub struct Artist {
    pub id: String,
    pub name: String,
    pub alias: String,
    pub avatar: String,
    pub official: String,
    pub chart: String,
    pub spotify: String,
    pub color: String,
}
impl Artist {
    pub fn matches(&self, query: &str) -> bool {
        query.is_empty()
            || norm(&self.name).contains(query)
            || norm(&self.alias).contains(query)
            || norm(&self.id).contains(query)
    }
    pub fn valid(&self) -> bool {
        channel(&self.id)
            && !self.name.trim().is_empty()
            && (self.official.is_empty() || slug(&self.official))
            && (self.chart.is_empty() || slug(&self.chart))
            && (self.spotify.is_empty() || spotify_id(&self.spotify))
    }
}
pub fn bundled() -> Vec<Artist> {
    // Identity links only. This table never contains measured values or artwork.
    include_str!("../data/hololive.tsv")
        .lines()
        .skip(1)
        .filter_map(|line| {
            let cols: Vec<_> = line.split('\t').collect();
            let [id, name, alias, official, chart, spotify, color, avatar] = cols.as_slice() else {
                return None;
            };
            let a = Artist {
                id: id.to_string(),
                name: name.to_string(),
                alias: alias.to_string(),
                official: official.to_string(),
                chart: chart.to_string(),
                spotify: spotify.to_string(),
                color: color.to_string(),
                avatar: if avatar.is_empty() {
                    String::new()
                } else {
                    format!("https://hololive.hololivepro.com/wp-content/{avatar}")
                },
            };
            a.valid().then_some(a)
        })
        .collect()
}

/// A total and (only when checked against that exact total) its published 30-day delta.
#[derive(Clone, Copy, Debug, Serialize, Deserialize, PartialEq, Eq)]
pub struct Sample(pub i64, pub Option<(i64, i64)>);
impl Sample {
    pub fn valid(self) -> bool {
        (0..=MAX_COUNT).contains(&self.0)
            && self.1.is_none_or(|(total, d)| {
                (0..=MAX_COUNT).contains(&total) && (-MAX_COUNT..=total).contains(&d)
            })
    }
    pub fn change(self, series: &Series, end: Day, period: u32) -> Option<i64> {
        if let (30, Some((_, delta))) = (period, self.1) {
            return Some(delta);
        }
        let date = end.checked_sub_days(chrono::Days::new(period.into()))?;
        series.get(&date).map(|prior| self.0 - prior.0)
    }
}
pub fn merge_day(series: &mut Series, date: Day, sample: Sample) {
    if !sample.valid() {
        return;
    }
    // Keep a verified monthly report paired with its original end total, even when
    // the same UTC day has an updated observation from Holodex.
    let report = sample.1.or_else(|| series.get(&date).and_then(|s| s.1));
    series.insert(date, Sample(sample.0, report));
}
#[derive(Clone, Copy, Default, Debug, Serialize, Deserialize, PartialEq, Eq)]
#[serde(rename_all = "lowercase")]
pub enum Kind {
    Original,
    Cover,
    Karaoke,
    #[default]
    Unknown,
    All,
}
#[derive(Debug, Clone, Default, Serialize, Deserialize, PartialEq, Eq)]
#[serde(default)]
pub struct Track {
    pub video: String,
    pub title: String,
    pub start: u32,
    pub end: Option<u32>,
    pub kind: Kind,
    pub date: Option<Day>,
    pub views: Option<i64>,
    pub credit: String,
}
impl Track {
    pub fn valid(&self) -> bool {
        video(&self.video)
            && !self.title.trim().is_empty()
            && self.title.len() <= 1800
            // The Android timestamp and playback URI consume nonnegative JVM Ints.
            && i32::try_from(self.start).is_ok()
            && self.end.is_none_or(|e| e > self.start && i32::try_from(e).is_ok())
            && self.kind != Kind::All
            && self.views.is_none_or(|v| (0..=MAX_COUNT).contains(&v))
    }
    pub fn key(&self) -> (&str, u32) {
        (&self.video, self.start)
    }
}
#[derive(Clone, Debug, Serialize, Deserialize, PartialEq, Eq)]
pub struct Release {
    pub slug: String,
    pub title: String,
    pub cover: String,
}
#[derive(Clone, Debug, Default, Serialize, Deserialize, PartialEq, Eq)]
pub struct Event {
    pub video: String,
    pub artist: String,
    pub title: String,
    pub start: i64,
    pub live: bool,
}
#[derive(Clone, Debug, Default, Serialize, Deserialize, PartialEq, Eq)]
pub struct Stream {
    pub video: String,
    pub id: String,
    pub start: i64,
    pub duration: Option<u32>,
}
#[derive(Default, Clone, Debug, Serialize, Deserialize)]
#[serde(default)]
pub struct Activity {
    pub at: i64,
    pub from: i64,
    pub complete: bool,
    pub events: Vec<Stream>,
}

#[derive(Default, Clone, Debug, Serialize, Deserialize)]
#[serde(default)]
pub struct Profile {
    pub series: BTreeMap<Metric, Series>,
    pub history_at: i64,
    pub songs_at: i64,
    pub releases_at: i64,
    pub songs: Vec<Track>,
    pub releases: Vec<Release>,
    pub original_count: u32,
}
impl Profile {
    pub fn add(&mut self, m: Metric, d: Day, s: Sample) {
        merge_day(self.series.entry(m).or_default(), d, s)
    }
    pub fn prune_invalid(&mut self, end: Day) {
        for s in self.series.values_mut() {
            s.retain(|d, v| *d <= end && v.valid())
        }
        self.songs.retain(Track::valid);
        self.releases.retain(|r| {
            slug(&r.slug)
                && !r.title.is_empty()
                && r.cover
                    .starts_with("https://hololive.hololivepro.com/wp-content/")
        });
    }
}
#[derive(Clone, Default, Debug, Serialize, Deserialize)]
#[serde(default)]
pub struct Favorites {
    pub artists: BTreeSet<String>,
    pub recent: Vec<Selection>,
}
#[derive(Clone, Debug, Serialize, Deserialize, PartialEq, Eq)]
pub struct Selection {
    pub artist: String,
    pub label: String,
    pub track: Track,
}
