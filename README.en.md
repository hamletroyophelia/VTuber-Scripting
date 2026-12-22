# VTuber Scripting

[中文](README.md) · English

Two independently installed [Scripting](https://scripting.fun/) scripts for iPhone, iPad and Mac: [VTuber Now](scripts/vtuber-now/README.md) follows streams, schedules, videos and clips; [VTuber Music](scripts/vtuber-music/README.md) explores artists, releases, music and charts.

![VTuber Now](scripts/vtuber-now/screenshots/0.jpg) ![VTuber Music](scripts/vtuber-music/screenshots/0.jpg)

## Installation

1. Install Scripting, download and extract the [repository ZIP](https://github.com/hamletroyophelia/VTuber-Scripting/archive/refs/heads/main.zip).
2. Create a project named VTuber Now or VTuber Music in Scripting. Copy all contents of the corresponding folder under `scripts/` into the project root, retaining subdirectories.
3. Run `index.tsx` and configure your own data sources within the script. Never post personal keys in public reports.

Now notifications require system permission; discovery of new schedules and live starts depends on refreshing. Music availability depends on the source and region. Embedded YouTube playback works only in the foreground; see the [Music guide](scripts/vtuber-music/README.md).

Special thanks to the [Holodex](https://holodex.net/) team and community for their data and [API](https://docs.holodex.net/). These independent scripts are unofficial and are not affiliated with Holodex.
