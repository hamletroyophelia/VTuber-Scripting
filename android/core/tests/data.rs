//! All input in this file is invented test data. Public integration runs separately.
use serde_json::json;
use std::{collections::HashSet, sync::Mutex};
use vtuber::{
    artwork,
    model::*,
    rank::{self, Filter, Timeline},
    sources::{chart, dex, history, holo, transport::*, Problem, Result},
    sync::{Update, Work},
};

const ID: &str = "UCaaaaaaaaaaaaaaaaaaaaaa";
const VID: &str = "abcdefghijk";
const NOW: i64 = 1_736_899_200; // 2025-01-15 00:00 UTC

fn artist() -> Artist {
    Artist {
        id: ID.into(),
        name: "テスト【公式】 / Test Artist".into(),
        alias: "Artist Test".into(),
        spotify: "a".repeat(22),
        chart: "test-artist".into(),
        official: "test-artist".into(),
        ..Artist::default()
    }
}

#[test]
fn roster_links_are_unique_and_valid() {
    let all = bundled();
    assert_eq!(all.len(), 76);
    let mut ids = HashSet::new();
    let mut spotify = HashSet::new();
    for a in all {
        assert!(a.valid() && ids.insert(a.id));
        assert!(a.spotify.is_empty() || spotify.insert(a.spotify));
        assert!(a.avatar.is_empty() || artwork::allowed(&a.avatar));
    }
}

#[test]
fn search_handles_width_and_punctuation() {
    let mut a = artist();
    a.id = "UC5CwaMl1eIgY8h02uZw7u8A".into();
    assert!(a.matches(&norm("ＴＥＳＴ・ＡｒｔＩＳＴ")));
    assert!(a.matches(&norm("UC5CwaMl")));
    assert!(!a.matches("unknown"));
}

#[test]
fn observation_dates_are_canonical_utc_and_bounded() {
    let end = today(NOW);
    assert_eq!(end.to_string(), "2025-01-15");
    assert_eq!(today(NOW - 1), end.pred_opt().unwrap());
    for raw in [
        "2025-01-16",
        "2025-1-02",
        "2024-02-30",
        "2023-02-29",
        "2024-13-01",
        "2025-01-15T00:00:00Z",
    ] {
        assert!(parse_day(raw, end).is_none());
    }
    assert!(parse_day("2024-02-29", end).is_some());
}

fn overview(total: &str, delta: &str) -> String {
    format!(
        r#"<link rel="canonical" href="https://digitalcreators.jp/channel/{ID}/"><table class="static-data-table">
    <tr><td>登録者数</td><td>10</td></tr><tr><td>　30日増減</td><td>0</td></tr>
    <tr><td>再生数</td><td>{total}</td></tr><tr><td>30日増減</td><td>{delta}</td></tr>
    </table><script>var D=["2025/01/08","2025/01/15"];var U=[null,10];var V=[1200,1000];</script>"#
    )
}

#[test]
fn daily_keeps_verified_report_distinct_from_newer_snapshot() {
    let end = today(NOW);
    let mut data = history::daily(&overview("1,000", "−55"), ID, end).unwrap();
    assert_eq!(data[&Metric::Subs].len(), 1);
    assert_eq!(data[&Metric::Subs][&end].1, Some((10, 0)));
    let s = data.get_mut(&Metric::Views).unwrap();
    merge_day(s, end, Sample(1010, None));
    assert_eq!(s[&end].change(s, end, 7), Some(-190));
    assert_eq!(s[&end].change(s, end, 30), Some(-55));
    assert_eq!(s[&end].1, Some((1000, -55)));
    assert_eq!(s.len(), 2);
    merge_day(s, end, Sample(-80, None));
    assert_eq!(s[&end].0, 1010);
}

#[test]
fn reject_wrong_channel_bad_totals_and_misaligned_dates() {
    let end = today(NOW);
    for body in [
        overview("1,001", "10"),
        overview("1,000", "—"),
        overview("1,000", "1,002"),
        overview("1,00,0", "2"),
    ] {
        let data = history::daily(&body, ID, end).unwrap();
        assert!(data[&Metric::Views][&end].1.is_none());
    }
    assert_eq!(
        history::daily(&overview("1000", "10"), &ID.replace('a', "b"), end),
        Err(Problem::Format)
    );
    assert_eq!(
        history::daily(
            &overview("1000", "10").replace("[null,10]", "[10]"),
            ID,
            end
        ),
        Err(Problem::Format)
    );
    assert_eq!(
        history::daily(
            &overview("1000", "10").replace("var D=", "var D=[];var D="),
            ID,
            end
        ),
        Err(Problem::Format)
    );
}

