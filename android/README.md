# VTuber Now & Music · Android

[中文总览](../README.md) · [English and installation](../README.en.md#android) · [实际测试](TESTING.md) · [界面研究与组件](REFERENCES.md) · [隐私 / Privacy](PRIVACY.md)

同一个原生应用里有四个入口。**Now** 看频道规模与变化，**Music** 看音乐听众和作品，**日程** 找直播与预告，**艺人** 搜索、关注和回到最近选择的曲目。底部导航在 700 dp 及以上的窗口变为侧栏。当前界面为简体中文，作品名保留原文。

## 安装与操作

1. 从[Android 预览版](https://github.com/hamletroyophelia/VTuber-Scripting/releases/tag/android-v0.1.1-preview)顶部的下载区获取 APK 和 `SHA256SUMS`，核对哈希。发布文件位于[该版本标签的 android/distribution](https://github.com/hamletroyophelia/VTuber-Scripting/tree/android-v0.1.1-preview/android/distribution)，只打算编译的开发者请选 Source ZIP。要求 Android 8.0 及以上，设备支持 `arm64-v8a` 或 `x86_64`。可直接用系统安装器打开，或运行 `adb install -r VTuber-Now-Music-0.1.1-preview.apk`。
   从本仓库的 0.1.0-preview 升级时直接安装，保留缓存与关注。若设备提示签名冲突，请先核对安装来源和证书，避免误删本地数据。
2. 打开 Now 看订阅数，切换到视频播放。点日期区的播放键回放排行，左右滑动、拖动滑块或点方向键逐期查看。选择「总量」旁的菜单切换 7 天或 30 天增量。首次更新会逐个请求频道，可以停止，已完成的记录会保留。
3. 点榜单行，查看对应艺人在该日之前的观测。拖动曲线或点左右键查看数值，在「总量」与「较首日增减」间切换。也可以在同一页切换频道和音乐指标。点返回保留原来的日期、筛选和列表位置。
4. 切到 Music，打开艺人后选「歌曲」。可筛选原创、翻唱、歌回、全部。每页 3 条。选择作品会打开播放选项，可以收起为底栏、换曲或关闭。只有点击官方入口才会打开外部应用或浏览器。播放、全屏、可用曲目、起播时间及地区限制由平台决定。底栏只记录选曲，不显示未经确认的播放状态。
5. 默认 Hololive 的公开页面不需要密钥。只有在需要其他组织、直播场次/时长或更多带时间点的演出时，才需在右上角「组织与数据源」输入自己的 Holodex API 密钥。密钥仅用于当前应用进程，支持主动清除。部分接口可用性取决于账号权限。不要在 Issue、日志或截图中公开密钥。

`dev.roy.vtuber` 是 Android 应用 ID。版本号 `0.1.1-preview`，版本代码 `2`。预览构建启用 R8 和资源压缩，关闭调试，使用 Android Debug 证书签名。当前没有配置正式签名。不同签名无法原地更新，卸载或清除应用数据会移除本地历史与关注。请先核对所装版本的签名。

## 指标与时间

| 页面 | 数值 | 变化与历史 |
|---|---|---|
| Now | YouTube 频道订阅数、频道视频累计播放数 | 7 天或 30 天的实际差值。只有公开月报的期末总值与同日观测一致时才使用其 30 天变化，后续当天的其他来源更新不会拆散这对数字。 |
| Now · 直播统计 | 已结束的直播场次、已知时长 | Holodex 按开始时刻统计最近 7 或 30 天，按视频 ID 去重。无时长的场次不补零，时长合计有缺项时标为下限。 |
| Music | Spotify 每月听众、关注者、原创 MV 累计播放数 | 30 天差值。听众是观测日的滚动月听众。关注者是 Android 增加的独立序列。原创只计显式分类的作品，含合作，按视频 ID 去重。 |
| 艺人趋势 | 所选指标的逐日观测或相对首条的差值 | 选中排行日期时以该日为截止日。近月图包括第 30 天前的基准点。虚线表示中间没有观测，选择会吸附到有值的日期。 |

- 统计日使用来源的日历日期。设备新采集的日快照按 UTC 归档。日程把带时区的时间解析为绝对时刻，再用设备时区显示。榜单近月覆盖最新日及之前 29 天，全部日期保留可用历史。
- 缺少基准日时不计算增量。原创新采集的首日只有一个点。分批刷新时只有最新一期的原创总量榜可以标明并沿用昨日实测值，这一行没有增量。
- 分数降序，同分按频道 ID 排列。只在相邻两期都有数据的艺人之间计算名次变化。搜索显示原榜名次。自动回放与原脚本一致，最多取 31 帧，每步 850 毫秒。太稀疏的中间日期仍可手动访问。
- 榜单和个人趋势复用了原项目的指标定义。[Rust 实现](core/src/rank.rs)和[跨语言测试](tools/parity.cjs)分别对照 [Now 排行](../scripts/vtuber-now/ranking.tsx)、[Now 趋势](../scripts/vtuber-now/trend.tsx)、[Music 排行](../scripts/vtuber-music/ranking.tsx)及 [Music 趋势](../scripts/vtuber-music/musicTrend.tsx)。Android 默认先显示最新一期总量，点击播放才启动回放。

<a id="data"></a>
## 数据与缓存

| 来源 | 使用范围 | 正常刷新间隔 |
|---|---|---|
| [DigitalCreators](https://digitalcreators.jp/) | 频道概览 `/channel/ja/{channelId}/` 的日期、订阅、播放及月报。仅接受同 ID 的站内规范地址跳转。校验页面身份、数组长度及日期。 | 12 小时 |
| [Hololive Spotify Stats](https://holo-spotify-stats.jirikunes.eu/) 的 [stats.json](https://holo-spotify-stats.jirikunes.eu/stats.json) | 第三方公开观测，按 Spotify artist ID 匹配。缺失或未核实的艺人不纳入。 | 24 小时 |
| [VTUBER CHART LOG](https://vtuber.lunaety.com/v/) | 艺人页及歌曲列表，校验频道、分类、分页和计数。最多 10 页，分页不完整不生成当日累计。歌回条目为整场录播。 | 目录 7 天，曲目 12 小时 |
| [hololive 公式艺人页](https://hololive.hololivepro.com/en/talents/) 与[官方日程](https://schedule.hololive.tv/) | 成员身份、公开头像地址、发行页面及正在直播或即将开播的场次。 | 发行 24 小时，日程 55 秒，直播标记超过 30 分钟失效 |
| [Holodex](https://holodex.net/) 及 [Musicdex](https://github.com/HolodexNet/Musicdex) | 可选 v2 接口 `channels`、`live`、`videos`、`songs/latest` 与 `musicdex/elasticsearch/search`。后两项按原项目的公开客户端协议实现，服务方可能调整。 | 名单 24 小时，完整直播记录 30 分钟，部分记录 5 分钟，演出 10 分钟 |

[频道目录](core/data/hololive.tsv)随 APK 分发，包含名称、别名、频道 ID、官方艺人页和公开数据源的对应关系、颜色和头像路径。相同频道合并为一项，无法确认的对应关系留空。没有内置排名、听众数、歌曲文件或图片。首次联网获取数据需要时间，来源更新延迟和覆盖范围会影响入榜人数。演出按视频 ID 加起始秒去重，支持同一场歌回的多个时间点，分类不明的条目保留在「全部」。

刷新失败保留已验证的历史，超出缓存时效会触发更新。限流时遵从 `Retry-After`，连续无法联网会停止本轮更新。各组织的文件隔离存放，页面或组织变更会丢弃上一次尚未提交的网络响应。头像和封面按需加载，单张上限 3 MiB，缓存最多 240 张、24 MiB。不可用时用本地绘制的图标。

## 构建

如需复现 0.1.1，请下载[发布时的独立源码包](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/distribution/VTuber-Now-Music-0.1.1-preview-source.zip)。对比[首发版](https://github.com/hamletroyophelia/VTuber-Scripting/releases/tag/android-v0.1.0-preview)，本版修正窄屏下的页标题、回放日期和歌曲播放次数，大字号下的筛选与回放操作会按宽度分行。[升级实测和验包结果](TESTING.md#preview-011)包含原始截图和校验步骤。

Linux x86-64 或 macOS，Bash、JDK 17、Android SDK 命令行工具、Rust ≥ 1.88 和 Python 3。实测版本见[测试记录](TESTING.md)。先从 [Android 官方下载页](https://developer.android.com/studio#command-tools)安装命令行工具，用 [rustup](https://rustup.rs/) 安装 Rust，并按本机实际路径设置 `JAVA_HOME` 和 `ANDROID_HOME`。

```bash
# 从仓库根目录开始
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0" "ndk;28.2.13676358"
export ANDROID_NDK_HOME="$ANDROID_HOME/ndk/28.2.13676358"
rustup target add aarch64-linux-android x86_64-linux-android
cd android
./gradlew :app:assemblePreview
./tools/verify-apk.sh app/build/outputs/apk/preview/app-preview.apk
adb install -r app/build/outputs/apk/preview/app-preview.apk
```

GitHub 下载的 ZIP 若丢失执行位，可先在 `android/` 下执行 `chmod +x gradlew tools/*.sh`。Gradle Wrapper 使用 8.11.1 并校验发行包哈希。`assembleDebug` 生成可调试版本。`assembleRelease` 使用独立的未签名配置，仓库中没有生产密钥。构建会下载 AndroidX、Rust 和 JVM 依赖，无需 Node 或 Holodex 密钥。运行 TypeScript 对照测试时另需 Node 和 TypeScript。

## 代码导览

- [core/src](core/src) 是 Rust 核心。`sources` 和 `sync` 获取、解析及核验元数据。`cache` 管理历史、关注和选曲。`rank` 计算排序、回放、变化和图表坐标。`session` 维护请求、分页及交互状态。
- [bridge.rs](core/src/bridge.rs) 给 [Compose](app/src/main/java/dev/roy/vtuber) 提供 `dispatch`、`work`、`artwork` 三个 JNI 入口。界面发送操作并渲染 Rust 的快照，耗时请求在后台执行。Kotlin 负责平台生命周期、动态主题、触摸与读屏语义、图片解码和系统跳转。
- [构建脚本](tools/build-rust.sh) 为两个 ABI 分别编译 Rust，构建产物只进入生成目录。[验包脚本](tools/verify-apk.sh)检查证书、包名、ABI、JNI 导出、ZIP 及 ELF 对齐与资源类型。[测试说明](TESTING.md)包含真实设备入口和离线测试命令。

## 许可和声明

社区独立项目，与艺人、所属团体、平台及 Holodex 没有官方关联。应用免费访问公开元数据，来源可能改动或停止提供服务，准确性和可用性以各来源为准。使用 Holodex 须遵守其[许可及免责说明](https://docs.holodex.net/#section/LICENSE)。作品、图片、商标和数据的权利归各自权利人。应用不提取或分发音视频，不替代平台的授权、广告和地区检查。

[第三方软件许可全文](app/src/main/assets/third-party.txt)也可以从应用的「组织与数据源」离线打开。[参考项目与许可](REFERENCES.md)列出借鉴思路的来源。原 [Scripting 第三方声明](../THIRD_PARTY_NOTICES.md)单独保留。仓库没有统一的软件许可文件，不能从第三方依赖许可推断项目自身的再授权条款。
