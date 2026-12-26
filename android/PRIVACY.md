# Android 隐私说明 / Privacy

生效于 2026-12-26，适用于 `dev.roy.vtuber` 的 Android 预览版。iOS、iPadOS 和 macOS 脚本各有自己的配置和存储方式。

## 本地记录

- 设备会在应用私有目录保存所选组织、关注、最近 100 条选曲、公开统计历史、曲目和发行元数据、频道以及日程缓存。选择一首歌会写入最近记录，这不能证明歌曲已经播放。搜索按本机已有名称、别名和频道 ID 过滤。
- 可在艺人页清除最近选曲，在艺人详情取消关注。在 Android 设置中清除应用存储或卸载会删除所有本地数据，含自行累积的原创播放历史。应用关闭了 Android 自动备份。
- 图片按需缓存。新图写入时清理超过 14 天、超出 240 张或总计超过 24 MiB 的旧图。可用性和更新间隔见[数据说明](README.md#data)。历史统计不会因普通刷新过期而自动清空。
- 应用没有自营账号服务、广告、使用分析、跨设备同步或第三方崩溃上报。不会向项目维护者上传个人记录。不请求麦克风、联系人、位置或共享文件访问权限。

## 请求发往哪里

应用直接通过 HTTPS 请求 [DigitalCreators](https://digitalcreators.jp/)、[Hololive Spotify Stats](https://holo-spotify-stats.jirikunes.eu/)、[VTUBER CHART LOG](https://vtuber.lunaety.com/)、[hololive production](https://hololive.hololivepro.com/) 和[官方日程](https://schedule.hololive.tv/)的公开元数据。按页面需要从官方站点、Holodex 或 `i.ytimg.com` 请求图片。各来源可看到 IP、请求时间、应用标识及所访问的组织、频道、艺人或作品 ID。关注可能影响刷新顺序。各服务按自己的政策处理请求。

**Holodex 为可选项。** 提交个人 API 密钥后，应用通过 `X-APIKEY` 请求头直接向 `https://holodex.net/api/v2/` 请求名单、直播、已结束场次和 Musicdex 作品信息。仅在当前进程内持有密钥，不写入应用文件或 URL。可在「组织与数据源」清除密钥，结束进程也会清除。已发出的请求可能仍在完成。清除密钥会停止新授权请求，已保存的公开历史仍留在设备上。撤销密钥请访问 [Holodex](https://holodex.net/)。参阅其 [API 许可与免责声明](https://docs.holodex.net/#section/LICENSE)。

点击外部入口时，Android 将网址交给相应的应用或浏览器。网址可能包括视频、频道、艺人 ID 和起始秒。账号、权限、播放记录和地区规则由相应平台管理。应用不会下载音频、提取音轨或读取外部播放状态。

如有隐私问题可通过[项目联系入口](https://github.com/hamletroyophelia/VTuber-Scripting/issues)反馈。公开反馈请勿附带密钥、私人记录或含个人信息的截图。

## English

Effective 26 December 2026 for the Android preview, package `dev.roy.vtuber`. The Scripting editions have separate settings and storage.

- The app stores the selected organization, follows, up to 100 recent selections, public observations, metadata, schedules and images in its private directory. A selection does not indicate playback. Search runs locally. You can clear selections in Artists and unfollow individual artists. Clearing app storage or uninstalling removes all local data, including accumulated history. Android auto backup is disabled.
- New image writes prune entries older than 14 days or beyond 240 files and 24 MiB in total. Historical observations survive normal refresh expiry. The app runs no account service, ads, analytics, cloud sync or crash reporting. It does not upload your private records to the maintainer.
- HTTPS requests go directly to the [listed metadata providers](README.md#data) and image hosts on the official hololive site, Holodex and `i.ytimg.com`. Providers can see the source IP, request time, client identifier and requested organization, channel, artist or work. Follows can change the order of requests. Each service applies its own policies.
- A personal Holodex API key is optional. The app uses it only in the `X-APIKEY` header on Holodex v2 requests for channels, streams, past events and Musicdex metadata. The key remains in process memory only. Clear it in the sources sheet or end the process. Requests already in progress may finish. Cached public records remain on the device. To revoke the key, visit [Holodex](https://holodex.net/). Its [API license and warranty disclaimer](https://docs.holodex.net/#section/LICENSE) apply.
- Tapping an external link hands a URL, sometimes containing a video, artist or channel ID and a start time, to an app or browser. The provider handles accounts, availability, playback and history. This app does not download recordings or read external playback state.
- Reach the maintainer through the [project](https://github.com/hamletroyophelia/VTuber-Scripting/issues). Never include secrets or private records in public reports.
