# VTuber Now & Music

[中文](README.md) · [Android download](#android) · [Install Scripting editions](#install) · [Android screenshots](#android-gallery) · [Now](#now-gallery) · [Music](#music-gallery) · [Projects and components](#credits)

Replay channel rankings in **Now** and open an artist’s trend at a specific date. Switch to **Music** to explore monthly listeners, original music video views, covers and karaoke streams.

[![Android](https://img.shields.io/badge/Android-8.0%2B-16794B)](https://github.com/hamletroyophelia/VTuber-Scripting/releases/tag/android-v0.1.1-preview) [![Scripting](https://img.shields.io/badge/Scripting-iOS%20%C2%B7%20iPadOS%20%C2%B7%20macOS-1677D2)](https://scripting.fun/) [![Rust](https://img.shields.io/badge/Rust-Android%20core-8B452E)](android/core) ![TypeScript](https://img.shields.io/badge/TypeScript-TSX-3178C6) [![Holodex](https://img.shields.io/badge/Holodex-API%20v2-075985)](https://docs.holodex.net/)

| Feature | iOS, iPadOS and macOS · Scripting | Android · Rust + Compose |
|---|---|---|
| Entry points | Separate Now and Music scripts | One app with four destinations |
| Now rankings and trends | Subscribers, views, 7-day and 30-day changes, stream statistics | Channel totals, changes and replay. Stream statistics require Holodex |
| Music rankings and trends | Monthly listeners, total original MV views and 30-day changes | Same measures plus a separate follower series |
| Artists and songs | Profiles, releases, originals, covers, karaoke and all works | Cross-linked trends, song filters, releases, follows and recent selections |
| Live streams and playback | Schedule, archives, clips and foreground player | Live and upcoming events, persistent selection bar and official playback links |
| System features | Widgets, stream alerts and a Mac menu bar view, depending on platform | Adaptive navigation, system theme and dynamic colors on Android 12+. No widgets or notifications yet |

<a id="android"></a>
## Android preview

**[Download APK · 0.1.1-preview](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/distribution/VTuber-Now-Music-0.1.1-preview.apk)** · [SHA256SUMS](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/distribution/SHA256SUMS) · [Source and release notes](https://github.com/hamletroyophelia/VTuber-Scripting/releases/tag/android-v0.1.1-preview)

Version 0.1.1 improves rankings on 320 dp screens and at larger font sizes. Song rows keep view counts and units together. Install it directly over [0.1.0-preview](https://github.com/hamletroyophelia/VTuber-Scripting/releases/tag/android-v0.1.0-preview) to retain app data.

[Source ZIP](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/distribution/VTuber-Now-Music-0.1.1-preview-source.zip) · [Device screenshots](https://raw.githubusercontent.com/hamletroyophelia/VTuber-Scripting/refs/tags/android-v0.1.1-preview/android/distribution/VTuber-Now-Music-0.1.1-preview-screenshots.zip) · [Before and after](android/verification/0.1.1/README.md) · [Signature and upgrade checks](android/TESTING.md#preview-011). GitHub’s automatic tag archives also contain the APK under [android/distribution](https://github.com/hamletroyophelia/VTuber-Scripting/tree/android-v0.1.1-preview/android/distribution).

Requires Android 8.0 or newer on `arm64-v8a` or `x86_64`. Verify the SHA-256 checksum, then open the APK in the system installer. The preview uses Simplified Chinese UI and keeps original artist and song names. Package `dev.roy.vtuber` is signed with an Android Debug test certificate and has debugging disabled. An APK signed with another key cannot update it in place. Uninstalling erases local history.

The app needs a network connection on first use. Public Hololive sources work without a key. For additional organizations, stream statistics and more performances, enter your personal Holodex key in the top-right menu. The key stays in process memory. Original MV totals begin on the first complete collection. Missing dates stay empty.

<a id="android-gallery"></a>
### Android screenshots

**0.1.1-preview** running after an in-place upgrade on Android 8.0 x86_64 at 320 dp (480 × 960). The Rust client collected public metadata on the host. The cache persisted on the test emulator across the upgrade. No rankings ship with the APK.

| Now · channel views | Music · listeners | Songs and view counts | 1.6× font size |
|:---:|:---:|:---:|:---:|
| <a href="android/verification/0.1.1/now.png"><img src="android/verification/0.1.1/now.png" alt="Channel view ranks and date" width="194"></a> | <a href="android/verification/0.1.1/music.png"><img src="android/verification/0.1.1/music.png" alt="Monthly listeners and 30-day changes" width="194"></a> | <a href="android/verification/0.1.1/songs.png"><img src="android/verification/0.1.1/songs.png" alt="Song categories and view counts" width="194"></a> | <a href="android/verification/0.1.1/large.png"><img src="android/verification/0.1.1/large.png" alt="Larger date and filters" width="194"></a> |

**Earlier 0.1.0-preview captures** below are from Android 9 x86_64 at 720 × 1560. The emulator could not reach all sources directly and used the same public cache. A drawn record icon appears when artwork is unavailable.

| Now · channel views | Now · artist trend | Music · monthly listeners | Music · artist trend |
|:---:|:---:|:---:|:---:|
| <a href="android/screenshots/now-rank.png"><img src="android/screenshots/now-rank.png" alt="Now · channel views" width="208"></a> | <a href="android/screenshots/now-trend.png"><img src="android/screenshots/now-trend.png" alt="Now · artist trend" width="208"></a> | <a href="android/screenshots/music-rank.png"><img src="android/screenshots/music-rank.png" alt="Music · monthly listeners" width="208"></a> | <a href="android/screenshots/music-trend.png"><img src="android/screenshots/music-trend.png" alt="Music · artist trend" width="208"></a> |

| Originals and filters | Karaoke | Playback links | Mini player |
|:---:|:---:|:---:|:---:|
| <a href="android/screenshots/music-songs.png"><img src="android/screenshots/music-songs.png" alt="Originals and filters" width="208"></a> | <a href="android/screenshots/music-karaoke.png"><img src="android/screenshots/music-karaoke.png" alt="Karaoke" width="208"></a> | <a href="android/screenshots/play-options.png"><img src="android/screenshots/play-options.png" alt="Playback links" width="208"></a> | <a href="android/screenshots/mini-player.png"><img src="android/screenshots/mini-player.png" alt="Mini player" width="208"></a> |

[More screenshots](android/screenshots) · [Verification](android/TESTING.md) · [Design and component references](android/REFERENCES.md)

### Build from source

Use Linux or macOS with JDK 17, Rust 1.88+, Android SDK 35, Build Tools 35.0.0 and NDK 28.2.13676358. Set `JAVA_HOME` and `ANDROID_HOME`. See the [Android guide](android/README.md) for the SDK installation commands.

```bash
rustup target add aarch64-linux-android x86_64-linux-android
cd android
./gradlew :app:assemblePreview
./tools/verify-apk.sh app/build/outputs/apk/preview/app-preview.apk
```

Android reads public metadata from [DigitalCreators](https://digitalcreators.jp/), [Hololive Spotify Stats](https://holo-spotify-stats.jirikunes.eu/), [VTUBER CHART LOG](https://vtuber.lunaety.com/), official hololive pages and optionally [Holodex](https://docs.holodex.net/#section/LICENSE). Playback stays with the original platform. This is an independent project. Rights to images and works remain with their respective owners. Components keep their own licenses. There is no repository-wide license grant. [Data and caching](android/README.md#data) · [Privacy](android/PRIVACY.md#english) · [Android licenses](android/app/src/main/assets/third-party.txt) · [Scripting notices](THIRD_PARTY_NOTICES.md)

## Scripting for iOS, iPadOS and macOS

After installing [Scripting](https://scripting.fun/), get [VTuber Now](https://github.com/ScriptingApp/scripts/releases/latest/download/vtuber-now.scripting) and [VTuber Music](https://github.com/ScriptingApp/scripts/releases/latest/download/vtuber-music.scripting) from upstream. Versions checked on 26 December 2026 were Now 2.1.0 and Music 3.1.0. The independently maintained source folders, tags and original manual installation steps are preserved here. Local script versions may differ from upstream.

<a id="install"></a>
## Install

1. Install [Scripting](https://scripting.fun/), then download and extract the [repository ZIP](https://github.com/hamletroyophelia/VTuber-Scripting/archive/refs/heads/main.zip).
2. Create a project named after either script below. Copy the contents of its folder into the project root, including subfolders.
3. Run `index.tsx` and configure your data sources. Keep personal keys private.

| Script and guide | Folder | Features |
|---|---|---|
| [VTuber Now](scripts/vtuber-now/README.en.md) | `scripts/vtuber-now` | Streams, schedules, alerts and clips |
| [VTuber Music](scripts/vtuber-music/README.en.md) | `scripts/vtuber-music` | Karaoke, music videos, playlists and artist rankings |

Alerts require notification permission. New streams depend on system refreshes. Embedded YouTube playback is foreground-only under [Google’s player policies](https://developers.google.com/youtube/terms/developer-policies#i.-additional-prohibitions).

## Typography

The left column shows the previous type, the right shows the rounded update. Member names use a gradient based on each member’s color.

<p align="center">
  <a href="docs/typography/comparison.jpg"><img src="docs/typography/comparison.jpg" alt="Before and after in light and dark mode" width="380"></a>
  <a href="docs/typography/now-members.jpg"><img src="docs/typography/now-members.jpg" alt="VTuber Now member list" width="202"></a>
  <a href="docs/typography/music-player.jpg"><img src="docs/typography/music-player.jpg" alt="VTuber Music player" width="186"></a>
</p>

Scripting for Mac previews with sample data. The player preview shows layout only.

## Mac windows

At 800 points or wider, use the sidebar to browse alongside the current view. Press ⌘1–3 for Home, Following and Members in Now, or ⌘1–4 for Home, Artists, Library and Search in Music. Narrower windows switch to bottom navigation.

These Scripting for Mac previews show Members and Discover with sample data.

[![VTuber Now](docs/mac/now.jpg)](docs/mac/now.jpg)
[![VTuber Music](docs/mac/music.jpg)](docs/mac/music.jpg)

## Home Screen widgets

Now prioritizes member portraits and Music prioritizes cover art. Both widgets read local thumbnails first and use [Scripting UIImage](https://scriptingapp.github.io/guide/Utilities/UIImage) to retrieve and cache missing images. These layout previews use sample data in Scripting for Mac.

<p align="center">
  <a href="docs/widgets/now.jpg"><img src="docs/widgets/now.jpg" alt="VTuber Now" width="46%"></a>
  <a href="docs/widgets/music.jpg"><img src="docs/widgets/music.jpg" alt="VTuber Music" width="46%"></a>
</p>

<a id="now-gallery"></a>
## VTuber Now Screenshots

Mac previews use some sample data. Player images illustrate layout only.

| Home | Live now | Upcoming |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-now/screenshots/0.jpg"><img src="scripts/vtuber-now/screenshots/0.jpg" width="256" alt="Home"></a> | <a href="scripts/vtuber-now/screenshots/1.jpg"><img src="scripts/vtuber-now/screenshots/1.jpg" width="256" alt="Live now"></a> | <a href="scripts/vtuber-now/screenshots/2.jpg"><img src="scripts/vtuber-now/screenshots/2.jpg" width="256" alt="Upcoming"></a> |

| Trending | Archives | Videos |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-now/screenshots/3.jpg"><img src="scripts/vtuber-now/screenshots/3.jpg" width="256" alt="Trending"></a> | <a href="scripts/vtuber-now/screenshots/4.jpg"><img src="scripts/vtuber-now/screenshots/4.jpg" width="256" alt="Archives"></a> | <a href="scripts/vtuber-now/screenshots/5.jpg"><img src="scripts/vtuber-now/screenshots/5.jpg" width="256" alt="Videos"></a> |

| Translated clips | Search | Stream details |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-now/screenshots/6.jpg"><img src="scripts/vtuber-now/screenshots/6.jpg" width="256" alt="Translated clips"></a> | <a href="scripts/vtuber-now/screenshots/7.jpg"><img src="scripts/vtuber-now/screenshots/7.jpg" width="256" alt="Search"></a> | <a href="scripts/vtuber-now/screenshots/8.jpg"><img src="scripts/vtuber-now/screenshots/8.jpg" width="256" alt="Stream details"></a> |

| Following | Members | Member profile |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-now/screenshots/9.jpg"><img src="scripts/vtuber-now/screenshots/9.jpg" width="256" alt="Following"></a> | <a href="scripts/vtuber-now/screenshots/10.jpg"><img src="scripts/vtuber-now/screenshots/10.jpg" width="256" alt="Members"></a> | <a href="scripts/vtuber-now/screenshots/11.jpg"><img src="scripts/vtuber-now/screenshots/11.jpg" width="256" alt="Member profile"></a> |

| Subscribers | Channel trend | Video views |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-now/screenshots/12.jpg"><img src="scripts/vtuber-now/screenshots/12.jpg" width="256" alt="Subscribers"></a> | <a href="scripts/vtuber-now/screenshots/13.jpg"><img src="scripts/vtuber-now/screenshots/13.jpg" width="256" alt="Channel trend"></a> | <a href="scripts/vtuber-now/screenshots/14.jpg"><img src="scripts/vtuber-now/screenshots/14.jpg" width="256" alt="Video views"></a> |

| View growth | Stream count | Stream hours |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-now/screenshots/15.jpg"><img src="scripts/vtuber-now/screenshots/15.jpg" width="256" alt="View growth"></a> | <a href="scripts/vtuber-now/screenshots/16.jpg"><img src="scripts/vtuber-now/screenshots/16.jpg" width="256" alt="Stream count"></a> | <a href="scripts/vtuber-now/screenshots/17.jpg"><img src="scripts/vtuber-now/screenshots/17.jpg" width="256" alt="Stream hours"></a> |

<a id="music-gallery"></a>
## VTuber Music Screenshots

| Discover | Annual downloads | Release details |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/0.jpg"><img src="scripts/vtuber-music/screenshots/0.jpg" width="256" alt="Discover"></a> | <a href="scripts/vtuber-music/screenshots/1.jpg"><img src="scripts/vtuber-music/screenshots/1.jpg" width="256" alt="Annual downloads"></a> | <a href="scripts/vtuber-music/screenshots/2.jpg"><img src="scripts/vtuber-music/screenshots/2.jpg" width="256" alt="Release details"></a> |

| Artists | Artist profile | Followers |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/3.jpg"><img src="scripts/vtuber-music/screenshots/3.jpg" width="256" alt="Artists"></a> | <a href="scripts/vtuber-music/screenshots/4.jpg"><img src="scripts/vtuber-music/screenshots/4.jpg" width="256" alt="Artist profile"></a> | <a href="scripts/vtuber-music/screenshots/5.jpg"><img src="scripts/vtuber-music/screenshots/5.jpg" width="256" alt="Followers"></a> |

| Monthly listeners | Artist trend | Listener growth |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/6.jpg"><img src="scripts/vtuber-music/screenshots/6.jpg" width="256" alt="Monthly listeners"></a> | <a href="scripts/vtuber-music/screenshots/7.jpg"><img src="scripts/vtuber-music/screenshots/7.jpg" width="256" alt="Artist trend"></a> | <a href="scripts/vtuber-music/screenshots/8.jpg"><img src="scripts/vtuber-music/screenshots/8.jpg" width="256" alt="Listener growth"></a> |

| Original song plays | Explore artists | Search results |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/9.jpg"><img src="scripts/vtuber-music/screenshots/9.jpg" width="256" alt="Original song plays"></a> | <a href="scripts/vtuber-music/screenshots/10.jpg"><img src="scripts/vtuber-music/screenshots/10.jpg" width="256" alt="Explore artists"></a> | <a href="scripts/vtuber-music/screenshots/11.jpg"><img src="scripts/vtuber-music/screenshots/11.jpg" width="256" alt="Search results"></a> |

| Favorites | Recently viewed | My music |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/12.jpg"><img src="scripts/vtuber-music/screenshots/12.jpg" width="256" alt="Favorites"></a> | <a href="scripts/vtuber-music/screenshots/13.jpg"><img src="scripts/vtuber-music/screenshots/13.jpg" width="256" alt="Recently viewed"></a> | <a href="scripts/vtuber-music/screenshots/14.jpg"><img src="scripts/vtuber-music/screenshots/14.jpg" width="256" alt="My music"></a> |

| Playlist | Player | Up next |
|:---:|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/15.jpg"><img src="scripts/vtuber-music/screenshots/15.jpg" width="256" alt="Playlist"></a> | <a href="scripts/vtuber-music/screenshots/16.jpg"><img src="scripts/vtuber-music/screenshots/16.jpg" width="256" alt="Player"></a> | <a href="scripts/vtuber-music/screenshots/17.jpg"><img src="scripts/vtuber-music/screenshots/17.jpg" width="256" alt="Up next"></a> |

| Mini player | Playback queue |
|:---:|:---:|
| <a href="scripts/vtuber-music/screenshots/18.jpg"><img src="scripts/vtuber-music/screenshots/18.jpg" width="256" alt="Mini player"></a> | <a href="scripts/vtuber-music/screenshots/19.jpg"><img src="scripts/vtuber-music/screenshots/19.jpg" width="256" alt="Playback queue"></a> |

<a id="credits"></a>
## Projects and components

Channel, stream and video data by [Holodex](https://holodex.net/) · [HolodexNet/Holodex](https://github.com/HolodexNet/Holodex) · [API terms and disclaimer](https://docs.holodex.net/). These scripts are independent and unofficial.

Music schema reference [HolodexNet/Musicdex](https://github.com/HolodexNet/Musicdex) ([Apache 2.0](https://github.com/HolodexNet/Musicdex/blob/dev/LICENSE)). Member color sources include [risbi0 / Hololive](https://github.com/risbi0/Hololive-Production-Livestream-Activity-Statistics/blob/main/data/details.csv) · [Nijisanji Wiki](https://wikiwiki.jp/nijisanji/カラーコードまとめ).

The Scripting TSX players draw on the following interaction and caching designs.

| Script | Project | Component | Reference | License |
|---|---|---|---|---|
| Now · Music | [emoonadev/Spool](https://github.com/emoonadev/Spool) | [`ArtworkCache`](https://github.com/emoonadev/Spool/blob/develop/Sources/Core/ArtworkCache.swift) | Memory and disk artwork caching | [MIT](THIRD_PARTY_NOTICES.md#emoonadev) |
| Music | [barisozgenn/YoutubeMusicClone-SwiftUI-UIKit](https://github.com/barisozgenn/YoutubeMusicClone-SwiftUI-UIKit) | [`MusicBottomSheetController`](https://github.com/barisozgenn/YoutubeMusicClone-SwiftUI-UIKit/blob/e3f217ff4b6d78325a037026704c63e34d42e6a1/YoutubeMusicCloneUIKit/YoutubeMusicCloneUIKit/Controllers/Music/MusicBottomSheetController.swift) | Bottom sheet and playback slider | No license file found |
| Music | [f728743/AppleMusicStylePlayer](https://github.com/f728743/AppleMusicStylePlayer) | [`ExpandableNowPlaying`](https://github.com/f728743/AppleMusicStylePlayer/blob/a0b5631417dec05d092c3c61df4679ed361743bf/AppleMusicStylePlayer/NowPlaying/ExpandableNowPlaying.swift) | Artwork scaling and velocity-based snapping | [MIT](THIRD_PARTY_NOTICES.md#f728743) |
| Music | [alecdoconnor/Apple-Music-Replica](https://github.com/alecdoconnor/Apple-Music-Replica) | [`ContainerViewController`](https://github.com/alecdoconnor/Apple-Music-Replica/blob/0227bf0cb27fcbf039ebaa5b6d1817b0c4987f16/AppleMusicDemo/ContainerViewController.swift) | Interactive mini-to-full player transition | No license file found |
| Now | [SwiftLogic/YoutubeVideoPlayer](https://github.com/SwiftLogic/YoutubeVideoPlayer) | [`VideoPlayerView`](https://github.com/SwiftLogic/YoutubeVideoPlayer/blob/b39f838e8ecdc2591fd4c64776140a104a4cdf13/YoutubeVideoPlayer/YoutubeVideoPlayer/HomeScreen/Views/VideoPlayerView.swift) | Video resizing and docking | [MIT](THIRD_PARTY_NOTICES.md#swiftlogic) |
| Now | [agisrh/youtube-clone-swiftui](https://github.com/agisrh/youtube-clone-swiftui) | [`HomeView`](https://github.com/agisrh/youtube-clone-swiftui/blob/2a91c7de0d4c7104ce8564da94c13abc42c47986/youtube/Views/HomeView.swift) | Video feed and thumbnail layout | [MIT](THIRD_PARTY_NOTICES.md#agisrh) |

The bottom bar uses Scripting glass effects and a masked enlargement of the tab icons and labels. Design references include [lirummirul/CustomTabBar](https://github.com/lirummirul/CustomTabBar) and [IchimTeodor/LiquidGlassTabBar](https://github.com/IchimTeodor/LiquidGlassTabBar). No external shader is bundled.
