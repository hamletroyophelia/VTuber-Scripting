# Android 0.1.1-preview · 覆盖升级实拍

2026-12-26，Android SDK 官方模拟器。Android 8.0，x86_64，480 × 960 像素，240 dpi，宽 320 dp。在同一台设备上安装 GitHub 发布的 0.1.0-preview 后直接覆盖安装 0.1.1-preview。两次都从桌面入口启动，安装文件与对应的发布包逐字节一致。

模拟器上已有主机端 Rust 客户端从公开来源收集的真实历史记录。升级时没有清除数据或重新导入缓存。首发版截图的文件名以 `before` 开头，其余均来自 0.1.1-preview。所有图片为模拟器原始 PNG，点击缩略图可放大。安装包不含这些观测或媒体。

## 升级前后 / Before and after

| 对照项目 / Check | 0.1.0-preview | 0.1.1-preview |
|:---|:---:|:---:|
| Now 标题与 7 天变化<br>Heading and 7-day change | [<img src="before.png" width="220" alt="首发版 7 天变化的最后一个字换行">](before.png) | [<img src="subs.png" width="220" alt="升级后 Now 的 7 天变化说明保持完整">](subs.png) |
| Music 标题与 30 天变化<br>Heading and 30-day change | [<img src="before-music.png" width="220" alt="首发版 Music 标题截断，变化说明占两行">](before-music.png) | [<img src="music.png" width="220" alt="升级后显示完整 Music 标题和变化说明">](music.png) |
| 作品的播放次数<br>Song view counts | [<img src="before-songs.png" width="220" alt="首发版的万字被挤到下一行">](before-songs.png) | [<img src="songs.png" width="220" alt="升级后次数和单位在同一行">](songs.png) |
| 已关注的艺人与听众历史<br>Local favorite and listener history | [<img src="before-favorite.png" width="220" alt="升级前已关注星街すいせい">](before-favorite.png) | [<img src="trend.png" width="220" alt="升级后关注状态与 11 条听众记录保留">](trend.png) |

## 新版操作 / Updated app

| Now · 频道播放 | Now · 个人趋势 | Music · 每月听众 | Music · 个人趋势 |
|:---:|:---:|:---:|:---:|
| [<img src="now.png" width="190" alt="频道播放榜">](now.png) | [<img src="now-trend.png" width="190" alt="星街すいせい频道播放趋势">](now-trend.png) | [<img src="music.png" width="190" alt="每月听众榜">](music.png) | [<img src="trend.png" width="190" alt="星街すいせい每月听众趋势">](trend.png) |

| 作品与分类 | 官方播放入口 | 选曲栏 | 大字号 |
|:---:|:---:|:---:|:---:|
| [<img src="songs.png" width="190" alt="艺人歌曲与播放次数">](songs.png) | [<img src="options.png" width="190" alt="两种官方播放入口">](options.png) | [<img src="mini.png" width="190" alt="收起后的选曲栏">](mini.png) | [<img src="large.png" width="190" alt="放大字体后的回放与筛选">](large.png) |

[Now 频道播放曲线](now-plot.png)与 [Music 听众曲线](music-plot.png)均为星街すいせい的详情页向上滚动后的实拍。前者有 30 条频道播放记录，后者有 11 条听众记录。两个来源最新观测日期分别是 12 月 25 日和 12 月 24 日。榜单的变化周期和趋势图的比较日期分别显示在页面上。

放大到 1.6 倍系统字号后，回放操作在日期下方，[滚动后的榜单行](large-list.png)在艺人名下方显示数值。点击「だって僕は」进入播放选项，再收起到选曲栏。播放由官方服务处理。本次没有播放或下载媒体。

## English

These are unedited captures from one Android 8.0 x86_64 emulator at 320 dp (480 × 960, 240 dpi). Files starting with `before` show the public 0.1.0-preview APK. All other images show 0.1.1-preview installed over it. The Rust client on the host had collected public observations for the test device. The update retained both the cached observations and the locally followed artist. No ranking snapshot or music is bundled.

The two trend charts report channel views and monthly listeners respectively. Their last observations differ by one day. The 1.6× font test covers replay controls, filters and two-line ranking rows. The song sheet and mini bar show a selected song and links to official players. No media was fetched or played.
