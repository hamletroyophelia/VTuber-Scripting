# VTuber Now & Music

[English](README.en.md) · [Android 下载](#android) · [Scripting 安装](#install) · [Android 实拍](#android-gallery) · [Now](#now-gallery) · [Music](#music-gallery) · [项目与组件](#credits)

在 **Now** 里回放频道排行，点开艺人查看某一天的变化。在 **Music** 里跟踪每月听众、原创曲播放，按原创、翻唱或歌回找作品。

[![Android](https://img.shields.io/badge/Android-8.0%2B-16794B)](https://github.com/hamletroyophelia/VTuber-Now-Music/releases/tag/android-v0.1.1-preview) [![Scripting](https://img.shields.io/badge/Scripting-iOS%20%C2%B7%20iPadOS%20%C2%B7%20macOS-1677D2)](https://scripting.fun/) [![Rust](https://img.shields.io/badge/Rust-Android%20core-8B452E)](android/core) ![TypeScript](https://img.shields.io/badge/TypeScript-TSX-3178C6) [![Holodex](https://img.shields.io/badge/Holodex-API%20v2-075985)](https://docs.holodex.net/)

| 功能 | iOS、iPadOS、macOS · Scripting | Android · Rust + Compose |
|---|---|---|
| 应用入口 | 分别安装 Now 和 Music | 同一个应用，四个主标签 |
| Now 排行与趋势 | 订阅、视频播放、7 天与 30 天增量、直播统计 | 同类频道指标和回放，直播统计需 Holodex |
| Music 排行与趋势 | 每月听众、原创曲累计播放、30 天增量 | 相同指标，另有独立的关注者曲线 |
| 艺人和作品 | 主页、发行、原创、翻唱、歌回、全部 | 跨榜查看趋势、分类、发行、关注和最近选曲 |
| 直播与播放 | 日程、回放、切片、前台播放器 | 日程、预告、底部选曲栏，交由官方应用或浏览器播放 |
| 系统集成 | 主屏幕组件、开播提醒和 Mac 菜单栏等，依平台而定 | 自适应导航、系统明暗色、Android 12 起动态配色。暂无小组件和通知 |

<a id="android"></a>
## Android 预览版

**[下载 APK · 0.1.1-preview](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Now-Music/refs/tags/android-v0.1.1-preview/android/distribution/VTuber-Now-Music-0.1.1-preview.apk)** · [SHA256SUMS](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Now-Music/refs/tags/android-v0.1.1-preview/android/distribution/SHA256SUMS) · [源码与更新记录](https://github.com/hamletroyophelia/VTuber-Now-Music/releases/tag/android-v0.1.1-preview)

0.1.1 改进了 320 dp 窄屏和大字号下的榜单，歌曲行会把播放次数和单位放在一起。[首发版 0.1.0](https://github.com/hamletroyophelia/VTuber-Now-Music/releases/tag/android-v0.1.0-preview) 用户可直接覆盖安装，无需先卸载。

[独立源码 ZIP](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Now-Music/refs/tags/android-v0.1.1-preview/android/distribution/VTuber-Now-Music-0.1.1-preview-source.zip) · [本版实拍 ZIP](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Now-Music/refs/tags/android-v0.1.1-preview/android/distribution/VTuber-Now-Music-0.1.1-preview-screenshots.zip) · [升级前后对比](android/verification/0.1.1/README.md) · [验签与测试](android/TESTING.md#preview-011)。GitHub 自动生成的标签归档还包含 [android/distribution](https://github.com/hamletroyophelia/VTuber-Now-Music/tree/android-v0.1.1-preview/android/distribution) 下的安装包。

Android 8.0 及以上，支持 `arm64-v8a` 与 `x86_64`。核对 SHA-256 后打开 APK 安装。包名为 `dev.roy.vtuber`。本次使用 Android Debug 测试证书，关闭了应用调试。签名不同的版本无法直接覆盖安装，卸载会清空本地历史。

首次启动需联网。默认 Hololive 支持免密钥查看公开数据。需要其他组织、直播统计或更多演出时，在右上角「组织与数据源」输入自己的 Holodex 密钥，仅限本次进程使用。原创曲播放从首次完整采集起逐日积累，未观测到的日期不会补零。

<a id="android-gallery"></a>
### Android 实拍

**0.1.1-preview** 在 Android 8.0 x86_64 模拟器上从首发版覆盖升级。窗口宽 320 dp，分辨率 480 × 960。截图中的公开数据由主机上的 Rust 客户端采集并保存在测试设备上，安装包不含榜单数据。

| Now · 视频播放 | Music · 听众 | 歌曲与播放次数 | 1.6 倍字号 |
|:---:|:---:|:---:|:---:|
| <a href="android/verification/0.1.1/now.png"><img src="android/verification/0.1.1/now.png" alt="频道视频播放排行榜与日期" width="194"></a> | <a href="android/verification/0.1.1/music.png"><img src="android/verification/0.1.1/music.png" alt="每月听众榜与 30 天变化" width="194"></a> | <a href="android/verification/0.1.1/songs.png"><img src="android/verification/0.1.1/songs.png" alt="按歌曲分类查看播放次数" width="194"></a> | <a href="android/verification/0.1.1/large.png"><img src="android/verification/0.1.1/large.png" alt="放大字体后的日期和筛选器" width="194"></a> |

**首发版 0.1.0-preview** 的以下截图来自 Android 9 x86_64 模拟器，分辨率 720 × 1560。模拟器无法直连全部来源，使用实采的公开缓存。封面不可用时显示唱片图标。

| Now · 视频播放榜 | Now · 个人趋势 | Music · 听众榜 | Music · 个人趋势 |
|:---:|:---:|:---:|:---:|
| <a href="android/screenshots/now-rank.png"><img src="android/screenshots/now-rank.png" alt="Now · 视频播放榜" width="208"></a> | <a href="android/screenshots/now-trend.png"><img src="android/screenshots/now-trend.png" alt="Now · 个人趋势" width="208"></a> | <a href="android/screenshots/music-rank.png"><img src="android/screenshots/music-rank.png" alt="Music · 听众榜" width="208"></a> | <a href="android/screenshots/music-trend.png"><img src="android/screenshots/music-trend.png" alt="Music · 个人趋势" width="208"></a> |

| 原创与分类 | 歌回 | 官方播放入口 | 底部选曲栏 |
|:---:|:---:|:---:|:---:|
| <a href="android/screenshots/music-songs.png"><img src="android/screenshots/music-songs.png" alt="原创与分类" width="208"></a> | <a href="android/screenshots/music-karaoke.png"><img src="android/screenshots/music-karaoke.png" alt="歌回" width="208"></a> | <a href="android/screenshots/play-options.png"><img src="android/screenshots/play-options.png" alt="官方播放入口" width="208"></a> | <a href="android/screenshots/mini-player.png"><img src="android/screenshots/mini-player.png" alt="底部选曲栏" width="208"></a> |

[更多实拍](android/screenshots) · [运行与验证记录](android/TESTING.md) · [Android 设计与参考组件](android/REFERENCES.md)

### 从源码构建

在 Linux 或 macOS 设置 JDK 17、Rust 1.88+、Android SDK 35、Build Tools 35.0.0 和 NDK 28.2.13676358，配置 `JAVA_HOME` 和 `ANDROID_HOME`。完整命令见 [Android 工程说明](android/README.md)。

```bash
rustup target add aarch64-linux-android x86_64-linux-android
cd android
./gradlew :app:assemblePreview
./tools/verify-apk.sh app/build/outputs/apk/preview/app-preview.apk
```

Android 读取 [DigitalCreators](https://digitalcreators.jp/)、[Hololive Spotify Stats](https://holo-spotify-stats.jirikunes.eu/)、[VTUBER CHART LOG](https://vtuber.lunaety.com/)、hololive 官方页面与可选的 [Holodex](https://docs.holodex.net/#section/LICENSE) 元数据。音视频由原平台提供。本项目独立开发，作品与图像归原权利人。第三方组件遵循各自许可，仓库没有统一许可文件。[数据与缓存](android/README.md#data) · [隐私](android/PRIVACY.md) · [Android 软件许可](android/app/src/main/assets/third-party.txt) · [Scripting 许可与署名](THIRD_PARTY_NOTICES.md)

## Scripting · iOS、iPadOS 与 macOS

安装 [Scripting](https://scripting.fun/) 后可从上游安装 [VTuber Now](https://github.com/ScriptingApp/scripts/releases/latest/download/vtuber-now.scripting) 与 [VTuber Music](https://github.com/ScriptingApp/scripts/releases/latest/download/vtuber-music.scripting)。2026-12-26 核对的上游版本为 Now 2.1.0 和 Music 3.1.0。本仓库保留独立开发的脚本目录、历史标签和原手动安装方式，版本号与上游分别维护。

<a id="install"></a>
## 安装

1. 安装 [Scripting](https://scripting.fun/)，下载并解压[仓库 ZIP](https://github.com/hamletroyophelia/VTuber-Now-Music/archive/refs/heads/main.zip)。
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
