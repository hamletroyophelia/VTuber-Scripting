# Android · 0.1.1-preview

<a id="preview-011"></a>
## 0.1.0 → 0.1.1 覆盖升级

[GitHub 预览版](https://github.com/hamletroyophelia/VTuber-Scripting/releases/tag/android-v0.1.1-preview) · [APK](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/distribution/VTuber-Now-Music-0.1.1-preview.apk) · [校验值](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/distribution/SHA256SUMS) · [源码](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/distribution/VTuber-Now-Music-0.1.1-preview-source.zip) · [本版实拍](verification/0.1.1/README.md)

2026-12-26 在 Android SDK 官方 Android 8.0 模拟器上，以发布用 APK 验证覆盖升级。系统为 `OSR1.180418.004`，x86_64，4 KB 页。窗口为 480 × 960、240 dpi，宽 320 dp。首发安装包从上一版的公开标签重新下载。系统已装有同签名的测试构建，先用公开首发包覆盖并回读核验，再从该首发包升级。

| 检查项 | 结果 |
|---|---|
| 应用 ID | `dev.roy.vtuber`，最低 API 26，目标 API 35 |
| 更新前 | `0.1.0-preview`，版本代码 1，SHA-256 为 `31a01e662cdd577246a0f90d988d60645e077db5f9bd269f2b799877ddf09ffa` |
| 更新后 | `0.1.1-preview`，版本代码 2，13,195,426 字节，SHA-256 为 `0d75e7fb08479d3f49a37b2c62bf2fe5832d04814c0a71814dd9278edf0467ee` |
| 签名 | 相同的 Android Debug 测试证书。两个 APK 均通过 `apksigner verify --verbose --print-certs` 验签，使用 APK v2 签名。证书 SHA-256 为 `89c34c1cea13717675ee2352ad02373f3d8876b7c1c92eaf1109925c93be2239`。开启 R8，关闭应用调试。 |
| 安装 | 两次均通过 `adb install -r` 安装。从 `pm path` 取回的两份 `base.apk` 分别与原始文件逐字节相同。升级前后 Android 分配的用户 ID 和首次安装时间均未改变，分别为 `10065` 和 `2026-12-26 04:46:18`。没有卸载、清除数据或重新导入缓存。 |
| 原生库 | `arm64-v8a` 和 `x86_64` 各有 `libvtuber.so` 与 `libandroidx.graphics.path.so`。验证 ELF 架构、三个 JNI 导出、原生库的所有 LOAD 段与对应的未压缩 ZIP 条目均满足 16 KB 对齐要求。`zipalign -c -P 16 4` 通过。 |
| 回归测试 | Rust 35 项离线、1 项公开接口、62 项 TypeScript 与 Rust 对照、112 项 Scripting 测试、17 项 Compose 主机测试和 3 项 JNI 测试均通过。`cargo fmt --check` 与 Clippy 的 `-D warnings` 通过。Lint 为 0 个错误和 2 个警告，内容与首发版相同。 |

0.1.0 与 0.1.1 各含 116 个 APK 归档条目，文件名集合相同。逐项比较，差异为清单、`classes.dex`、两份基准配置和两个 ABI 的 `libvtuber.so`。Rust 包版本随应用更新至 0.1.1。本次没有修改榜单算法或历史缓存格式。

在旧版从 Music 听众榜进入星街すいせい的详情页，点空心爱心，确认图标变为实心。升级后从 Now 视频播放榜和 Music 听众榜打开同一艺人，两个详情页仍显示实心爱心。对照的两条趋势如下。

| 页面 | 观测内容 | 结果 |
|---|---|---|
| [Now 排行](verification/0.1.1/now.png) → [个人趋势](verification/0.1.1/now-trend.png) | 2026-12-25，57 / 76 个频道入榜 | 30 条频道播放记录，最新值 1,450,327,216。榜单显示 7 天变化，[趋势页](verification/0.1.1/now-plot.png)显示相对 11 月 26 日的变化。 |
| [Music 排行](verification/0.1.1/music.png) → [个人趋势](verification/0.1.1/trend.png) | 2026-12-24，73 / 76 个频道入榜 | 月听众 976,173，较 11 月 24 日增加 159,630。11 条观测与升级前一致。 |

[首发版歌曲行](verification/0.1.1/before-songs.png)在「309.15」后断行，末尾的「万」单独一行。[新版歌曲行](verification/0.1.1/songs.png)把「309.15 万次」与「166.54 万次」分别放在完整一行。UI Automator 从前两行分别读到了分类、日期、播放次数和「查看播放选项」，并在本地关注按钮上读到了「取消关注」。从首行展开[官方播放选项](verification/0.1.1/options.png)，收起到[选曲栏](verification/0.1.1/mini.png)，再关闭选曲。测试后撤销了本轮新增的本地关注。

[系统字号 1.6 倍](verification/0.1.1/large.png)时，日期、回放操作、覆盖人数和筛选条件均可见。[滚动到榜单行](verification/0.1.1/large-list.png)后，每月听众数移到艺人名下方。UI Automator 记录第一行的读屏文本为「第1名，星街すいせい，每月听众976,173，30天变化+159,630」。上一期、回放、时间范围及排序按钮的可点击区域高度均为 72 像素，即 48 dp。结束后将系统字号恢复为 1.0。

升级测试的公开观测缓存由本项目的 Rust 工具在云端主机采集，已存在于专用模拟器上。公开网络回归独立运行，确认 73 条听众序列和 219 条艺人索引，星街すいせい的 46 支原创 MV 合计 603,488,037 次播放。应用不内置测试榜单或媒体。此次新 APK 的运行验证限于上述 Android 8.0 模拟器。下文的 Android 9、15、ARM64 转译与其他调试版测试保留原始版本信息。实体 ARM64 手机、个人 Holodex 授权、所有来源在设备端直接联网刷新及实际媒体播放仍未覆盖。

### 复核安装包

在两个已下载的不同版本 APK 所在目录中运行。先对比两个证书 SHA-256，并检查文件摘要。以下安装命令只用于专用测试设备。已从本仓库下载首发版的用户可以直接安装新版。

```bash
old=VTuber-Now-Music-0.1.0-preview.apk
new=VTuber-Now-Music-0.1.1-preview.apk
for file in "$old" "$new"; do
  apksigner verify --verbose --print-certs "$file"
  zipalign -c -P 16 4 "$file"
done
awk -v file="$new" '$2==file' SHA256SUMS | sha256sum --check -
adb install -r "$old"
adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n dev.roy.vtuber/.MainActivity
adb install -r "$new"
adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n dev.roy.vtuber/.MainActivity
adb shell dumpsys package dev.roy.vtuber | grep -E 'versionCode=|versionName=|firstInstallTime=|lastUpdateTime='
```

**English.** Both public builds share the same Android Debug test certificate. We reinstalled the downloaded 0.1.0 APK on a dedicated Android 8.0 emulator and updated directly to 0.1.1. The first-install timestamp and app UID stayed the same. We verified both installed files against the original APKs and retained the existing public cache and the locally followed artist. The 16 KB alignment checks cover both ABIs. This update was run on x86_64. Older test results below are version-specific.

---

# Android 0.1.0-preview 验证记录（历史）

本轮在 Linux x86_64 云端完成。系统没有 KVM，使用 Android SDK 官方模拟器和软件渲染。以下记录说明功能覆盖范围，不用于衡量手机帧率或启动速度。

## 构建和包检查

| 项目 | 核验结果 |
|---|---|
| 工具链 | Rust 与 Cargo 1.91.1，Temurin JDK 17.0.21，Android SDK 35、Build Tools 35.0.0、NDK 28.2.13676358，Gradle 8.11.1，AGP 8.9.2，Kotlin 2.1.21 |
| 应用 | `dev.roy.vtuber` · 版本代码 1 · Android 8.0+ · target SDK 35 · R8 压缩 · `debuggable=false` |
| 签名 | Android Debug 测试证书，`apksigner verify --verbose --print-certs` 通过 APK Signature Scheme v2 |
| 证书 SHA-256 | `89c34c1cea13717675ee2352ad02373f3d8876b7c1c92eaf1109925c93be2239` |
| 发布 APK SHA-256 | `31a01e662cdd577246a0f90d988d60645e077db5f9bd269f2b799877ddf09ffa` |
| 原生库 | `arm64-v8a` 和 `x86_64` 均含 Rust `libvtuber.so` 和 AndroidX `libandroidx.graphics.path.so`。检查四个库的 64 位 ELF 类型、真实处理器架构、所有 LOAD 段、ZIP 数据偏移、压缩状态和三项 JNI 导出。`zipalign -c -P 16 4` 通过。 |
| Lint | 离线模式 0 个错误、2 个警告。Espresso 测试依赖 3.5.0 有更新，启动图标目录的 `v26` 限定被标记为可省略。保留该限定以满足当前 AAPT 工具链的自适应图标检查。 |
| 安装和启动 | Android 9（4 KB 页）与 Android 15（16 KB 页）两台 x86_64 模拟器均从启动器入口运行同一预览 APK。Android 15 另一次指定 `arm64-v8a`，通过系统 `libndk_translation.so` 加载 ARM64 版 Rust 库。设备包信息、前台 Activity 和原生加载日志与架构相符。三次通过 `pm path` 和 `adb pull` 回读并使用 `cmp` 对比，均与发布文件逐字节一致。 |
| 独立构建 | 从 Git 导出的 `846353d` 重新编译 Rust 与 Android，另在独立构建目录从同一应用源码构建。两个 APK 均验签通过，116 个归档文件的顺序、名称和内容逐字节一致。差异仅限 APK 签名块。发布使用前者，后续变更为测试、验包脚本与文档。 |

签名信息用于对照本次下载。自行构建会用本机 Android Debug 密钥，不能保证与本次 APK 互相覆盖安装。没有创建或上传生产签名凭据。

## 对照版本

2026-12-26 核验了 [ScriptingApp/scripts 第 19 号合并请求](https://github.com/ScriptingApp/scripts/pull/19)及当时的[上游发布](https://github.com/ScriptingApp/scripts/releases/tag/scripts-51884025373-1) `scripts-51884025373-1`。直接从 latest 下载的两个包均通过 ZIP 完整性检查，文件摘要与 GitHub API 公布的值相同。

| 上游脚本 | 版本 | 安装包 SHA-256 |
|---|---|---|
| [VTuber Now](https://github.com/ScriptingApp/scripts/releases/latest/download/vtuber-now.scripting) | 2.1.0 | `5983f05f39737ecfc44bbfd73cc6f7d4c04f9dda01c0b329b74544c97da75ee4` |
| [VTuber Music](https://github.com/ScriptingApp/scripts/releases/latest/download/vtuber-music.scripting) | 3.1.0 | `0f7aed46586f59bdd7df31853daec165b53a7f590deb15e3d1a789f0c855e286` |

下载链接会随上游发布更新。交付前再次检查[后续版本](https://github.com/ScriptingApp/scripts/releases/tag/scripts-51895733555-1)，两份安装包的 SHA-256 均未改变。个人仓库的两份 `trend.tsx` 和 Music 的 `musicTrend.tsx` 与上述安装包逐字节相同。两份 `ranking.tsx` 只多了字体和成员配色的导入与渲染差异，排序、日期与回放逻辑相同。个人仓库原有脚本元数据保持不变。

## 验证范围

| 测试 | 结果和边界 |
|---|---|
| Rust 离线测试 | 35 项通过。日期、时区、缺失与负变化、准确基准、月报校验、延迟更新、分页中断、重复视频、分类、合计、存储、过期、取消、限流、组织隔离、请求失效、单日观测和动作状态。`cargo fmt --check` 与 Clippy 的 `-D warnings` 通过。 |
| TypeScript 与 Rust 对照 | 48 项固定样例、14 组实采数据对照通过。Node 24.22.3 + TypeScript 5.9.3 直接加载本仓库两套 `ranking.tsx`，并取出 `trend.tsx` 的日期取样函数。测试总量、差值、同分、稀疏日期、名次变化、回放帧、条形比例、7/30 天切换、300/600/1800 秒过期边界、直播时长、听众日期、原创跨页去重和 Musicdex 分类。 |
| 既有 Scripting 回归 | 103 项通过。未改动脚本、测试、截图或 `scripting-repo.json`。 |
| 主机端 Android | 3 项真实 JNI 和格式测试，13 项 Robolectric 原生绘图模式 Compose 测试通过。覆盖来源专用空状态、刷新失败保留旧数据、跨页共享头像、搜索、1.6 倍字体、宽屏深色、屏幕阅读语义、图表操作及两个外部 Intent。 |
| Android 设备测试 | Android 9 上的 3 项 AndroidJUnitRunner 仪器测试全部通过。使用可调试 APK 和真实 Rust JNI 库。重建 Activity 时保留所选指标并可切回，导航覆盖 Now、Music、艺人和歌曲。实采缓存路径核对前后日期、两种排行进入趋势、逐点查数与四类歌曲。使用 ActivityMonitor 拦截两种官方 HTTPS ACTION_VIEW 及底栏入口，验证换曲后的视频 ID 和 URL 一致，没有加载外部媒体。 |
| 公开网络 | Rust 客户端实测 30 天频道历史、73 条听众序列、40 场日程、19 个官方发行条目、219 条歌曲站艺人索引。星街すいせい为 46 支原创 MV，共 603,488,037 次播放。日程数和观看数会随采集时间变化。 |

实采对照按 APK 的频道目录读取同一份观测缓存，最多保留各序列最近 62 个观测点供近月榜和基准日使用。Now 两个指标各查 7 天与 30 天总量榜、增量榜，Music 三个指标各查 30 天总量榜和增量榜。检查每个日期的频道名次、总量、差值、分数、升降、暂用昨日值标记、柱长比例，以及回放序列和每位艺人的日期、数值、相对首日差值。实采测试关注相同输入下算法的一致性，网络来源解析另作测试。

合成测试数据仅用于 `core/tests`、`core/examples/parity.rs`、`tools/parity.cjs` 及 Android 测试源集。使用合成数据的主机测试没有生成展示截图。截图中的榜单由公开来源实采，安装包不带这些观测值。

## 实拍与复核

云端主机的 Rust 采集器于 2026-12-26 从公开来源抓取元数据。模拟器无法直接访问全部来源。主机仅将实采统计和头像缓存导入专用测试设备上的可调试应用，再使用同签名的预览 APK 覆盖安装。原图与操作路径见[完整图集](screenshots/README.md)。

- [Now 排行](screenshots/now-rank.png)和[个人趋势](screenshots/now-trend.png)对应 2026-12-25。当天有 57 个频道上报播放数。星街すいせい的频道总播放为 1,450,327,216。榜单相对 7 天前的 1,869,221,763 次，变化为 −418,894,547 次。趋势相对 11 月 26 日的 1,843,909,747 次，变化为 −393,582,531 次。保留来源的负变化，不推测原因。
- [Music 排行](screenshots/music-rank.png)和[个人趋势](screenshots/music-trend.png)对应 2026-12-24。73 个频道有听众记录。该艺人的每月听众为 976,173，相对 11 月 24 日的 816,543 人增加了 159,630 人。趋势图共展示 11 次实测，包括 30 天前的基准点。虚线只跨越缺失日期。[回放中的排名变化](screenshots/music-replay.png)显示第 8 期（12 月 18 日）第 5 名较上一期上升 1 位。
- [原创](screenshots/music-songs.png) · [翻唱](screenshots/music-cover.png) · [歌回](screenshots/music-karaoke.png) · [全部](screenshots/music-all.png)。在已采集的该艺人 156 条记录中，46 条原创、73 条翻唱、30 场歌回，另有 7 条分类不明，只保留在「全部」。
- [原创播放总量](screenshots/music-originals.png)覆盖 2026-12-26 实采完整的 62 个频道。[首次观测](screenshots/music-single.png)显示绝对值。[历史不足](screenshots/music-empty.png)不生成 30 天增量。
- [播放选项](screenshots/play-options.png)和[选曲栏](screenshots/mini-player.png)记录同一曲目。已检查翻页、换曲、收起、跨页保留及关闭。缩略图服务在该网络下不可用，界面使用程序绘制的唱片图标。未下载或播放受保护音乐。

## 复现

按[构建说明](README.md)准备环境。从仓库根目录开始。

```bash
# 核心、真实网络和跨语言对照
cd android/core
cargo fmt --check
cargo clippy --locked --all-targets -- -D warnings
cargo test --locked --all-targets
cargo test --locked --test public -- --ignored --nocapture
cd ../..
tsdir="$(mktemp -d)"
npm install --prefix "$tsdir" typescript@5.9.3
export NODE_PATH="$tsdir/node_modules"
node --test --test-concurrency=1 tests/*.cjs
node --test android/tools/parity.cjs

# 构建、主机测试和静态检查
cd android
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug :app:assemblePreview
./tools/verify-apk.sh app/build/outputs/apk/preview/app-preview.apk
```

### 在专用模拟器上运行

以下命令只在选定的测试设备上运行。未配置缓存时，设备测试中的实采数据路径会跳过。指定 `publicCache=true` 时，应先准备可用的公开缓存。代码使用相同的元数据解析器和缓存结构，不通过 WebView 加载数据。

```bash
# 在 android/ 目录，替换为 adb devices 返回的专用模拟器编号
serial=emulator-5554
adb -s "$serial" install -r app/build/outputs/apk/debug/app-debug.apk
adb -s "$serial" install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s "$serial" shell am instrument -w dev.roy.vtuber.test/androidx.test.runner.AndroidJUnitRunner

# 可选，在允许访问公开站点的主机采集测试缓存
cache_dir="$(mktemp -d)"
(cd core && cargo run --locked --example public_cache -- "$cache_dir" --include-originals)
(cd core && cargo run --locked --example public_art -- "$cache_dir")
VTUBER_PUBLIC_CACHE="$cache_dir" node --test tools/parity.cjs
python3 tools/seed-emulator.py "$serial" "$cache_dir"
adb -s "$serial" shell am instrument -w -e publicCache true dev.roy.vtuber.test/androidx.test.runner.AndroidJUnitRunner

# 使用相同测试证书升级为不可调试的预览 APK
apk=app/build/outputs/apk/preview/app-preview.apk
adb -s "$serial" install -r "$apk"
adb -s "$serial" shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n dev.roy.vtuber/.MainActivity
path="$(adb -s "$serial" shell pm path dev.roy.vtuber | tr -d '\r' | sed 's/^package://')"
adb -s "$serial" pull "$path" "$cache_dir/installed.apk"
cmp "$apk" "$cache_dir/installed.apk"
adb -s "$serial" exec-out screencap -p > "$cache_dir/screen.png"
```

这里给出的是通用的 ADB 截图命令。本组模拟器也使用了 `adb -s "$serial" emu screenrecord screenshot /absolute/path/screen.png` 保存原始画面，未添加边框或替换界面元素。读取页大小可用 `adb -s "$serial" shell getconf PAGE_SIZE`，旧系统可用 `adb -s "$serial" shell 'grep -m1 KernelPageSize /proc/self/smaps'`。Android 设备上的实际库架构可在 `adb -s "$serial" shell dumpsys package dev.roy.vtuber` 的 `primaryCpuAbi` 字段查看。

`seed-emulator.py` 使用 `run-as`，仅能操作已安装可调试版本的专用模拟器。它会替换该测试环境的公开统计和图片缓存，不导入用户关注或密钥。采集器顺序请求并复用缓存。实时站点会变动，重新采集的数值不一定与这组截图一致。遇到限流请按网站要求等待。

## 发布后复核

从 [GitHub Release](https://github.com/hamletroyophelia/VTuber-Scripting/releases/tag/android-v0.1.0-preview) 顶部的 APK 入口下载测试包。发布标签 `android-v0.1.0-preview` 指向 `94ceb26`，干净源码来自 [`91d8fbd`](https://github.com/hamletroyophelia/VTuber-Scripting/tree/91d8fbda3b6426a41f1816b7aaba5d6778f80aa5)。两次提交只相差 `android/distribution/` 下的五个文件。

- Chrome 从公共发布页面下载的 APK 为 13,179,034 字节。它与版本标签下的 APK、发布前验过的 APK 以及设备回读的 `base.apk` 逐字节相同。证书和摘要见上表。
- 逐项访问发布说明中的 18 个地址，检查图片原始字节、安装链接锚点以及下载完整性。另下载 GitHub 自动生成的两种标签归档，均含全部 30 张原图和五个发布文件。原有 Scripting 的 `main.zip` 链接有效，主分支不含 APK。
- [单独下载的源码 ZIP](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.0-preview/android/distribution/VTuber-Now-Music-0.1.0-preview-source.zip) 解压后有 242 个文件，逐一与发布源码提交比较。在新目录使用本地已缓存依赖构建，85 个 Gradle 任务全数执行。两份 APK 都通过签名和 16 KB 对齐检查。116 个条目的名称、顺序、数据与偏移均相同。签名块前后的文件内容分别逐字节相同，8,192 字节的签名块存在差异。
- 在下载版源码上重跑 35 项 Rust 离线测试、1 项公开站点测试、62 项 TypeScript 与 Rust 对照、103 项 Scripting 回归和 16 项 Android 主机测试，全部通过。公开日程此时为 41 条。Lint 仍是 0 个错误和 2 个警告。
- Android 9 从已发布的下载包覆盖安装后，通过启动器进入 Now，切换视频播放并打开艺人趋势。确认当前值与此前实拍一致。
- 在 Android 8.0（API 26，`OSR1.180418.004`，x86_64，4 KB 页）重新使用 Chrome 下载的 APK，在 480 × 960、240 dpi 的模拟器验证最低支持版本。`pm path` 回读的文件与下载包一致。冷启动时没有导入缓存。无法连接公开站点时显示空榜，重试后进入加载状态，点停止后保留已核实的记录。UI Automator 在当前视口读到「无法连接数据源，请检查网络」与「重试」。错误栏重试按钮是 72 × 72 px（48 × 48 dp）。
- 使用同签名调试版本导入同一批 154 个公开缓存文件后，重新安装并回读浏览器下载的预览版，哈希仍相同。Now 视频播放榜首的读屏描述包含「第1名，星街すいせい，视频播放1,450,327,216，7天变化−418,894,547」。打开两张榜的首行，分别看到频道播放量 1,450,327,216 与每月听众 976,173。

### 最低支持版本的实拍

此处的补充原图来自 320 dp 宽的 Android 8.0 模拟器，独立于首发版的 [30 张截图](screenshots/README.md)。

| 首次启动无法联网 | 点击重试 | 停止更新后 |
|:---:|:---:|:---:|
| [<img src="verification/android8-offline.png" width="192" alt="连接失败，榜单为空">](verification/android8-offline.png) | [<img src="verification/android8-retrying.png" width="192" alt="重试，正在读取排行">](verification/android8-retrying.png) | [<img src="verification/android8-cancel.png" width="192" alt="手动停止，暂时无可用记录">](verification/android8-cancel.png) |

| Now 视频播放 | Now 个人趋势 | Music 每月听众 | Music 个人趋势 |
|:---:|:---:|:---:|:---:|
| [<img src="verification/android8-now-rank.png" width="185" alt="频道播放排行">](verification/android8-now-rank.png) | [<img src="verification/android8-now-trend.png" width="185" alt="星街すいせい的频道播放">](verification/android8-now-trend.png) | [<img src="verification/android8-music-rank.png" width="185" alt="每月听众排行">](verification/android8-music-rank.png) | [<img src="verification/android8-music-trend.png" width="185" alt="星街すいせい的每月听众">](verification/android8-music-trend.png) |

### 从终端核对下载

在同一个空目录中执行。`SHA256SUMS` 包含四项。以下命令只下载并检查 APK。

```bash
base="https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.0-preview/android/distribution"
apk="VTuber-Now-Music-0.1.0-preview.apk"
curl --fail --location --output "$apk" "$base/$apk"
curl --fail --location --output SHA256SUMS "$base/SHA256SUMS"
awk -v file="$apk" '$2==file' SHA256SUMS | sha256sum --check -
```

macOS 可将最后的 `sha256sum --check -` 换成 `shasum -a 256 -c -`。校验值用于发现下载损坏，签名证书另用 `apksigner` 核对。

<a id="compact"></a>
## 窄屏排版修正

以下结果对应发布后的[窄屏修正提交 `534e760`](https://github.com/hamletroyophelia/VTuber-Scripting/tree/534e760afc8b502323feb488a1f16c7b8bdb63df)。上面的 `android-v0.1.0-preview` 标签、下载文件和哈希保持原样。要复现首发版请用发布说明中的独立源码 ZIP。

1. 在同一台 Android 8.0 模拟器上，首发包的 Music 标题只显示了「VTuber M…」。Now 的「7 天变化」中，最后一个字单独换到了第二行。
2. 新增四项 320 dp 回归测试。其中两项在旧实现上能复现问题。首发包分别让「最新记录 · 30 天变化」和 1.6 倍字号下的「正在回放 · 7 天变化」占了两行。现在按可用宽度缩短标题和日期说明。日期旁无法并排放下三个 48 dp 按钮时，按钮整体移到下一行。
3. [Compose 测试](app/src/test/java/dev/roy/vtuber/ComposeTest.kt)核对标题、日期、变化说明的实际行数、可见字符、行边界和省略标记，并触发播放、暂停与下一期。歌曲行按字段换行，避免播放数字和单位分开。入榜人数和筛选菜单也分组排列。主机测试共 20 项通过，包含 17 项 Compose 和 3 项 JNI。Lint 仍为 0 个错误和 2 个警告。
4. [合入同期的 iOS 标签页和图片预览改动](https://github.com/hamletroyophelia/VTuber-Scripting/tree/e1ab13b9c65da6b168f11263d720064130d51683)后，Scripting 测试从首发版的 103 项增加到 112 项，全数通过。对照两份 TypeScript 脚本的 62 项测试也全部通过。
5. 在 Android 8.0 上启用实采缓存，使用调试构建运行 AndroidJUnitRunner。页面重建、跨页面导航、榜单与分类及播放跳转三项设备测试全部通过。最后一项使用系统 ActivityMonitor 捕获两种外部跳转，校验官方域名和所选视频 ID，未获取媒体。带起始秒数的链接另在主机测试中核对。
6. 使用相同测试证书，将主分支的 `assemblePreview` 安装到上述 Android 8.0 模拟器。APK 通过验签、16 KB ZIP 和 ELF 对齐检查，设备回读与安装文件逐字节相同。与首发版的 116 个归档项目逐项比较，只有 `classes.dex` 和 `assets/dexopt/` 下的两份配置文件发生变化。原生库、频道目录和其余文件未变。此构建仅用于本轮窄屏验证，版本代码仍为 1，文件摘要为 `855de488091ebca6659c1d967cca517b572e54dbd30259e5f459c67d44659eac`。

| 修正后 Now | 修正后 Music | 分类与播放次数 | 1.6 倍字号 |
|:---:|:---:|:---:|:---:|
| [<img src="verification/compact-now.png" width="185" alt="Now 标题、视频播放与回放日期">](verification/compact-now.png) | [<img src="verification/compact-music.png" width="185" alt="Music 标题与 30 天变化同屏">](verification/compact-music.png) | [<img src="verification/compact-songs.png" width="185" alt="歌曲播放次数与单位同一行">](verification/compact-songs.png) | [<img src="verification/compact-large.png" width="185" alt="大字号下的统计范围与回放操作">](verification/compact-large.png) |

在 1.6 倍字号下，[向上滚动查看完整榜单行](verification/compact-large-list.png)。UI Automator 读取到「第1名，星街すいせい，每月听众976,173，30天变化+159,630」。上一期、回放按钮和两个筛选按钮的可点击区域高度均为 72 px（48 dp）。


## 尚未覆盖

- 尚未在实体 ARM64 手机上实测。模拟器采用 CPU 转译，Android 15 初次启动时系统组件曾出现无响应提示，不据此估计真实设备性能。
- 没有个人 Holodex 密钥，未实测需要授权的额外组织、场次、时长和 Musicdex 接口。覆盖了离线解析、分页、失败与密钥隔离测试。公开元数据依赖来源的可用性和格式，未验证全部来源从 Android 终端端到端联网更新。
- 官方播放入口的验证止于系统 Intent。未登录第三方服务、播放或下载媒体。图表无障碍操作有自动测试，仍需在实体设备上结合 TalkBack 和外接键盘进行人工评估。

[界面评审及参考](REFERENCES.md) · [数据使用与隐私](PRIVACY.md) · [Android 16 KB 文档](https://developer.android.com/guide/practices/page-sizes) · [apksigner](https://developer.android.com/tools/apksigner)
