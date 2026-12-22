# VTuber Scripting

[中文](#安装--installation) · [English](README.en.md) · [Now 截图](#now-gallery) · [Music 截图](#music-gallery)

![Platform](https://img.shields.io/badge/platform-iOS%20%7C%20macOS-blue) ![TypeScript](https://img.shields.io/badge/TypeScript-Scripting-blue)

两款可独立安装的 [Scripting](https://scripting.fun/) 脚本，适用于 iOS 和 macOS。
Two independent scripts for following VTuber streams and discovering music on iOS and macOS.

**特别鸣谢 / Special thanks:** [Holodex](https://holodex.net/) · [HolodexNet/Holodex on GitHub](https://github.com/HolodexNet/Holodex) · [API 文档 / API docs](https://docs.holodex.net/)

感谢 Holodex 团队和社区提供的频道、直播与视频数据。本项目由个人维护，并非 Holodex 官方产品。
Thanks to the Holodex team and community for channel, stream and video data. These are independent projects, not official Holodex clients.

| [VTuber Now](scripts/vtuber-now/) | [VTuber Music](scripts/vtuber-music/) |
| :---: | :---: |
| 关注主播、查看预告、接收开播提醒 | 浏览新歌、艺人、榜单与音乐平台链接 |
| Follow creators, check schedules and set reminders | Discover releases, artists, charts and streaming links |
| [使用说明与截图 / Guide & gallery](scripts/vtuber-now/README.md) | [使用说明与截图 / Guide & gallery](scripts/vtuber-music/README.md) |

## 安装 / Installation

1. 安装 Scripting，下载本仓库的 [ZIP](https://github.com/hamletroyophelia/VTuber-Scripting/archive/refs/heads/main.zip) 并解压。
   Install Scripting, download the repository ZIP above and extract it.
2. 在 Scripting 中新建 `VTuber Now` 或 `VTuber Music` 项目，将对应 `scripts/vtuber-now` 或 `scripts/vtuber-music` 中的全部内容复制到该项目根目录，保留子目录结构。
   Create a project with the corresponding name in Scripting. Copy the contents of its folder into the project root, preserving subdirectories.
3. 运行 `index.tsx`。在脚本设置中配置自己的数据源，切勿在公开反馈中粘贴密钥。
   Run `index.tsx`. Configure your own data sources in the script. Keep keys out of public reports.

直播通知需允许系统通知；新预告与实际开播依赖日程刷新。音乐播放取决于来源及地区可用性。
Stream alerts require notification permission. New announcements and live status depend on refreshes. Music playback varies by source and region.

<a id="now-gallery"></a>
## VTuber Now 截图

Mac Scripting 最新脚本测试副本截图；部分使用缓存及示例数据，播放界面仅展示布局。

Screenshots from a test copy of the latest scripts in Mac Scripting. Some use cached or sample data; playback screens show layout only.

| 首页 | 正在直播 | 直播预告 |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-now/screenshots/0.jpg"><img src="scripts/vtuber-now/screenshots/0.jpg" width="256" alt="首页"></a> | <a href="scripts/vtuber-now/screenshots/1.jpg"><img src="scripts/vtuber-now/screenshots/1.jpg" width="256" alt="正在直播"></a> | <a href="scripts/vtuber-now/screenshots/2.jpg"><img src="scripts/vtuber-now/screenshots/2.jpg" width="256" alt="直播预告"></a> |

| 热门作品 | 直播回放 | 投稿视频 |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-now/screenshots/3.jpg"><img src="scripts/vtuber-now/screenshots/3.jpg" width="256" alt="热门作品"></a> | <a href="scripts/vtuber-now/screenshots/4.jpg"><img src="scripts/vtuber-now/screenshots/4.jpg" width="256" alt="直播回放"></a> | <a href="scripts/vtuber-now/screenshots/5.jpg"><img src="scripts/vtuber-now/screenshots/5.jpg" width="256" alt="投稿视频"></a> |

| 中文烤肉 | 搜索 | 直播详情 |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-now/screenshots/6.jpg"><img src="scripts/vtuber-now/screenshots/6.jpg" width="256" alt="中文烤肉"></a> | <a href="scripts/vtuber-now/screenshots/7.jpg"><img src="scripts/vtuber-now/screenshots/7.jpg" width="256" alt="搜索"></a> | <a href="scripts/vtuber-now/screenshots/8.jpg"><img src="scripts/vtuber-now/screenshots/8.jpg" width="256" alt="直播详情"></a> |

| 我的关注 | 成员名单 | 成员主页 |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-now/screenshots/9.jpg"><img src="scripts/vtuber-now/screenshots/9.jpg" width="256" alt="我的关注"></a> | <a href="scripts/vtuber-now/screenshots/10.jpg"><img src="scripts/vtuber-now/screenshots/10.jpg" width="256" alt="成员名单"></a> | <a href="scripts/vtuber-now/screenshots/11.jpg"><img src="scripts/vtuber-now/screenshots/11.jpg" width="256" alt="成员主页"></a> |

| 订阅总榜 | 个人趋势 | 视频播放榜 |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-now/screenshots/12.jpg"><img src="scripts/vtuber-now/screenshots/12.jpg" width="256" alt="订阅总榜"></a> | <a href="scripts/vtuber-now/screenshots/13.jpg"><img src="scripts/vtuber-now/screenshots/13.jpg" width="256" alt="个人趋势"></a> | <a href="scripts/vtuber-now/screenshots/14.jpg"><img src="scripts/vtuber-now/screenshots/14.jpg" width="256" alt="视频播放榜"></a> |

| 播放增量 | 直播场次 | 直播时长 |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-now/screenshots/15.jpg"><img src="scripts/vtuber-now/screenshots/15.jpg" width="256" alt="播放增量"></a> | <a href="scripts/vtuber-now/screenshots/16.jpg"><img src="scripts/vtuber-now/screenshots/16.jpg" width="256" alt="直播场次"></a> | <a href="scripts/vtuber-now/screenshots/17.jpg"><img src="scripts/vtuber-now/screenshots/17.jpg" width="256" alt="直播时长"></a> |

<a id="music-gallery"></a>
## VTuber Music 截图

Mac Scripting 最新脚本测试副本截图；部分使用缓存及示例数据，播放界面仅展示布局。

Screenshots from a test copy of the latest scripts in Mac Scripting. Some use cached or sample data; playback screens show layout only.

| 新发现 | 年度下载榜 | 发行详情 |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/0.jpg"><img src="scripts/vtuber-music/screenshots/0.jpg" width="256" alt="新发现"></a> | <a href="scripts/vtuber-music/screenshots/1.jpg"><img src="scripts/vtuber-music/screenshots/1.jpg" width="256" alt="年度下载榜"></a> | <a href="scripts/vtuber-music/screenshots/2.jpg"><img src="scripts/vtuber-music/screenshots/2.jpg" width="256" alt="发行详情"></a> |

| 艺人名单 | 艺人主页 | 关注者 |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/3.jpg"><img src="scripts/vtuber-music/screenshots/3.jpg" width="256" alt="艺人名单"></a> | <a href="scripts/vtuber-music/screenshots/4.jpg"><img src="scripts/vtuber-music/screenshots/4.jpg" width="256" alt="艺人主页"></a> | <a href="scripts/vtuber-music/screenshots/5.jpg"><img src="scripts/vtuber-music/screenshots/5.jpg" width="256" alt="关注者"></a> |

| 每月听众 | 个人趋势 | 听众增量 |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/6.jpg"><img src="scripts/vtuber-music/screenshots/6.jpg" width="256" alt="每月听众"></a> | <a href="scripts/vtuber-music/screenshots/7.jpg"><img src="scripts/vtuber-music/screenshots/7.jpg" width="256" alt="个人趋势"></a> | <a href="scripts/vtuber-music/screenshots/8.jpg"><img src="scripts/vtuber-music/screenshots/8.jpg" width="256" alt="听众增量"></a> |

| 原创曲播放 | 探索艺人 | 搜索结果 |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/9.jpg"><img src="scripts/vtuber-music/screenshots/9.jpg" width="256" alt="原创曲播放"></a> | <a href="scripts/vtuber-music/screenshots/10.jpg"><img src="scripts/vtuber-music/screenshots/10.jpg" width="256" alt="探索艺人"></a> | <a href="scripts/vtuber-music/screenshots/11.jpg"><img src="scripts/vtuber-music/screenshots/11.jpg" width="256" alt="搜索结果"></a> |

| 已收藏 | 浏览记录 | 我的音乐 |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/12.jpg"><img src="scripts/vtuber-music/screenshots/12.jpg" width="256" alt="已收藏"></a> | <a href="scripts/vtuber-music/screenshots/13.jpg"><img src="scripts/vtuber-music/screenshots/13.jpg" width="256" alt="浏览记录"></a> | <a href="scripts/vtuber-music/screenshots/14.jpg"><img src="scripts/vtuber-music/screenshots/14.jpg" width="256" alt="我的音乐"></a> |

| 歌单详情 | 播放器 | 即将播放 |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/15.jpg"><img src="scripts/vtuber-music/screenshots/15.jpg" width="256" alt="歌单详情"></a> | <a href="scripts/vtuber-music/screenshots/16.jpg"><img src="scripts/vtuber-music/screenshots/16.jpg" width="256" alt="播放器"></a> | <a href="scripts/vtuber-music/screenshots/17.jpg"><img src="scripts/vtuber-music/screenshots/17.jpg" width="256" alt="即将播放"></a> |

| 迷你播放器 | 播放队列 |
|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/18.jpg"><img src="scripts/vtuber-music/screenshots/18.jpg" width="256" alt="迷你播放器"></a> | <a href="scripts/vtuber-music/screenshots/19.jpg"><img src="scripts/vtuber-music/screenshots/19.jpg" width="256" alt="播放队列"></a> |
