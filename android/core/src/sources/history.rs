use super::*;
use crate::model::*;
use regex::Regex;
use scraper::Html;
use std::collections::BTreeMap;
use std::sync::LazyLock;

pub type History = BTreeMap<Metric, Series>;
pub type Audience = BTreeMap<String, History>;

/// Never align two artists by list position. Spotify IDs are verified separately
/// from changing display names, and a missing follower count is not a zero.
pub fn audience(body: &str, artists: &[Artist], end: Day) -> Result<Audience> {
    let data = json(body)?;
    let entries = data.as_array().ok_or(Problem::Format)?;
    let ids: BTreeMap<_, _> = artists
        .iter()
        .filter(|a| spotify_id(&a.spotify))
        .map(|a| (&a.spotify[..], &a.id[..]))
        .collect();
    let mut out = Audience::new();
    for row in entries {
        let Some(id) = row["id"].as_str().and_then(|id| ids.get(id)) else {
            continue;
        };
        let Some(stats) = row["stats"].as_object() else {
            continue;
        };
        for (k, v) in stats {
            let Some(day) = parse_day(k, end) else {
                continue;
            };
            for (m, key) in [
                (Metric::Listeners, "monthlyListeners"),
                (Metric::Followers, "followers"),
            ] {
                if let Some(n) = v[key].as_i64().filter(|v| (0..=MAX_COUNT).contains(v)) {
                    out.entry(id.to_string())
                        .or_default()
                        .entry(m)
                        .or_default()
                        .insert(day, Sample(n, None));
                }
            }
        }
    }
    if out.is_empty() {
        return Err(Problem::Format);
    }
    Ok(out)
}

static ARRAY: LazyLock<Regex> =
    LazyLock::new(|| Regex::new(r"var\s+([DUV])\s*=\s*(\[[^\]\r\n]*\])").unwrap());
static INTEGER: LazyLock<Regex> =
    LazyLock::new(|| Regex::new(r"^[+-]?(?:[0-9]+|[0-9]{1,3}(?:,[0-9]{3})+)$").unwrap());
fn integer(raw: &str) -> Option<i64> {
    let s = raw.trim().replace('−', "-");
    INTEGER
        .is_match(&s)
        .then(|| s.replace(',', "").parse().ok())
        .flatten()
}
/// DigitalCreators now publishes D/U/V on the channel overview. The /videos/
/// document can be well formed and still contain three *empty* arrays.
pub fn daily(body: &str, channel_id: &str, end: Day) -> Result<History> {
    if !channel(channel_id) {
        return Err(Problem::Format);
    }
    let html = Html::parse_document(body);
    if !html
        .select(&css("link[rel=canonical]"))
        .filter_map(|e| e.attr("href"))
        .any(|url| {
            ["ja/", ""].iter().any(|part| {
                let base = format!("https://digitalcreators.jp/channel/{part}{channel_id}/");
                url == base || url == format!("{base}videos/")
            })
        })
    {
        return Err(Problem::Format);
    }
    let mut data = BTreeMap::new();
    for m in ARRAY.captures_iter(body) {
        if m[2].len() > 10000 {
            return Err(Problem::Format);
        }
        let array: Vec<Value> = serde_json::from_str(&m[2]).map_err(|_| Problem::Format)?;
        if data.insert(m[1].to_owned(), array).is_some() {
            return Err(Problem::Format);
        }
    }
    let dates = data.get("D").ok_or(Problem::Format)?;
    if ["U", "V"]
        .iter()
        .any(|k| data.get(*k).map(Vec::len) != Some(dates.len()))
    {
        return Err(Problem::Format);
    }
    if dates.is_empty() {
        return Ok(History::new());
    }
    let mut out = History::new();
    let mut last = None;
    for (i, raw) in dates.iter().enumerate() {
        let date = raw
            .as_str()
            .and_then(|s| parse_day(&s.replace('/', "-"), end));
        if i + 1 == dates.len() {
            last = date
        }
        let Some(d) = date else { continue };
        for (key, metric) in [("U", Metric::Subs), ("V", Metric::Views)] {
            if let Some(n) = count(&data[key][i]) {
                out.entry(metric).or_default().insert(d, Sample(n, None));
            }
        }
    }
    if out.is_empty() {
        return Err(Problem::Format);
    }
    let cells = css("td");
    let rows: Vec<Vec<_>> = html
        .select(&css("table.static-data-table tr"))
        .map(|e| e.select(&cells).map(text).collect())
        .collect();
    if let Some(day) = last {
        for pair in rows.windows(2) {
            let [first, second] = pair else { continue };
            if first.len() < 2 || second.len() < 2 || second[0] != "30日増減" {
                continue;
            }
            let metric = match first[0].as_str() {
                "登録者数" => Metric::Subs,
                "再生数" => Metric::Views,
                _ => continue,
            };
            let Some(samples) = out.get_mut(&metric) else {
                continue;
            };
            if samples.keys().next_back() != Some(&day) {
                continue;
            }
            let Some(sample) = samples.get_mut(&day) else {
                continue;
            };
            if let (Some(total), Some(delta)) = (integer(&first[1]), integer(&second[1])) {
                if total == sample.0 && (-MAX_COUNT..=total).contains(&delta) {
                    sample.1 = Some((total, delta))
                }
            }
        }
    }
    Ok(out)
}