#[test]
fn audience_matches_by_id_and_retains_zero_and_missing_as_distinct() {
    let a = artist();
    let payload = json!([
    {"id":"x".repeat(22),"name":a.name,"stats":{"2025-01-15":{"monthlyListeners":10000}}},
    {"id":a.spotify,"stats":{
        "2025-01-13":{"monthlyListeners":0,"followers":4},
        "2025-01-14":{"monthlyListeners":5,"followers":-1},
        "2025-01-15":{"monthlyListeners":7},
        "2025-01-16":{"monthlyListeners":20},
        "2024-02-31":{"monthlyListeners":10},
        "2024-02-28":{"monthlyListeners":3.2},
        "2024-02-27":{"monthlyListeners":9007199254740992_i64}
    }}]);
    let data = history::audience(&payload.to_string(), &[a], today(NOW)).unwrap();
    assert_eq!(data[ID][&Metric::Listeners].len(), 3);
    assert_eq!(data[ID][&Metric::Listeners][&today(NOW)].0, 7);
    assert_eq!(data[ID][&Metric::Followers].len(), 1);
    assert!(history::audience("[]", &[], today(NOW)).is_err());
}

#[test]
fn no_growth_without_an_exact_baseline() {
    let mut f = Filter::new(Metric::Views);
    f.growth = true;
    let data = Series::from([
        (today(NOW - 6 * DAY), Sample(29, None)),
        (today(NOW), Sample(8, None)),
    ]);
    assert!(Timeline::from_series([("a", &data)], &f).days.is_empty());
    f.growth = false;
    let t = Timeline::from_series([("a", &data)], &f);
    assert_eq!(t.rows(&f)[0].change, None);
    t.step(&mut f, -120);
    assert_eq!(t.current(&f), Some(today(NOW - 6 * DAY)));
    t.step(&mut f, 500);
    assert_eq!(t.current(&f), Some(today(NOW)));
}

#[test]
fn gap_geometry_and_negative_delta_have_real_dates() {
    let end = today(NOW);
    let data = Series::from([
        (today(NOW - 30 * DAY), Sample(100, None)),
        (today(NOW - DAY), Sample(110, None)),
        (end, Sample(90, None)),
    ]);
    let t = rank::trend(&data, end, false, true, Some(end));
    assert_eq!((t.min, t.max, t.index), (-10, 10, 2));
    assert_eq!(t.zero, Some(0.5));
    assert!(t.points[1].gap && !t.points[2].gap);
    assert!(t.points[1].x > 0.96);
    assert_eq!(t.nearest(0.99), Some(end));
    assert_eq!(t.nearest(f32::NAN), None);
    assert!(rank::trend(&Series::new(), end, false, false, None)
        .points
        .is_empty());
    let one = rank::trend(
        &Series::from([(end, Sample(0, None))]),
        end,
        true,
        true,
        None,
    );
    assert_eq!((one.points[0].x, one.points[0].y), (0.5, 0.5));
}

#[test]
fn staggered_originals_do_not_forge_a_daily_snapshot() {
    let a = Series::from([(today(NOW), Sample(15, None))]);
    let b = Series::from([
        (today(NOW - DAY), Sample(35, None)),
        (today(NOW - 30 * DAY), Sample(9, None)),
    ]);
    let mut f = Filter::new(Metric::Originals);
    let t = Timeline::from_series([("a", &a), ("b", &b)], &f);
    assert!(t.rows(&f)[0].pending);
    assert_eq!(t.rows(&f)[0].change, None);
    assert!(!b.contains_key(&today(NOW)));
    f.growth = true;
    assert!(Timeline::from_series([("a", &a), ("b", &b)], &f)
        .days
        .is_empty());
}

#[test]
fn source_whitelist_and_retry_rules() {
    for bad in [
        "http://holodex.net/api/v2/videos",
        "https://holodex.net@other.example/api/v2/videos",
        "https://holodex.net/api/v2/videos/../auth",
        "https://holodex.net/api/v2/videos#redirect",
        "https://holodex.net/api/v2/login",
        "https://holodex.net/api/v2/videos%2E",
        AUDIENCE,
        CHART,
    ] {
        assert!(!permitted(bad, true));
    }
    assert!(permitted(&format!("{DEX}videos?offset=0"), true));
    assert!(!permitted(&format!("{DEX}videos"), false));
    assert!(!valid_key("abc\r\ninvalid"));
    assert!(permitted(&format!("{CHANNEL_ROOT}{ID}/"), false));
    assert!(!permitted(&format!("{CHANNEL_ROOT}not-a-channel/"), false));
    assert!(artwork::allowed(&format!(
        "https://i.ytimg.com/vi/{VID}/mqdefault.jpg"
    )));
    assert!(!artwork::allowed(
        "https://i.ytimg.com/vi/abcdefghijk/mqdefault.jpg?x=1"
    ));
    assert!(!artwork::allowed(
        "https://hololive.hololivepro.com/wp-content/uploads/../bad.png"
    ));
    assert!(!artwork::allowed(
        "https://www.youtube.com/watch?v=abcdefghijk"
    ));
    assert_eq!(retry_seconds(Some("120"), NOW), 120);
    assert_eq!(
        retry_seconds(Some("Wed, 15 Jan 2025 00:01:30 GMT"), NOW),
        90
    );
    assert_eq!(retry_seconds(None, NOW), 60);
}

