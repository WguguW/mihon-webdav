<div align="center">

<a href="https://mihon.app">
    <img src="./.github/assets/logo.png" alt="Mihon logo" title="Mihon logo" width="80"/>
</a>

# Mihon [App](#)

### Full-featured reader
Discover and read manga, webtoons, comics, and more – easier than ever on your Android device.

[![Discord server](https://img.shields.io/discord/1195734228319617024.svg?label=&labelColor=6A7EC2&color=7389D8&logo=discord&logoColor=FFFFFF)](https://discord.gg/mihon)
[![GitHub downloads](https://img.shields.io/github/downloads/mihonapp/mihon/total?label=downloads&labelColor=27303D&color=0D1117&logo=github&logoColor=FFFFFF&style=flat)](https://mihon.app/download)

[![CI](https://img.shields.io/github/actions/workflow/status/mihonapp/mihon/build.yml?labelColor=27303D)](https://github.com/mihonapp/mihon/actions/workflows/build_push.yml)
[![License: Apache-2.0](https://img.shields.io/github/license/mihonapp/mihon?labelColor=27303D&color=0877d2)](/LICENSE)
[![Translation status](https://img.shields.io/weblate/progress/mihon?labelColor=27303D&color=946300)](https://hosted.weblate.org/engage/mihon/)

## Download

[![Mihon Stable](https://img.shields.io/github/release/mihonapp/mihon.svg?maxAge=3600&label=Stable&labelColor=06599d&color=043b69)](https://mihon.app/download)
[![Mihon Beta](https://img.shields.io/github/v/release/mihonapp/mihon-preview.svg?maxAge=3600&label=Beta&labelColor=2c2c47&color=1c1c39)](https://mihon.app/download)

*Requires Android 8.0 or higher.*

## Features

<div align="left">

* Local reading of content.
* A configurable reader with multiple viewers, reading directions and other settings.
* Tracker support: [MangaBaka](https://mangabaka.org), [MyAnimeList](https://myanimelist.net/), [AniList](https://anilist.co/), [Kitsu](https://kitsu.app/), [MangaUpdates](https://mangaupdates.com), [Shikimori](https://shikimori.one), [Bangumi](https://bgm.tv/), and [Hikka](https://hikka.io/) support.
* Categories to organize your library.
* Light and dark themes.
* Schedule updating your library for new chapters.
* Create backups locally to read offline or to your desired cloud service.
* Bidirectional **WebDAV sync** for extension stores, installed extensions, library entries, categories, reading progress, history, and tracking.
* Built-in **WebGPU WGSL manga clarity presets** (FidelityFX CAS sharpen, Line & Text enhance, and Anime4K Fast 2x) with real-time GPU rendering and live parameter tuning.
* Plus much more...

### Mihon Tweaked (`mihon-tweaked`)

This fork ([WguguW/mihon-tweaked](https://github.com/WguguW/mihon-tweaked)) builds on upstream Mihon with two major enhancements:

#### 1. WebDAV Bidirectional Sync
* **Extensions**: Syncs configured extension stores (`Extension Stores`) and records installed extensions; detects missing extensions on other devices and supports one-tap individual or batch installation.
* **Library & Reading Progress**: Syncs library manga, categories, read chapters, page progress, reading history, and tracking records.
* **3-Way Smart Merge**: Uses a local baseline snapshot so single-side changes (including unfavoriting, marking unread, and removing bookmarks) propagate cleanly across devices; concurrent reading progress conflicts resolve by latest read timestamp with additive reading duration.
* **Flexible Triggers**: Manual sync, periodic background sync (with optional Wi-Fi-only constraint), automatic debounced sync on exiting the reader, and optional sync on app startup.
* **Setup**: **More → Settings → Data and storage → WebDAV sync**.

#### 2. Real-Time Manga Clarity Presets (WebGPU WGSL)
* **Zero-wait GPU rendering**: Built on Mihon's WebGPU renderer (`tileFilters`) with three manga-tuned WGSL presets and live parameter sliders:
  * **CAS sharpen**: Fast FidelityFX contrast-adaptive sharpening that preserves screentones without haloing.
  * **Line & text**: Edge-weighted sharpening, gentle dark ink enhancement, and light flat-area JPEG artifact smoothing.
  * **Anime4K 2x**: Lightweight 3-pass edge-thinning 2x upscaler for low-resolution pages (automatically skipped on HD pages).
* **Setup**: **More → Settings → Reader → Image clarity (WebGPU)** or switch presets live inside the reader settings sheet.

* **APK Download**: Download `mihon-t-<version>.apk` (ARM64) from [Releases](https://github.com/WguguW/mihon-tweaked/releases).

---

### 中文说明（`mihon-tweaked`）

本项目（[WguguW/mihon-tweaked](https://github.com/WguguW/mihon-tweaked)）基于官方 Mihon 构建，目前包含两项核心增强功能：

#### 1. WebDAV 双向智能同步
* **插件同步**：同步已配置的插件仓库源（Extension Stores）并记录已安装插件清单；在其他设备同步后自动检测缺失插件，支持逐个或一键批量安装。
* **书架漫画与阅读进度**：同步收藏漫画、分类、已读章节、页码进度、阅读历史与追踪记录。
* **三方智能合并（3-Way Merge）**：基于本地基线快照合并变更，支持取消收藏、标为未读、取消书签等跨设备同步；双端并发阅读冲突时按最新阅读时间自动合并，阅读时长按增量叠加。
* **多种触发方式**：支持手动立即同步、定时后台同步（可限制仅 Wi-Fi）、退出阅读器自动同步及启动应用自动同步。
* **配置入口**：**更多 → 设置 → 数据和存储 → WebDAV 同步**。

#### 2. 漫画画质实时增强（WebGPU WGSL 预设）
* **几乎零等待 GPU 实时渲染**：基于 Mihon 内置 WebGPU 渲染器，提供 3 套开箱即用的漫画专用 WGSL 着色器预设，并支持阅读器内实时拖动滑块调参：
  * **CAS 锐化**：高速自适应锐化，几乎零延迟且保留漫画网点、不产生白边振铃。
  * **线条增强**：强化黑白描边与对话框文字，同时轻微平滑空白处 JPEG 压缩噪点。
  * **Anime4K 2x**：轻量级 2 倍线条细化超分，专治低清糊图（高清原图自动跳过、零额外消耗）。
* **配置入口**：**更多 → 设置 → 阅读器 → 画质增强（WebGPU）**（选择预设将自动开启高质量渲染器），或在阅读界面内一键实时切换。

* **安装包下载**：前往 [Releases](https://github.com/WguguW/mihon-tweaked/releases) 页面下载 `mihon-t-<版本号>.apk`（ARM64 正式版）。

</div>

## Contributing

[Code of conduct](./CODE_OF_CONDUCT.md) · [Contributing guide](./CONTRIBUTING.md)

Pull requests are welcome. For major changes, please open an issue first to discuss what you would like to change.

Before reporting a new issue, take a look at the [FAQ](https://mihon.app/docs/faq/general), the [changelog](https://mihon.app/changelogs/) and the already opened [issues](https://github.com/mihonapp/mihon/issues); if you got any questions, join our [Discord server](https://discord.gg/mihon).


### Repositories

[![mihonapp/website - GitHub](https://github-stats-extended.vercel.app/api/pin/?username=mihonapp&repo=website&bg_color=161B22&text_color=c9d1d9&title_color=0877d2&icon_color=0877d2&border_radius=8&hide_border=true&description_lines_count=2)](https://github.com/mihonapp/website/)
[![mihonapp/bitmap.kt - GitHub](https://github-stats-extended.vercel.app/api/pin/?username=mihonapp&repo=bitmap.kt&bg_color=161B22&text_color=c9d1d9&title_color=0877d2&icon_color=0877d2&border_radius=8&hide_border=true&description_lines_count=2)](https://github.com/mihonapp/bitmap.kt/)

### Credits

Thank you to all the people who have contributed!

<a href="https://github.com/mihonapp/mihon/graphs/contributors">
    <img src="https://contrib.rocks/image?repo=mihonapp/mihon" alt="Mihon app contributors" title="Mihon app contributors" width="800"/>
</a>

### Disclaimer

The developer(s) of this application does not have any affiliation with the content providers available, and this application hosts zero content.

### License

<pre>
Copyright © 2015 Javier Tomás
Copyright © 2024 Mihon Open Source Project

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
</pre>

</div>
