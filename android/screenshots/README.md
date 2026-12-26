# Android 实拍 · Device captures

[返回总览](../../README.md) · [English](../../README.en.md) · [测试方法和版本校验](../TESTING.md)

原始 PNG 来自 Android SDK 模拟器的截图命令。所有画面由同一份 `0.1.0-preview` APK 在设备上渲染。图片保留了状态栏、系统导航和原始分辨率。点图可以看全尺寸。

The Android SDK emulator captured the installed app at 720 × 1560 in portrait. All captures use the same preview APK. The boards use public observations collected by the Rust client on the host and transferred to the test emulator. The images contain no synthetic rankings.

## Android 9 · API 28 · x86_64 · 4 KB

主机在 2026-12-26 按公开接口的实际更新日获取数据。通过可调试构建导入缓存，再用同签名的不可调试预览 APK 覆盖安装。演示的观测值未随 APK 分发。官方视频封面不可达时，界面绘制唱片作为占位。

| Now · 订阅数 | Now · 视频播放 | Now · 个人趋势 |
| :---: | :---: | :---: |
| <a href="now-subs.png"><img src="now-subs.png" width="224" alt="Now · 订阅数 / Subscribers"></a> | <a href="now-rank.png"><img src="now-rank.png" width="224" alt="Now · 视频播放 / Channel views"></a> | <a href="now-trend.png"><img src="now-trend.png" width="224" alt="Now · 个人趋势 / Artist trend"></a> |
| Subscribers | Channel views | Artist trend |

| Music · 每月听众 | Music · 回放与名次变化 | Music · 个人趋势 |
| :---: | :---: | :---: |
| <a href="music-rank.png"><img src="music-rank.png" width="224" alt="Music · 每月听众 / Monthly listeners"></a> | <a href="music-replay.png"><img src="music-replay.png" width="224" alt="Music · 回放与名次变化 / Rank movement"></a> | <a href="music-trend.png"><img src="music-trend.png" width="224" alt="Music · 个人趋势 / Listener trend"></a> |
| Monthly listeners | Rank movement | Listener trend |

| Music · 原创播放 | Music · 首个观测日 | Music · 尚无基准日 |
| :---: | :---: | :---: |
| <a href="music-originals.png"><img src="music-originals.png" width="224" alt="Music · 原创播放 / Original MV views"></a> | <a href="music-single.png"><img src="music-single.png" width="224" alt="Music · 首个观测日 / First observation"></a> | <a href="music-empty.png"><img src="music-empty.png" width="224" alt="Music · 尚无基准日 / Missing baseline"></a> |
| Original MV views | First observation | Missing baseline |

| 原创 | 翻唱 | 歌回 |
| :---: | :---: | :---: |
| <a href="music-songs.png"><img src="music-songs.png" width="224" alt="原创 / Originals"></a> | <a href="music-cover.png"><img src="music-cover.png" width="224" alt="翻唱 / Covers"></a> | <a href="music-karaoke.png"><img src="music-karaoke.png" width="224" alt="歌回 / Karaoke"></a> |
| Originals | Covers | Karaoke |

| 全部 | 播放选项 | 底部选曲栏 |
| :---: | :---: | :---: |
| <a href="music-all.png"><img src="music-all.png" width="224" alt="全部 / All works"></a> | <a href="play-options.png"><img src="play-options.png" width="224" alt="播放选项 / Official links"></a> | <a href="mini-player.png"><img src="mini-player.png" width="224" alt="底部选曲栏 / Mini player"></a> |
| All works | Official links | Mini player |

| 相对首日 | 曲目第二页 | Now · 7 天增量 |
| :---: | :---: | :---: |
| <a href="music-delta.png"><img src="music-delta.png" width="224" alt="相对首日 / Listener change"></a> | <a href="music-page2.png"><img src="music-page2.png" width="224" alt="曲目第二页 / Song pagination"></a> | <a href="now-growth.png"><img src="now-growth.png" width="224" alt="Now · 7 天增量 / 7-day channel growth"></a> |
| Listener change | Song pagination | 7-day channel growth |

| 1.6 倍系统字号 |
| :---: |
| <a href="large-font.png"><img src="large-font.png" width="224" alt="1.6 倍系统字号 / 1.6× system font"></a> |
| 1.6× system font |

### 横屏 · Landscape

在同一台 Android 9 模拟器上旋转至 1560 × 720。左侧导航保持可见，右方榜单可独立滚动。

| 7 天增量 · 7-day growth | 滚动榜单 · Scrolled list |
|:---:|:---:|
| <a href="wide-nav.png"><img src="wide-nav.png" width="450" alt="横屏侧栏和 7 天增量 / Navigation rail and date controls"></a> | <a href="wide-list.png"><img src="wide-list.png" width="450" alt="横屏榜单 / Scrolled ranking"></a> |

## Android 15 · API 35 · x86_64 · 16 KB

首四张来自未导入缓存的首次运行。指定 `arm64-v8a`，由系统通过 `libndk_translation.so` 加载 ARM64 库。其余来自相同环境上安装的 x86_64 版原生库，开启系统深色模式与动态配色，使用和 Android 9 相同的实采缓存。两次安装使用同一份 APK。

The first four captures show a clean install running the ARM64 library through the Android 15 emulator’s translation layer. The dark screens use the x86_64 library with the same public cache as the Android 9 device. Both runs used the same APK.

| Android 15 · 启动 | 首次加载 | 重试入口 |
| :---: | :---: | :---: |
| <a href="android15-launch.png"><img src="android15-launch.png" width="224" alt="Android 15 · 启动 / Launch"></a> | <a href="android15-loading.png"><img src="android15-loading.png" width="224" alt="首次加载 / Initial load"></a> | <a href="android15-offline.png"><img src="android15-offline.png" width="224" alt="重试入口 / Offline retry"></a> |
| Launch | Initial load | Offline retry |

| 停止刷新 | 深色 · Now | 深色 · Music |
| :---: | :---: | :---: |
| <a href="android15-cancel.png"><img src="android15-cancel.png" width="224" alt="停止刷新 / Update stopped"></a> | <a href="android15-dark-now.png"><img src="android15-dark-now.png" width="224" alt="深色 · Now / Dark theme · Now"></a> | <a href="android15-dark-music.png"><img src="android15-dark-music.png" width="224" alt="深色 · Music / Dark theme · Music"></a> |
| Update stopped | Dark theme · Now | Dark theme · Music |

| 深色 · 听众趋势 | 深色 · 艺人 | 日程刷新失败时保留缓存 |
| :---: | :---: | :---: |
| <a href="android15-dark-trend.png"><img src="android15-dark-trend.png" width="224" alt="深色 · 听众趋势 / Listener history"></a> | <a href="android15-artists.png"><img src="android15-artists.png" width="224" alt="深色 · 艺人 / Artist directory"></a> | <a href="android15-live.png"><img src="android15-live.png" width="224" alt="日程刷新失败时保留缓存 / Schedule after failed refresh"></a> |
| Listener history | Artist directory | Schedule after failed refresh |

以上画面的 APK SHA-256 为 `31a01e662cdd577246a0f90d988d60645e077db5f9bd269f2b799877ddf09ffa`。第三方名称、图像及作品的权利属于各自权利人。应用仅提供平台链接。
