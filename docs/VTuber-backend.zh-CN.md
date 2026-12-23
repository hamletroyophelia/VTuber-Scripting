# VTuber Now / VTuber Music 后端检查

面向维护与手工排障，按当前源码梳理。两脚本独立发布，功能边界保持清楚：Now 负责直播、预告、回放、视频和切片，Music 负责音乐、歌单和播放队列。本文不记录密钥、账号数据或绝对路径。

## 数据流与缓存

| 功能 | 来源与协议 | 缓存和保存范围 |
|---|---|---|
| Now 直播、预告 | Holodex API v2 `/live`，HTTPS JSON，按组织查询；失败时 Hololive 回退官方 Holodule 日程 | 直播/预告保存在按组织区分的共享 Storage，非强制刷新 55 秒内复用。直播最多读 offset 0–200、每页 50 条。Widget 从共享数据筛选，更新时间在过去 30 分钟内才把直播视作新鲜。 |
| Now 回放、投稿、切片和关注动态 | Holodex `/videos` 与 `/channels/{id}/clips` JSON；YouTube 公开频道、搜索 HTML 和 RSS；详情 oEmbed JSON | 归档单页内存复用 5 分钟，最多 8 页。媒体页内存最多 16 页，持久化至多 6 份非搜索列表元数据，每份至多 150 项，恢复数据 24 小时有效。成员频道回放和视频按最新排序、无搜索且无首屏内容时，主请求等待 3 秒或失败后尝试同频道 YouTube 公开页，预览缓存 60 秒。成员列表请求限时 12 秒。成员频道分页每次最多 2 页并按原始响应条数推进。切片关系按类型 45 秒或 5 分钟重查，陈旧关系最长保留 30 分钟，合计受 48 项/1500 行限制。YouTube oEmbed 只保留最近 80 条内存项。 |
| Now 频道资料与统计 | Holodex 频道目录/资料 JSON；DigitalCreators 频道页 HTML；Playboard 同接页 HTML；Holodex 回放分页 | 频道目录 24 小时，频道详情 6 小时且最多 40 条。DigitalCreators 每频道至少间隔 12 小时回填订阅/播放日序列和近期上传。日序列完整保存在 Storage，按日合并；写入合并定时器约 1.2 秒，避免短时间连续整库写入，**不裁剪历史**。近期上传持久化按频道保存，运行期读取缓存最多 100 个频道。Playboard 数据 12 小时。Holodex 活跃统计完整值缓存 30 分钟、部分值 5 分钟；按时间范围翻页，组织最多 80 页、单频道最多 6 页，只有证实读全才标记完整。 |
| Music discovery、曲目、歌单和搜索 | Holodex API v2 中 Musicdex discovery、songs、playlists、radio、Elasticsearch 路由；HTTPS JSON，搜索用 NDJSON body | discovery/列表一般 10 分钟新鲜，持久缓存最多保留 7 天、索引最多 18 项，运行期 Map 另有上限。仅有效曲目结构可恢复。搜索词与分页结果只在内存保留 10 分钟、最多 24 项。电台不持久缓存，歌单曲目最多缓存 300 首。艺人目录按组织缓存 24 小时。 |
| Music 发行、榜单与统计 | hololive 官方站 HTML；Apple iTunes JSON；Spotify/Kworb 页面；Mora 年度榜；Hololive Spotify Stats JSON；VTuber Chart Log 页面；YouTube 公开频道横幅 | 首页 Page 有 `at` 时间，15 分钟触发刷新，失败保留旧内容并提示。榜单 6 小时，成员目录 24 小时。Spotify 月听众 1 天，Chart Log 艺人目录 7 天，原创曲日累计按次更新。频道横幅成功缓存 1 天，失败重试等待 30 分钟，最多 64 项。封面解析结果和部分发行详情为本地持久结果，未统一设 TTL。 |
| Widget、收藏与播放状态 | 各脚本自身 Storage 与 Widget 时间线 | Now Widget 只读当前组织共享流，预告过期后过滤，点击带视频及组织入参回到脚本。Music Widget 显示最近播放，空时回退收藏，曲目按 video ID 与起始秒定位。Music 收藏、最近播放、个人歌单、队列及播放位置是用户本地数据，不属于远端缓存。播放历史最多 100 首，队列历史最多 100 首。 |

### 认证、接口容错与翻页约定

- 两个 `dexClient.ts` 均从 Keychain 读取 Holodex Key，用 HTTPS `X-APIKEY` 请求头发送，拒绝重定向。Key 不写入 Storage 或文档。
- 429 读取 `Retry-After` 秒数或 HTTP 日期，无法解析时等 60 秒。坏 JSON 返回明确的格式错误。正常请求合并相同在途请求。Key 成功变更后清空合并队列并递增会话代号，旧 Key 请求完成时会被识别为过期结果。
- Holodex 请求有路径白名单、超时、状态和返回结构校验。401/403 区分站点挑战与 Key/权限问题。单页短响应不能一概视为总列表结束，分页按接口 `total`、原始条数、游标和去重进度判断。
- Music 搜索有 Elasticsearch 约 10,000 偏移限制，时间排序接近上限时用时间边界游标续读，并跳过边界重复项。
- Now 和 Music 解析第三方 HTML 的字段均依赖当时页面结构。站点改版、地区响应、反爬和缺字段会令解析失败。旧值可在部分页面保留，必须把失败、部分结果与确实无记录分开呈现。

