//! Opt-in integration check against actual public metadata. No API key required.
//! Run with cargo test --test public -- --ignored --nocapture
use vtuber::{
    model::*,
    sources::{chart, history, holo, transport::*},
};
#[test]
#[ignore = "requires the live public metadata services"]
fn verify_live_sources() {
    let http = Http::default();
    let artists = bundled();
    let a = artists
        .iter()
        .find(|a| a.official == "hoshimachi-suisei")
        .unwrap();
    let now = chrono::Utc::now().timestamp();
    let end = today(now);
    let history =
        history::daily(&http.get(&format!("{DAILY}{}/", a.id)).unwrap(), &a.id, end).unwrap();
    for m in [Metric::Subs, Metric::Views] {
        let s = &history[&m];
        println!("{m:?} {} observations {:?}", s.len(), s.last_key_value());
        assert!(!s.is_empty());
    }
    let audiences = history::audience(&http.get(AUDIENCE).unwrap(), &artists, end).unwrap();
    println!(
        "{} artist listener series. Latest {:?}",
        audiences.len(),
        audiences[&a.id][&Metric::Listeners].last_key_value()
    );
    assert!(audiences.len() > 5);
    let events = holo::schedule(&http.get(SCHEDULE).unwrap(), now).unwrap();
    println!("{} visible schedule events", events.len());
    let releases =
        holo::releases(&http.get(&format!("{HOLO}{}/", a.official)).unwrap(), a).unwrap();
    println!("{} official releases", releases.len());
    assert!(!releases.is_empty());
    let index = chart::directory(&http.get(CHART).unwrap()).unwrap();
    assert_eq!(chart::unique(&index, a), Some(a.chart.clone()));
    println!(
        "{} chart directory entries, verified artist alias",
        index.len()
    );
    let chart::Catalogue {
        tracks,
        originals,
        total,
    } = read_songs(&http, a, end, &|| true).unwrap();
    println!("{originals} original MVs, {:?} combined views", total);
    for k in [Kind::Original, Kind::Cover, Kind::Karaoke] {
        let n = tracks.iter().filter(|t| t.kind == k).count();
        println!("{k:?}: {n}");
        assert!(n > 0);
    }
    assert!(total.is_some());
}
