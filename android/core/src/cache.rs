//! Versioned private app files. The snapshot age is distinct from the UTC day
//! printed on a chart. No automatic eviction of valid historical observations.
use crate::{
    model::*,
    sources::{chart, dex::Channel, history::Audience, Problem, Result},
};
use serde::{de::DeserializeOwned, Deserialize, Serialize};
use std::{
    collections::BTreeMap,
    fs::{self, File},
    io::{BufWriter, Write},
    path::{Path, PathBuf},
};
pub fn fresh(at: i64, now: i64, seconds: i64) -> bool {
    at > 0 && at <= now && now - at < seconds
}
fn read<T: DeserializeOwned + Default>(path: &Path, error: &mut bool) -> T {
    let value = fs::read(path);
    match value {
        Ok(bytes) => serde_json::from_slice(&bytes).unwrap_or_else(|_| {
            *error = true;
            T::default()
        }),
        Err(e) if e.kind() == std::io::ErrorKind::NotFound => T::default(),
        Err(_) => {
            *error = true;
            T::default()
        }
    }
}
fn write<T: Serialize>(path: &Path, value: &T) -> Result<()> {
    let run = || -> std::io::Result<()> {
        if let Some(parent) = path.parent() {
            fs::create_dir_all(parent)?
        }
        let temp = path.with_extension("pending");
        let mut out = BufWriter::new(File::create(&temp)?);
        serde_json::to_writer(&mut out, value)?;
        out.flush()?;
        out.get_ref().sync_all()?;
        fs::rename(temp, path)?;
        Ok(())
    };
    run().map_err(|_| Problem::Storage)
}
#[derive(Serialize, Deserialize, Debug, Default, Clone)]
pub struct Stamp<T> {
    pub at: i64,
    pub items: T,
    pub partial: bool,
}