## 重点风险与验证关注

1. **Now 趋势历史会持续增长。** `channelHistory.ts` 保留每日原始历史并整库合并保存，不做期限裁剪，保障完整趋势；大库写入量会随频道和时间累积。短时写入合并降低写频，但不能限制长期存储容量。需要观察真实容量与写入耗时，暂不应擅自删除历史。
2. **第三方 HTML 格式脆弱。** YouTube、DigitalCreators、Playboard、Spotify、Kworb、Chart Log 和官方站均需有代表性响应样本。解析结果缺失不应静默变成零或“没有内容”。
3. **有限分页达到上限时可能只有部分结果。** Now 直播 5 页、频道目录 20 页，Music 频道目录 20 页；Now 活动通过总量或空页确认完整，组织最多 80 页、单频道 6 页。需核对达到上限和无 total 的边界提示，避免把局部结果标成全量。
4. **Widget 更新由系统调度。** `Widget.reloadAll` 和时间线策略只提出刷新请求，不保证按设定分钟准点执行。需检查旧缓存、组织切换和启动参数跳转。
5. **Music 统计语义有来源边界。** 月听众是来源的最新快照，原创曲累计从成功采集时开始自建日序列，不代表完整历史播放量。缺失值不得补零。

## 手工验证步骤

1. 在 Now 和 Music 各自设置页面断开 Key，确认显示连接提示；配置有效 Key 后分别强制刷新，确认有数据且 Key 未出现在页面、日志和文档中。
2. 连续触发同一请求，确认合并在途请求。更换 Key 后再发起请求，确认旧会话结果不覆盖新会话。分别检查 429 的秒数、日期及缺失/异常 `Retry-After`，以及非 JSON 成功响应的格式错误。线上有密钥接口本轮未实测。
3. 验证缓存命中、过期、强制刷新和离线失败。Now 检查 55 秒直播缓存、24 小时目录、6 小时资料、12 小时统计回填；Music 检查首页 15 分钟、discovery 10 分钟、目录 24 小时、榜单 6 小时。失败时确认旧结果保留但不更新为新鲜时间。
4. 用接口样本手工走满页、短页有后续、空页、重复 ID、缺 total 和最早排序末端分页。Now 重点检查频道切片按原始条数推进及日序列同日合并。历史数据验证只追加/合并，不清空或裁剪。
5. 切换 Now 组织，核对共享键和 Widget 内容不串组织；确认过期预告隐藏、超 30 分钟直播不标新鲜、Widget 点击传入的视频及组织正确。系统可能延迟 Widget 重载。
6. Music 先播一首，再确认 Widget 最近播放优先；清空或无历史时回退收藏。验证队列恢复、上一首/下一首、位置仅匹配相同队列版本、video ID 与 start 秒不串曲。
7. 在 HTML 解析样本中覆盖字段缺失、实体编码、空列表、页面结构变更；比对 UI 对“失败”“部分结果”和“确实为空”的表达。

## 修复结果与验收状态

已复核最新修改：429 退避遵循 `Retry-After`，坏 JSON 有明确错误，Key 变更会使旧会话请求失效；分页读取增加结构和推进校验；Storage 恢复增加数据校验；Now 活动完整性、Widget 过期判断、Music 首页时间戳与刷新逻辑均按现状更新。Now 日历史仍完整保留，合并写与 Upload 运行期缓存上限分开说明。

2026-12-23 验收记录

- 两个脚本通过 TypeScript 类型检查。本地综合回归 46 项通过，包含 12 项接口与缓存测试。仓库收录这 12 项，安装 TypeScript 后在仓库根目录运行 `node --test --test-concurrency=1 tests/backend.cjs`。测试使用模拟响应和独立内存存储。
- 以脚本实际解析函数读取公开页面，Holodule 日程得到 36 条，hololive 音乐第一页得到 12 条。条数随发布时间变化。
- 带 Key 的线上接口、iPhone 和 WidgetKit 实机尚未验证。

## 源码入口

发布目录：`scripts/vtuber-now`、`scripts/vtuber-music`。关键模块名：Now 的 `dexClient`、`feed`、`archive`、`library`、`people`、`channelHistory`、`activity`、`player`、`related`、`widget`；Music 的 `dexClient`、`musicData`、`musicModel`、`playback`、`order`、`musicUI`、`index`、`catalogue`、`charts`、`musicTrend`、`channelArt`、`widget`。

成员列表补充回归可运行 `node --test --test-concurrency=1 tests/member-stall.cjs`，覆盖慢请求、双源超时、重试、切换分类及筛选隔离。
