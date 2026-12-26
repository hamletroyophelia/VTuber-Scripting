# Hololive 频道目录

`hololive.tsv` 是 Android 的身份索引。2026-12-26 核对了 76 个不同的 YouTube 频道、65 个 Chart Log 艺人标识和 73 个 Spotify ID。正在活动、毕业和共享频道的情况会变化。这个数字只代表本次匹配到的频道，不能当作在籍人数或某期的入榜人数。

| 字段 | 核对方式 |
|---|---|
| `channel` | [hololive 艺人页](https://hololive.hololivepro.com/en/talents/)的频道链接。若只指向团体主页，则核对该艺人在 [Chart Log](https://vtuber.lunaety.com/v/) 的独立频道链接。一个频道保留一行，FUWAMOCO 合并。 |
| `name`、`alias`、`official`、`avatar` | 官方名单的显示名、英文或日文别名、官方艺人页路径和公开头像相对路径。应用仅在需要时加载头像。 |
| `chart` | 与该频道关联的 [VTUBER CHART LOG](https://vtuber.lunaety.com/v/) 路径。加载详情时再次验证页面规范地址和频道 ID。 |
| `spotify`、`color` | [Hololive Spotify Stats](https://holo-spotify-stats.jirikunes.eu/) 中相应艺人的 Spotify ID 和六位十六进制配色。确认别名后保存 ID。运行时按 ID 对应历史，名称变化不会把不同艺人的数据拼在一起。 |

没有可靠对应项时保留空字段。文件不包含观测值、图片二进制、音视频或用户数据。更新时应核对艺人和频道的实际关系，并运行 `cargo test --locked --test data roster_links_are_unique_and_valid`。
