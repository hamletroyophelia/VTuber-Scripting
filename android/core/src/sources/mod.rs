//! Public metadata only. No media requests, cookies, login flows or HTML execution.
pub mod chart;
pub mod dex;
pub mod history;
pub mod holo;
pub mod transport;

use crate::model::MAX_COUNT;
use scraper::{ElementRef, Selector};
use serde_json::Value;

#[derive(Debug, Clone, PartialEq, Eq)]
pub enum Problem {
    Offline,
    Format,
    Refused,
    Http(u16),
    Limited(i64),
    TooLarge,
    Partial,
    Storage,
    NoKey,
}
pub type Result<T> = std::result::Result<T, Problem>;
impl Problem {
    pub fn message(&self) -> String {
        match self {
            Self::Offline => "无法连接数据源，请检查网络".into(),
            Self::Format => "数据格式有变，未更新不完整的记录".into(),
            Self::Refused => "数据源拒绝访问，请检查权限或连接设置".into(),
            Self::Http(n) => format!("数据源暂不可用（HTTP {n}）"),
            Self::Limited(sec) => format!("请求受限，约 {sec} 秒后可重试"),
            Self::TooLarge => "响应超出大小限制".into(),
            Self::Partial => "分页未完整返回，暂时保留上次记录".into(),
            Self::Storage => "本地记录读写失败".into(),
            Self::NoKey => "连接 Holodex 后可查看此内容".into(),
        }
    }
}
fn css(v: &str) -> Selector {
    Selector::parse(v).expect("fixed CSS selector")
}
fn text(node: ElementRef<'_>) -> String {
    node.text()
        .collect::<String>()
        .split_whitespace()
        .collect::<Vec<_>>()
        .join(" ")
}
fn count(v: &Value) -> Option<i64> {
    v.as_i64()
        .or_else(|| {
            v.as_str()
                .filter(|s| s.bytes().all(|b| b.is_ascii_digit()))?
                .parse()
                .ok()
        })
        .filter(|n| (0..=MAX_COUNT).contains(n))
}
fn json(body: &str) -> Result<Value> {
    serde_json::from_str(body).map_err(|_| Problem::Format)
}