#[test]
fn classify_music_without_guessing_unassigned_tracks() {
    let names = ["Test Artist Ch. / テスト", "Test Artist / テスト"];
    // Scripting consumes the space following "Ch." before it splits on " / ".
    assert_eq!(
        dex::classify(Some(true), "Example", "テスト", &names[..1]),
        Kind::Cover
    );
    for (mode, title, credit, result) in [
        (Some(true), "Example", "Test Artist", Kind::Original),
        (Some(true), "Example", "テスト", Kind::Original),
        (Some(true), "Example", "Someone Else", Kind::Cover),
        (Some(true), "歌ってみた", "Test Artist", Kind::Cover),
        (Some(true), "Example", "A & B", Kind::Unknown),
        (Some(true), "Example", "Unknown", Kind::Unknown),
        (Some(false), "Cover", "Test Artist", Kind::Karaoke),
        (None, "Example", "Test Artist", Kind::Unknown),
    ] {
        assert_eq!(dex::classify(mode, title, credit, &names), result);
    }
}

#[test]
fn reject_misrouted_and_unavailable_performances() {
    let a = artist();
    let mut row = json!({"channel_id":ID,"status":"ok","video_id":VID,"name":"Demo","start":7,"end":25,"is_mv":false});
    let t = dex::song(&row, &a, today(NOW)).unwrap();
    assert_eq!(t.key(), (VID, 7));
    row["channel"] = json!({"id":"else"});
    assert!(dex::song(&row, &a, today(NOW)).is_none());
    row["channel"] = json!({"id":ID});
    row["status"] = json!("deleted");
    assert!(dex::song(&row, &a, today(NOW)).is_none());
    row["status"] = json!("ok");
    row["start"] = json!(-9);
    assert!(dex::song(&row, &a, today(NOW)).is_none());
}

