//! Collect real, dated public metadata into an isolated test directory. Never
//! bundled in the APK. Use only for development, not as a background crawler.
use std::{path::PathBuf, time::Duration};
use vtuber::{
    cache::{fresh, Store},
    model::*,
    sources::{transport::Http, Problem},
    sync::Work,
};

fn main() {
    let path = PathBuf::from(
        std::env::args()
            .nth(1)
            .expect("supply a new or existing local cache directory"),
    );
    let now = chrono::Utc::now().timestamp();
    let mut store = Store::open(&path, 0, now);
    let client = Http::default();
    let mut jobs = vec![];
    if !fresh(store.audience.at, now, DAY) {
        jobs.push(Work::Audience)
    }
    if !fresh(store.schedule.at, now, 55) {
        jobs.push(Work::Live)
    }
    for a in &store.artists {
        if !fresh(store.profiles[&a.id].history_at, now, DAY / 2) {
            jobs.push(Work::History(a.id.clone()))
        }
    }
    for a in &store.artists {
        let featured = matches!(
            a.official.as_str(),
            "hoshimachi-suisei"
                | "houshou-marine"
                | "mori-calliope"
                | "usada-pekora"
                | "sakuramiko"
                | "tokino-sora"
        );
        if featured && !fresh(store.profiles[&a.id].releases_at, now, DAY) {
            jobs.push(Work::Releases(a.clone()))
        }
        if (featured || std::env::args().any(|s| s == "--include-originals"))
            && !a.chart.is_empty()
            && !fresh(store.profiles[&a.id].songs_at, now, DAY / 2)
        {
            jobs.push(Work::Songs(a.clone()))
        }
    }
    for (i, item) in jobs.iter().enumerate() {
        let ts = chrono::Utc::now().timestamp();
        let result = item
            .execute(&client, 0, "", ts, &|| true)
            .and_then(|u| u.apply(&mut store, ts));
        let name = match item {
            Work::History(id) => format!("daily {id}"),
            Work::Songs(a) => format!("tracks {}", a.name),
            Work::Releases(a) => format!("releases {}", a.name),
            _ => format!("{item:?}"),
        };
        println!("{}/{} {name} {result:?}", i + 1, jobs.len());
        if matches!(result, Err(Problem::Limited(_))) {
            break;
        }
        std::thread::sleep(Duration::from_millis(900));
    }
    for m in [
        Metric::Subs,
        Metric::Views,
        Metric::Listeners,
        Metric::Followers,
        Metric::Originals,
    ] {
        let size = store
            .artists
            .iter()
            .filter(|a| store.series(&a.id, m).is_some_and(|s| !s.is_empty()))
            .count();
        println!("{m:?}: {size} valid series")
    }
}
