//! Test adapter for tools/parity.cjs. This target is never linked into the APK.
use chrono::Days;
use serde::Deserialize;
use serde_json::{json, Value};
use vtuber::{
    cache::fresh,
    model::*,
    rank::{self, Filter, Timeline},
    sources::{chart, dex, history},
};

#[derive(Deserialize)]
struct Input {
    entries: Vec<Entry>,
    metric: Metric,
    period: u32,
    growth: bool,
    all: bool,
    plot_end: Option<u64>,
}
#[derive(Deserialize)]
struct Entry {
    id: String,
    points: Vec<(u64, i64)>,
    monthly: Vec<(u64, (i64, i64))>,
}
fn day(n: u64) -> Day {
    Day::from_ymd_opt(1970, 1, 1).unwrap() + Days::new(n)
}
fn number(d: Day) -> i64 {
    (d - day(0)).num_days()
}
fn run(input: Input) -> Value {
    let mut f = Filter::new(input.metric);
    f.all = input.all;
    f.growth = input.growth;
    f.period = input.period;
    let mut observations = Vec::new();
    for entry in input.entries {
        let mut series = Series::new();
        for (n, value) in entry.points {
            let monthly = entry.monthly.iter().find(|(d, _)| *d == n).map(|(_, m)| *m);
            merge_day(&mut series, day(n), Sample(value, monthly));
        }
        observations.push((entry.id, series));
    }
    let t = Timeline::from_series(observations.iter().map(|(id, s)| (id.as_str(), s)), &f);
    let render = |f: &Filter| -> Value {
        let rows = t
            .rows(f)
            .into_iter()
            .map(|r| {
                json!([
                    r.id,
                    r.rank,
                    r.total,
                    r.change,
                    r.score,
                    r.movement,
                    r.pending,
                    (r.ratio * 10000.).round() as i32
                ])
            })
            .collect::<Vec<_>>();
        json!([t.current(f).map(number), rows])
    };
    let mut manual = vec![];
    for d in &t.days {
        f.cursor = Some(*d);
        manual.push(render(&f));
    }
    f.reset();
    let mut automatic = vec![];
    t.toggle(&mut f);
    if f.playing {
        for _ in 0..=31 {
            automatic.push(render(&f));
            if !f.playing {
                break;
            }
            t.advance(&mut f);
        }
        assert!(!f.playing);
    }
    let plots = observations
        .iter()
        .map(|(_, series)| {
            let end = day(input.plot_end.unwrap_or(20071));
            let trend = rank::trend(series, end, input.all, true, None);
            trend
                .points
                .iter()
                .map(|p| [number(p.date), p.value, p.delta])
                .collect::<Vec<_>>()
        })
        .collect::<Vec<_>>();
    json!({
        "manual": manual, "automatic":automatic, "plots": plots,
        "plan": t.frames.into_iter().map(number).collect::<Vec<_>>(),
    })
}
#[derive(Deserialize)]
struct Fixtures {
    cases: Vec<Input>,
    clock: i64,
    streams: Vec<Value>,
    artist: Artist,
    audience: String,
    pages: Vec<String>,
    credits: Vec<(Option<bool>, String, String)>,
}

fn main() {
    let input: Fixtures = serde_json::from_reader(std::io::stdin().lock()).unwrap();
    let cache =
        [1800, 300, 600].map(|ttl| [-1, 0, 1].map(|delta| fresh(10000, 10000 + ttl + delta, ttl)));
    let end = today(input.clock);
    let start = input.clock - 30 * DAY;
    let history = Activity {
        at: input.clock,
        from: start,
        complete: true,
        events: dex::streams(&input.streams, input.clock, start),
    };
    let streams = [7, 30].map(|days| rank::aggregate(&history, days));
    let singer = &input.artist;
    let audience = history::audience(&input.audience, std::slice::from_ref(singer), end).unwrap();
    let listeners: Vec<_> = audience[&singer.id][&Metric::Listeners]
        .iter()
        .map(|(d, s)| [number(*d), s.0])
        .collect();
    let tracks = input
        .pages
        .iter()
        .enumerate()
        .flat_map(|(i, s)| {
            chart::song_page(s, singer, (i + 1) as u32, end)
                .unwrap()
                .tracks
        })
        .collect();
    let catalogue = chart::finish(tracks).unwrap();
    let categories: Vec<_> = input
        .credits
        .iter()
        .map(|(mv, title, who)| dex::classify(*mv, title, who, &[&singer.name, &singer.alias]))
        .collect();
    println!(
        "{}",
        json!({
            "cache":cache,"ranks":input.cases.into_iter().map(run).collect::<Vec<_>>(),
            "streams":streams, "listeners":listeners, "originals":[catalogue.originals,catalogue.total], "categories":categories
        })
    );
}
