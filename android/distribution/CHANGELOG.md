**VTuber Now & Music · Android 0.1.1-preview**

**[下载 APK / Download APK](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/distribution/VTuber-Now-Music-0.1.1-preview.apk)** · [SHA256SUMS](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/distribution/SHA256SUMS) · [源码 / Source ZIP](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/distribution/VTuber-Now-Music-0.1.1-preview-source.zip) · [实拍 / Screenshots ZIP](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/distribution/VTuber-Now-Music-0.1.1-preview-screenshots.zip) · [升级前后对比 / Before and after](https://github.com/hamletroyophelia/VTuber-Scripting/tree/android-v0.1.1-preview/android/verification/0.1.1) · [更新记录 / Changelog](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.1-preview/android/distribution/CHANGELOG.md)

已安装 [0.1.0-preview](https://github.com/hamletroyophelia/VTuber-Scripting/releases/tag/android-v0.1.0-preview) 的用户可直接覆盖安装。保留应用数据时，请勿先卸载。两个 APK 使用相同的测试证书。

### 本次更新

- 在 320 dp 宽的屏幕上，Now 和 Music 显示简短标题。榜单日期和 7 天或 30 天变化说明保持完整。
- 放大系统字号时，回放按钮移到日期下方。入榜人数、时间范围和排序菜单分组排列，切换指标仍能看清统计范围。
- 歌曲行在分类、日期和播放次数之间换行，数字与「万次」等单位一起显示。读屏保留完整字段。
- 新增四项 Compose 窄屏回归测试。Now 和 Music 仍使用各自的频道、听众和原创播放指标。

| Now · 视频播放 | Music · 听众 | 歌曲与播放次数 | 1.6 倍字号 |
|:---:|:---:|:---:|:---:|
| <a href="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/verification/0.1.1/now.png"><img src="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/verification/0.1.1/now.png" alt="频道视频播放排行榜与日期" width="194"></a> | <a href="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/verification/0.1.1/music.png"><img src="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/verification/0.1.1/music.png" alt="每月听众榜与 30 天变化" width="194"></a> | <a href="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/verification/0.1.1/songs.png"><img src="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/verification/0.1.1/songs.png" alt="按歌曲分类查看播放次数" width="194"></a> | <a href="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/verification/0.1.1/large.png"><img src="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/verification/0.1.1/large.png" alt="放大字体后的日期和筛选器" width="194"></a> |

Android 8.0 x86_64 模拟器实拍，480 × 960、240 dpi。使用升级前保留的公开数据缓存，由本项目 Rust 客户端在云端主机采集。安装包不含榜单数据或歌曲。

### 安装与校验

Android 8.0 及以上，支持 `arm64-v8a` 和 `x86_64`。应用 ID 为 `dev.roy.vtuber`，版本代码为 `2`。R8 压缩，应用调试已关闭，使用 **Android Debug 测试证书**。

- APK SHA-256 为 `0d75e7fb08479d3f49a37b2c62bf2fe5832d04814c0a71814dd9278edf0467ee`
- 证书 SHA-256 为 `89c34c1cea13717675ee2352ad02373f3d8876b7c1c92eaf1109925c93be2239`
- 已核验 APK 签名、双架构 ELF 和 16 KB 对齐。Android 8.0 模拟器实测从首发版直接升级，关注与历史数据保留，回读的 APK 与上述下载包逐字节一致。
- [本版测试与限制](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.1-preview/android/TESTING.md#preview-011) · [构建方法](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.1-preview/android/README.md) · [隐私说明](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.1-preview/android/PRIVACY.md) · [iOS、iPadOS、macOS 安装](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.1-preview/README.md#install)

### English

Install this preview directly over the previous GitHub APK to retain your data. Version 0.1.1 improves the Now and Music headings, dates, ranking filters and replay controls on 320 dp screens and at large font sizes. Track metadata wraps by field so a view count stays with its unit. The app hands playback off to the official provider.

Requires Android 8.0+ and 64-bit ARM or x86. The app uses the same Android Debug **test certificate** as 0.1.0-preview, with app debugging disabled. The screenshots show the installed update on an Android 8.0 emulator with cached public observations. Physical ARM64 hardware and external media playback were not tested.

The five release files are versioned in [android/distribution](https://github.com/hamletroyophelia/VTuber-Scripting/tree/android-v0.1.1-preview/android/distribution). GitHub’s automatic tag archives include the APK. Use the separate Source ZIP above for a source-only checkout. [English README](https://github.com/hamletroyophelia/VTuber-Scripting/blob/android-v0.1.1-preview/README.en.md)
