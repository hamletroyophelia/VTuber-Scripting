**Android 首个公开测试版 · First public Android preview**

**[APK 下载 / Download APK](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.0-preview/android/distribution/VTuber-Now-Music-0.1.0-preview.apk)** · [SHA256SUMS](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.0-preview/android/distribution/SHA256SUMS) · [源码 / Source ZIP](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.0-preview/android/distribution/VTuber-Now-Music-0.1.0-preview-source.zip) · [30 张实拍 / Screenshots ZIP](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.0-preview/android/distribution/VTuber-Now-Music-0.1.0-preview-screenshots.zip) · [更新记录 / Changelog](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.0-preview/android/distribution/CHANGELOG.md)

以上文件随版本标签保存在 [android/distribution](https://github.com/hamletroyophelia/VTuber-Scripting/tree/android-v0.1.0-preview/android/distribution)。下载 APK 后核对 SHA-256，再打开安装。页面底部 GitHub 自动生成的源码归档也包含完整的发布文件。Android 的源文件位于主分支的 `android/`。

The links point to files in this release tag. GitHub’s automatic archives also include the APK, checksums and notes under `android/distribution/`. The separate Source ZIP contains the project without the release binaries.

[在线图集 / Gallery](https://github.com/hamletroyophelia/VTuber-Scripting/tree/android-v0.1.0-preview/android/screenshots) · [安装和构建 / Build](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.0-preview/android/README.md) · [验证 / Tests](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.0-preview/android/TESTING.md)

### 这一版能做什么

- Now 回放频道订阅和播放榜，切换总量、7 天或 30 天变化。点进任一行查看该艺人截至所选日期的观测。
- Music 分别跟踪 Spotify 每月听众、关注者和原创 MV 播放。历史不连续时标明缺测，缺少基准日时不计算增量。
- 歌曲可按原创、翻唱、歌回或全部筛选。选曲栏支持换曲和收起，播放交给 YouTube、YouTube Music 或浏览器。应用没有内置音乐、媒体下载或后台播放。
- 通过艺人页关联两个榜单、发行、关注和日程。Rust 负责网络请求、解析、排序、缓存和状态，原生 Jetpack Compose 与 Material 3 负责界面。

| Now · 排行 | Now · 趋势 | Music · 排行 | Music · 趋势 |
|:---:|:---:|:---:|:---:|
| <a href="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/android-v0.1.0-preview/android/screenshots/now-rank.png"><img src="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/android-v0.1.0-preview/android/screenshots/now-rank.png" alt="Now channel views" width="184"></a> | <a href="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/android-v0.1.0-preview/android/screenshots/now-trend.png"><img src="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/android-v0.1.0-preview/android/screenshots/now-trend.png" alt="Now artist trend" width="184"></a> | <a href="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/android-v0.1.0-preview/android/screenshots/music-rank.png"><img src="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/android-v0.1.0-preview/android/screenshots/music-rank.png" alt="Music listeners" width="184"></a> | <a href="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/android-v0.1.0-preview/android/screenshots/music-trend.png"><img src="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/android-v0.1.0-preview/android/screenshots/music-trend.png" alt="Music artist trend" width="184"></a> |

Android 9 x86_64 模拟器实拍。点图查看 720 × 1560 原图。公开缓存由同一 Rust 客户端采集。

### 安装和限制

Android 8.0+，`arm64-v8a` 或 `x86_64`。包名 `dev.roy.vtuber`，版本代码 1。R8 压缩，关闭调试，使用 **Android Debug 测试签名**。不同签名无法直接覆盖安装，卸载会清除本地记录。请先核对文件校验值。

- APK SHA-256 为 `31a01e662cdd577246a0f90d988d60645e077db5f9bd269f2b799877ddf09ffa`
- 签名证书 SHA-256 为 `89c34c1cea13717675ee2352ad02373f3d8876b7c1c92eaf1109925c93be2239`
- 首次联网需要时间。默认 Hololive 公开数据不需要密钥，其他组织及直播统计等功能可选用个人 Holodex 密钥。来源可用性与更新日期各不相同。
- 已在 Android 9 和 15 的 x86_64 模拟器安装并启动，另在 Android 15 上通过系统转译运行 ARM64 库。三次回读文件与本次 APK 一致。尚未在实体 ARM64 手机上实测。 云端模拟器无法直连全部来源。实拍使用主机从公开来源采集并导入测试设备的缓存，APK 正常安装不含榜单或模拟数据。
- 原有 Scripting 项目和安装入口保留，Android 独立版本不改变脚本版本。[iOS、iPadOS、macOS 安装](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.0-preview/README.md#install)

### English

This native Android preview combines Now and Music. Replay subscriber and channel view rankings in Now. Track monthly listeners, followers and original MV views separately in Music. Open a row for the artist’s history, browse originals, covers or karaoke, and hand playback off to the official provider. Missing dates stay unfilled. The UI is in Simplified Chinese.

Install the APK on Android 8.0+ after checking its SHA-256 digest. The build supports 64-bit ARM and x86, uses an Android Debug **test certificate** and has debugging disabled. A different signing key requires a fresh install and uninstalling clears local history. Public Hololive metadata needs network access on first launch. Holodex features require a personal key. The screenshots show real public observations imported into the emulator. No chart history or media is included in the APK.

[Platform comparison](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.0-preview/README.en.md) · [Privacy](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.0-preview/android/PRIVACY.md) · [Credits](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.0-preview/android/REFERENCES.md) · [Notices](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.0-preview/android/app/src/main/assets/third-party.txt)