#[test]
fn pagination_counts_raw_rows_with_an_inexact_total() {
    let hits = json!({"responses":[{"hits":{"total":{"value":1,"relation":"gte"},"hits":[{"_source":{"id":1}},{"_source":{"id":1}}]}}]});
    let page = dex::page(&hits.to_string(), 40).unwrap();
    assert!(page.more);
    assert_eq!((page.next, page.rows.len()), (42, 2));
    assert!(dex::page(r#"{"total":4,"items":[]}"#, 3).is_err());
    assert!(!dex::page(r#"{"total":4,"items":[]}"#, 4).unwrap().more);
    assert!(dex::page("[null]", 0).is_err());
    assert!(!dex::page("[]", 42).unwrap().more);
}

#[test]
fn stream_timezones_and_duration_lower_bound() {
    let record = |id: &str, date: &str, duration: u32| json!({"id":id,"channel":{"id":ID},"duration":duration,"type":"stream","status":"past","live_info":{"start_actual":date}});
    let v = record(VID, "2025-01-08T09:00:00+09:00", 90);
    let rows = [
        v.clone(),
        v,
        record("abc_defghij", "2025-01-14T18:00:00-05:00", 0),
        record("12345678901", "2025-01-15T01:00:00Z", 999),
        record("12345678902", "2025-01-07T23:59:59Z", 20),
    ];
    let h = Activity {
        at: NOW,
        from: NOW - 30 * DAY,
        complete: true,
        events: dex::streams(&rows, NOW, NOW - 30 * DAY),
    };
    assert_eq!(h.events.len(), 3);
    assert_eq!(rank::aggregate(&h, 7)[ID], (2, Some(90), 1));
    assert_eq!(rank::aggregate(&h, 30)[ID], (3, Some(110), 1));
    assert_eq!(rank::aggregate(&h, 1)[ID], (1, None, 1));
}

#[test]
fn live_schedule_uses_offsets_and_hides_past_upcoming_items() {
    let event = |id: &str, sec: &str, attr: &str| {
        format!(
            r#"<a href="https://www.youtube.com/watch?v={id}" {attr}><span data-start-time="2025-01-15T09:00:{sec}+09:00"></span><div class="name">Test</div></a>"#
        )
    };
    let body = event("12345678901", "45", "")
        + &event(VID, "00", r#"style="border:2px red solid""#)
        + &event("12345678901", "45", "")
        + &event("12345678902", "00", "");
    let events = holo::schedule(&body, NOW).unwrap();
    assert_eq!(events.len(), 2);
    assert!(events[0].live);
    assert_eq!(events[1].start, NOW + 45);
    assert!(holo::schedule("invalid", NOW).is_err());
}

#[test]
fn directory_match_is_unique_across_normalized_aliases() {
    let mut d=chart::directory(r#"<link rel="canonical" href="https://vtuber.lunaety.com/v/"><a href="/v/test-artist/">テスト</a><a href="/v/x/songs/">wrong</a>"#).unwrap();
    assert_eq!(chart::unique(&d, &artist()).as_deref(), Some("test-artist"));
    d.insert("different".into(), "Test Artist".into());
    assert!(chart::unique(&d, &artist()).is_none());
    assert!(chart::directory("<body></body>").is_err());
}

struct CatalogueSource {
    repeat: bool,
    calls: Mutex<Vec<String>>,
}
impl Transport for CatalogueSource {
    fn request(&self, uri: &str, key: Option<&str>, body: Option<&str>) -> Result<String> {
        assert!(key.is_none() && body.is_none());
        self.calls.lock().unwrap().push(uri.to_owned());
        let first = uri.ends_with("/test-artist/");
        let link = format!(r#"<link rel="canonical" href="{uri}">"#);
        if first {
            return Ok(format!(
                r#"{link}<a href="https://www.youtube.com/channel/{ID}">Artist</a><a href="/v/test-artist/songs/">All</a>"#
            ));
        }
        let next = uri.ends_with("/songs/") || self.repeat;
        let video = if next { VID } else { "12345678901" };
        let page = if uri.ends_with("/songs/") {
            r#"<a href="/v/test-artist/songs/2/">More</a>"#
        } else {
            ""
        };
        Ok(format!(
            r#"{link}<article data-kind="original"><a href="/mv/{video}/">Title</a>2025年1月1日</article>{page}<script>{{"id":"{video}","initial":12}}</script>"#
        ))
    }
}

#[test]
fn chart_pagination_cross_checks_identity_and_refuses_partial_sums() {
    let source = CatalogueSource {
        repeat: false,
        calls: Mutex::default(),
    };
    let catalogue = read_songs(&source, &artist(), today(NOW), &|| true).unwrap();
    assert_eq!(catalogue.total, Some(24));
    assert_eq!(source.calls.lock().unwrap().len(), 3);
    let mut wrong = artist();
    wrong.id = wrong.id.replace('a', "b");
    assert!(matches!(
        read_songs(&source, &wrong, today(NOW), &|| true),
        Err(Problem::Format)
    ));
    assert!(matches!(
        read_songs(&source, &artist(), today(NOW), &|| false),
        Err(Problem::Partial)
    ));
    let repeated = CatalogueSource {
        repeat: true,
        calls: Mutex::default(),
    };
    assert!(matches!(
        read_songs(&repeated, &artist(), today(NOW), &|| true),
        Err(Problem::Partial)
    ));
}

#[test]
fn chart_duplicate_video_and_ambiguous_credits() {
    let t = Track {
        video: VID.into(),
        title: "Sample".into(),
        kind: Kind::Original,
        views: Some(35),
        ..Default::default()
    };
    let mut other = t.clone();
    other.video = "12345678901".into();
    other.views = None;
    assert_eq!(
        chart::finish(vec![t.clone(), t.clone()]).unwrap().total,
        Some(35)
    );
    assert_eq!(chart::finish(vec![t.clone(), other]).unwrap().total, None);
    let mut duplicate = t.clone();
    duplicate.views = Some(36);
    assert_eq!(
        chart::finish(vec![t.clone(), duplicate.clone()])
            .unwrap()
            .total,
        Some(36)
    );
    duplicate.kind = Kind::Cover;
    assert!(chart::finish(vec![t, duplicate]).is_err());
}

#[test]
fn timestamp_must_fit_the_android_wire_format() {
    let mut t = Track {
        video: VID.into(),
        title: "Test".into(),
        ..Default::default()
    };
    t.start = i32::MAX as u32;
    assert!(t.valid());
    t.end = Some(t.start + 1);
    assert!(!t.valid());
    t.start += 1;
    t.end = None;
    assert!(!t.valid());
}

#[test]
fn paginated_repeated_page_is_incomplete() {
    struct Repeat;
    impl Transport for Repeat {
        fn request(&self, uri: &str, key: Option<&str>, _: Option<&str>) -> Result<String> {
            assert!(uri.starts_with(DEX) && key.is_some());
            Ok(json!({"total":3,"items":[{"name":"Artist","id":ID}]}).to_string())
        }
    }
    assert!(
        matches!(Work::Directory.execute(&Repeat,1,"unit",NOW,&||true),Ok(Update::Directory(list,true)) if list.len()==1)
    );
    assert!(matches!(
        Work::Directory.execute(&Repeat, 1, "", NOW, &|| true),
        Err(Problem::NoKey)
    ));
}
