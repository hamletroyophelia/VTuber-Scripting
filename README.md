# VTuber Scripting

[中文](#安装--installation) · [English](README.en.md)

![Platform](https://img.shields.io/badge/platform-iOS%20%7C%20macOS-blue) ![TypeScript](https://img.shields.io/badge/TypeScript-Scripting-blue)

两款可独立安装的 [Scripting](https://scripting.fun/) 脚本，适用于 iOS 和 macOS。
Two independent scripts for following VTuber streams and discovering music on iOS and macOS.

**特别鸣谢 / Special thanks:** [Holodex](https://holodex.net/) · [HolodexNet/Holodex on GitHub](https://github.com/HolodexNet/Holodex) · [API 文档 / API docs](https://docs.holodex.net/)

感谢 Holodex 团队和社区提供的频道、直播与视频数据。本项目由个人维护，并非 Holodex 官方产品。
Thanks to the Holodex team and community for channel, stream and video data. These are independent projects, not official Holodex clients.

| [VTuber Now](scripts/vtuber-now/) | [VTuber Music](scripts/vtuber-music/) |
| :---: | :---: |
| <img src="scripts/vtuber-now/screenshots/0.jpg" width="245" alt="直播首页 · Live feed"> | <img src="scripts/vtuber-music/screenshots/0.jpg" width="245" alt="音乐首页 · New releases"> |
| 关注主播、查看预告、接收开播提醒 | 浏览新歌、艺人、榜单与音乐平台链接 |
| Follow creators, check schedules and set reminders | Discover releases, artists, charts and streaming links |
| [使用说明与 5 张截图 / Guide & gallery](scripts/vtuber-now/README.md) | [使用说明与 6 张截图 / Guide & gallery](scripts/vtuber-music/README.md) |

## 安装 / Installation

1. 安装 Scripting，下载本仓库的 [ZIP](https://github.com/hamletroyophelia/VTuber-Scripting/archive/refs/heads/main.zip) 并解压。
   Install Scripting, download the repository ZIP above and extract it.
2. 在 Scripting 中新建 `VTuber Now` 或 `VTuber Music` 项目，将对应 `scripts/vtuber-now` 或 `scripts/vtuber-music` 中的全部内容复制到该项目根目录，保留子目录结构。
   Create a project with the corresponding name in Scripting. Copy the contents of its folder into the project root, preserving subdirectories.
3. 运行 `index.tsx`。在脚本设置中配置自己的数据源，切勿在公开反馈中粘贴密钥。
   Run `index.tsx`. Configure your own data sources in the script. Keep keys out of public reports.

直播通知需允许系统通知；新预告与实际开播依赖日程刷新。音乐播放取决于来源及地区可用性。
Stream alerts require notification permission. New announcements and live status depend on refreshes. Music playback varies by source and region.