pub struct Store {
    dir: PathBuf,
    pub org: usize,
    pub artists: Vec<Artist>,
    pub profiles: BTreeMap<String, Profile>,
    pub audience: Stamp<Audience>,
    pub roster: Stamp<Vec<Channel>>,
    pub schedule: Stamp<Vec<Event>>,
    pub index: Stamp<chart::Index>,
    pub activity: Activity,
    pub favorites: Favorites,
    pub warning: bool,
}
impl Store {
    pub fn open(root: &Path, org: usize, now: i64) -> Self {
        let org = if org < GROUPS.len() { org } else { 0 };
        let dir = root.join("v1").join(format!("org-{org}"));
        let mut warning = false;
        let roster: Stamp<Vec<Channel>> = read(&dir.join("roster.json"), &mut warning);
        let schedule = read(&dir.join("live.json"), &mut warning);
        let index = read(&dir.join("index.json"), &mut warning);
        let activity = read(&dir.join("activity.json"), &mut warning);
        let favorites = read(&dir.join("favorites.json"), &mut warning);
        let audience = read(&dir.join("audience.json"), &mut warning);
        let mut s = Self {
            dir,
            org,
            artists: vec![],
            profiles: BTreeMap::new(),
            audience,
            roster,
            schedule,
            index,
            activity,
            favorites,
            warning,
        };
        s.load_artists(now);
        for history in s.audience.items.values_mut() {
            for series in history.values_mut() {
                series.retain(|d, v| *d <= today(now) && v.valid())
            }
        }
        s.favorites
            .recent
            .retain(|v| channel(&v.artist) && v.track.valid());
        s.schedule.items.retain(|v| video(&v.video));
        s
    }
    fn load_artists(&mut self, now: i64) {
        let mut list = if self.org == 0 { bundled() } else { Vec::new() };
        let mut ids: std::collections::HashSet<_> = list.iter().map(|a| a.id.clone()).collect();
        for c in &self.roster.items {
            if c.artist.valid() && ids.insert(c.artist.id.clone()) {
                list.push(c.artist.clone())
            }
        }
        for a in &list {
            if !self.profiles.contains_key(&a.id) {
                let mut p: Profile = read(&self.path(&a.id), &mut self.warning);
                p.prune_invalid(today(now));
                self.profiles.insert(a.id.clone(), p);
            }
        }
        self.artists = list;
        self.match_artists();
        if self.roster.at > 0 && self.roster.at <= now {
            for c in &self.roster.items {
                if let Some(p) = self.profiles.get_mut(&c.artist.id) {
                    for (m, n) in [(Metric::Subs, c.subs), (Metric::Views, c.views)] {
                        if let Some(v) = n {
                            p.add(m, today(self.roster.at), Sample(v, None))
                        }
                    }
                }
            }
        }
    }
    fn match_artists(&mut self) {
        if self.index.items.is_empty() {
            return;
        }
        for a in &mut self.artists {
            // The bundled directory's channel matches are already verified.
            if a.official.is_empty() {
                a.chart = chart::unique(&self.index.items, a).unwrap_or_default();
            }
        }
    }
    pub fn update_index(&mut self, now: i64, index: chart::Index) -> Result<()> {
        let stamp = Stamp {
            at: now,
            items: index,
            partial: false,
        };
        write(&self.dir.join("index.json"), &stamp)?;
        self.index = stamp;
        self.match_artists();
        Ok(())
    }
    fn path(&self, id: &str) -> PathBuf {
        self.dir.join("channels").join(format!("{id}.json"))
    }
    pub fn artist(&self, id: &str) -> Option<&Artist> {
        self.artists.iter().find(|a| a.id == id)
    }
    pub fn series(&self, id: &str, m: Metric) -> Option<&Series> {
        if m.audience() {
            self.audience.items.get(id)?.get(&m)
        } else {
            self.profiles.get(id)?.series.get(&m)
        }
    }
    pub fn profile_mut(&mut self, id: &str) -> Result<&mut Profile> {
        self.profiles.get_mut(id).ok_or(Problem::Format)
    }
    pub fn save_profile(&self, id: &str) -> Result<()> {
        if !channel(id) {
            return Err(Problem::Format);
        }
        write(
            &self.path(id),
            self.profiles.get(id).ok_or(Problem::Format)?,
        )
    }
    pub fn update_audience(&mut self, now: i64, items: Audience) -> Result<()> {
        // A shorter upstream window must never erase older local history.
        for (id, history) in items {
            for (m, s) in history {
                self.audience
                    .items
                    .entry(id.clone())
                    .or_default()
                    .entry(m)
                    .or_default()
                    .extend(s);
            }
        }
        let old = self.audience.at;
        self.audience.at = now;
        if let Err(e) = write(&self.dir.join("audience.json"), &self.audience) {
            self.audience.at = old;
            return Err(e);
        }
        Ok(())
    }
    pub fn update_roster(&mut self, now: i64, items: Vec<Channel>, partial: bool) -> Result<()> {
        if partial && !self.roster.partial && !self.roster.items.is_empty() {
            return Err(Problem::Partial);
        }
        let roster = Stamp {
            at: now,
            items,
            partial,
        };
        write(&self.dir.join("roster.json"), &roster)?;
        self.roster = roster;
        self.load_artists(now);
        for c in &self.roster.items {
            if c.artist.valid() && (c.subs.is_some() || c.views.is_some()) {
                self.save_profile(&c.artist.id)?
            }
        }
        Ok(())
    }
    pub fn update_live(&mut self, now: i64, items: Vec<Event>, partial: bool) -> Result<()> {
        let events = Stamp {
            at: now,
            items,
            partial,
        };
        write(&self.dir.join("live.json"), &events)?;
        self.schedule = events;
        Ok(())
    }
    pub fn update_activity(&mut self, stats: Activity) -> Result<()> {
        if !stats.complete && self.activity.complete {
            return Err(Problem::Partial);
        }
        write(&self.dir.join("activity.json"), &stats)?;
        self.activity = stats;
        Ok(())
    }
    pub fn save_favorites(&self) -> Result<()> {
        write(&self.dir.join("favorites.json"), &self.favorites)
    }
    pub fn visible_events(&self, now: i64) -> Vec<&Event> {
        self.schedule
            .items
            .iter()
            .filter(|ev| {
                if ev.live {
                    fresh(self.schedule.at, now, 1800)
                } else {
                    ev.start > now
                }
            })
            .collect()
    }
}
