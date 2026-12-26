//! Optionally prepare public thumbnails for OFFLINE device tests. Requires
//! the real, dated output of public_cache. This directory is never packaged.
use std::{path::PathBuf, thread::sleep, time::Duration};
use vtuber::{artwork::image_file, cache::Store, model::*, sources::transport::Http};
fn main() {
    let root = PathBuf::from(
        std::env::args()
            .nth(1)
            .expect("public_cache output directory"),
    );
    let store = Store::open(&root, 0, chrono::Utc::now().timestamp());
    let client = Http::default();
    let mut urls: Vec<_> = store.artists.iter().map(|a| a.avatar.clone()).collect();
    for a in &store.artists {
        if matches!(
            a.official.as_str(),
            "hoshimachi-suisei"
                | "houshou-marine"
                | "mori-calliope"
                | "usada-pekora"
                | "sakuramiko"
                | "tokino-sora"
        ) {
            let p = &store.profiles[&a.id];
            for kind in [Kind::Original, Kind::Cover, Kind::Karaoke] {
                urls.extend(
                    p.songs
                        .iter()
                        .filter(|t| t.kind == kind)
                        .take(3)
                        .map(|t| format!("https://i.ytimg.com/vi/{}/mqdefault.jpg", t.video)),
                )
            }
        }
    }
    let mut cached = 0;
    for (i, uri) in urls.iter().enumerate() {
        if image_file(&client, &root, uri).is_ok() {
            cached += 1
        }
        if i % 10 == 0 {
            println!("{cached} of {} images cached", i + 1)
        }
        sleep(Duration::from_millis(750));
    }
    println!("{cached} / {} public images cached", urls.len())
}
