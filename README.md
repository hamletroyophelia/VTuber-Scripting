# VTuber Scripting

[English](README.en.md) · [安装](#install) · [Now](#now-gallery) · [Music](#music-gallery) · [项目与组件](#credits)

[![Scripting](https://img.shields.io/badge/Scripting-iOS%20%C2%B7%20iPadOS%20%C2%B7%20macOS-1677D2)](https://scripting.fun/) ![TypeScript](https://img.shields.io/badge/TypeScript-TSX-3178C6) [![Holodex](https://img.shields.io/badge/Holodex-API%20v2-075985)](https://docs.holodex.net/)

<a id="install"></a>
## 安装

1. 安装 [Scripting](https://scripting.fun/)，下载并解压[仓库 ZIP](https://github.com/hamletroyophelia/VTuber-Scripting/archive/refs/heads/main.zip)。
2. 按下表新建同名项目，将对应目录里的全部文件和子目录复制到项目根目录。
3. 运行 `index.tsx`，按提示配置数据源。请勿公开个人密钥。

| 脚本与指南 | 目录 | 功能 |
|---|---|---|
| [VTuber Now](scripts/vtuber-now/README.md) | `scripts/vtuber-now` | 直播、预告、开播提醒、切片 |
| [VTuber Music](scripts/vtuber-music/README.md) | `scripts/vtuber-music` | 歌回、MV、歌单、艺人排行 |

开播提醒需要通知权限，新场次依赖系统刷新。受 [Google 播放政策](https://developers.google.com/youtube/terms/developer-policies#i.-additional-prohibitions)限制，YouTube 内嵌播放仅支持前台。

## 字体与应援色

对比图左侧是原字体，右侧是新版圆体。成员名的渐变取自各自的应援色。

<p align="center">
  <a href="docs/typography/comparison.jpg"><img src="docs/typography/comparison.jpg" alt="浅色与深色字体对比" width="380"></a>
  <a href="docs/typography/now-members.jpg"><img src="docs/typography/now-members.jpg" alt="VTuber Now 成员列表" width="202"></a>
  <a href="docs/typography/music-player.jpg"><img src="docs/typography/music-player.jpg" alt="VTuber Music 播放页" width="186"></a>
</p>

以上为 Scripting Mac 版样张和应用内预览，使用示例数据。播放器仅展示布局。

## Mac 双栏布局

窗口宽度达到 800 点时，左侧显示导航，右侧显示内容。按 ⌘1–3 切换 Now 的主页、关注和成员，按 ⌘1–4 切换 Music 的主页、艺人、资料库和搜索。缩窄窗口会自动切回底栏。

以下为 Scripting Mac 版的成员页与新发现页，使用示例数据。

[![VTuber Now](docs/mac/now.jpg)](docs/mac/now.jpg)
[![VTuber Music](docs/mac/music.jpg)](docs/mac/music.jpg)

## 桌面小组件

Now 优先展示成员头像，Music 优先展示歌曲封面。小组件先读本地缩略图，缺图时通过 [Scripting UIImage](https://scriptingapp.github.io/guide/Utilities/UIImage) 获取并缓存。下图为 Mac 版 Scripting 使用示例数据的布局预览。

<p align="center">
  <a href="docs/widgets/now.jpg"><img src="docs/widgets/now.jpg" alt="VTuber Now" width="46%"></a>
  <a href="docs/widgets/music.jpg"><img src="docs/widgets/music.jpg" alt="VTuber Music" width="46%"></a>
</p>

<a id="now-gallery"></a>
## VTuber Now 截图

截图来自 Mac 预览，部分使用示例数据，播放器仅展示布局。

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

<a id="credits"></a>
## 项目与组件

频道、直播和视频数据来自 [Holodex](https://holodex.net/) · [HolodexNet/Holodex](https://github.com/HolodexNet/Holodex) · [API 条款与免责声明](https://docs.holodex.net/)。本项目由个人独立维护。

音乐数据结构参考 [HolodexNet/Musicdex](https://github.com/HolodexNet/Musicdex) ([Apache 2.0](https://github.com/HolodexNet/Musicdex/blob/dev/LICENSE))。成员配色参考 [risbi0 / Hololive](https://github.com/risbi0/Hololive-Production-Livestream-Activity-Statistics/blob/main/data/details.csv) · [Nijisanji Wiki](https://wikiwiki.jp/nijisanji/カラーコードまとめ)。

交互与缓存设计参考下列项目，播放器用 Scripting TSX 实现。

| 适用脚本 | 参考项目 | 组件 | 用途 | 许可 |
|---|---|---|---|---|
| Now · Music | [emoonadev/Spool](https://github.com/emoonadev/Spool) | [`ArtworkCache`](https://github.com/emoonadev/Spool/blob/develop/Sources/Core/ArtworkCache.swift) | 封面内存缓存与磁盘复用 | [MIT](THIRD_PARTY_NOTICES.md#emoonadev) |
| Music | [barisozgenn/YoutubeMusicClone-SwiftUI-UIKit](https://github.com/barisozgenn/YoutubeMusicClone-SwiftUI-UIKit) | [`MusicBottomSheetController`](https://github.com/barisozgenn/YoutubeMusicClone-SwiftUI-UIKit/blob/e3f217ff4b6d78325a037026704c63e34d42e6a1/YoutubeMusicCloneUIKit/YoutubeMusicCloneUIKit/Controllers/Music/MusicBottomSheetController.swift) | 底部播放器与进度条 | 未找到许可文件 |
| Music | [f728743/AppleMusicStylePlayer](https://github.com/f728743/AppleMusicStylePlayer) | [`ExpandableNowPlaying`](https://github.com/f728743/AppleMusicStylePlayer/blob/a0b5631417dec05d092c3c61df4679ed361743bf/AppleMusicStylePlayer/NowPlaying/ExpandableNowPlaying.swift) | 封面缩放、拖动进度与松手吸附 | [MIT](THIRD_PARTY_NOTICES.md#f728743) |
| Music | [alecdoconnor/Apple-Music-Replica](https://github.com/alecdoconnor/Apple-Music-Replica) | [`ContainerViewController`](https://github.com/alecdoconnor/Apple-Music-Replica/blob/0227bf0cb27fcbf039ebaa5b6d1817b0c4987f16/AppleMusicDemo/ContainerViewController.swift) | 迷你播放器与全屏之间的拖动 | 未找到许可文件 |
| Now | [SwiftLogic/YoutubeVideoPlayer](https://github.com/SwiftLogic/YoutubeVideoPlayer) | [`VideoPlayerView`](https://github.com/SwiftLogic/YoutubeVideoPlayer/blob/b39f838e8ecdc2591fd4c64776140a104a4cdf13/YoutubeVideoPlayer/YoutubeVideoPlayer/HomeScreen/Views/VideoPlayerView.swift) | 视频窗口缩放与停靠 | [MIT](THIRD_PARTY_NOTICES.md#swiftlogic) |
| Now | [agisrh/youtube-clone-swiftui](https://github.com/agisrh/youtube-clone-swiftui) | [`HomeView`](https://github.com/agisrh/youtube-clone-swiftui/blob/2a91c7de0d4c7104ce8564da94c13abc42c47986/youtube/Views/HomeView.swift) | 视频列表与缩略图布局 | [MIT](THIRD_PARTY_NOTICES.md#agisrh) |

底栏用 Scripting 玻璃材质和局部遮罩放大图标与文字。交互设计参考 [lirummirul/CustomTabBar](https://github.com/lirummirul/CustomTabBar) 和 [IchimTeodor/LiquidGlassTabBar](https://github.com/IchimTeodor/LiquidGlassTabBar)。未打包外部着色器。
