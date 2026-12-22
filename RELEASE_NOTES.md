<div align="center">

<img src="https://raw.githubusercontent.com/sudhanshu632008-hash/Musicpaglu/main/docs/readme/svg/hero-marquee.svg" alt="Music Paglu v4.0.0 — The Neo-Brutalist Release" width="100%" />

<br />

<p>
  <img src="https://img.shields.io/badge/RELEASE-v4.0.0-E8B931?style=for-the-badge&labelColor=161618" alt="v4.0.0" />
  <img src="https://img.shields.io/badge/VERSION%20CODE-400-E06D53?style=for-the-badge&labelColor=161618" alt="versionCode 400" />
  <img src="https://img.shields.io/badge/ENGINE-R8%20%2B%20THERMALGUARD-2E9E6B?style=for-the-badge&labelColor=161618" alt="R8 + ThermalGuard" />
  <img src="https://img.shields.io/badge/ARCH-ARM64--V8A-3B5BDB?style=for-the-badge&labelColor=161618" alt="arm64-v8a" />
</p>

</div>

**Music Paglu v4.0.0** is a ground-up visual, interactive, and performance release—combining a **tactile Neo-Brutalist 3D interface**, unified **custom `P` soundwave branding**, **zero-IPC queue dragging**, and **real-time thermal & smoothness control** across every theme, player layout, and settings screen.

<p align="center">
  <img src="https://raw.githubusercontent.com/sudhanshu632008-hash/Musicpaglu/main/docs/readme/svg/divider-wave.svg" alt="" width="100%" />
</p>

## 01 // NEO-BRUTALIST 3D DESIGN SYSTEM

* **Tactile 3D Press Physics:** Buttons, pills, switches, dock tabs, and action tiles feature crisp ink outlines, hard bottom-right offset shadows, smooth press-down translation, and calibrated haptic feedback.
* **Refined Signature Palette:** Coral Red (`#FF6B6B`) Play/Pause & Liked Songs focal elements, Honey Gold (`#FFE600`) Mini-Player & highlights, Emerald Mint (`#39D353`) capsule scrubber & active toggles, Slate Cobalt (`#2962FF`) selected dock & loop controls, and Warm Cream / Obsidian surfaces.
* **Complete Screen & Sheet Coverage:**
  * **Player Layouts & Styles:** Fixed contrast, icon visibility, and lyrics/queue legibility across **Apple Music**, **YouTube Music**, and **Material You** layouts under **Match App**, **Glass**, **Frost**, and **Solid** styles.
  * **Redesigned Menus & Sheets:** Upgraded `...` player popup menu (`IosMenu`), `SongActionsSheet`, `QualitySheet`, `BitPerfectModeSheet`, `DownloadQualitySheet`, `AutomixPerformanceSheet`, `OutputIconMenu`, and `ExploreScreen` dropdowns.
  * **Audio Pipeline Visualizer:** High-contrast colored Neo-Brutalist stage badges (**Track Info**, **Decoder**, **Resampler**, **Output**) with crisp borders in both Light and Dark themes.
  * **Precision Capsule Scrubber:** Rebuilt Neo-Brutalist time bar (`ThinSlider`) with unclipped offset shadow and exact `clipPath` Mint fill + vertical playhead bar from `0:00` to `100%`.
  * **Library, Settings & Slidable Dock:** Unified Neo-Brutalist cards, colored category badges, custom `P` App Icon picker, and swipeable floating dock with themed long-press quick-jump menu.

<p align="center">
  <img src="https://raw.githubusercontent.com/sudhanshu632008-hash/Musicpaglu/main/docs/readme/svg/divider-wave.svg" alt="" width="100%" />
</p>

## 02 // CUSTOM `P` SOUNDWAVE BRANDING & ANIMATIONS

* **100% Unified Branding:** Replaced every legacy icon asset across adaptive launcher icons, monochrome themed icons, custom icon packs (**Teal Glass, Red, Blue, Green, Pink**), splash reveal, homescreen header, notification icon, and About screens with the custom `P` soundwave mark.
* **Live Playing Equalizer + Festive Touch:** Homescreen `P` soundwave bars animate smoothly with a dual-harmonic rhythm during playback and include a subtle seasonal festive accent during late December.

<p align="center">
  <img src="https://raw.githubusercontent.com/sudhanshu632008-hash/Musicpaglu/main/docs/readme/svg/divider-wave.svg" alt="" width="100%" />
</p>

## 03 // ZERO-LAG 120FPS & REAL-TIME THERMALGUARD

* **Full R8 Production Optimization:** Compiled with R8 minification, code shrinking, and ART Baseline Profiles for fast cold starts and steady 120Hz frame pacing.
* **Real-Time `ThermalGuard` (All Themes & Styles):** Uses Android's zero-polling `PowerManager.OnThermalStatusChangedListener` and Battery Saver detection to adaptively scale blur resolution, throttle ambient effects, and pause decorative infinite animations when the device warms up or moves to the background.
* **Zero-IPC Queue Reordering:** Dragging tracks in the Queue renders strictly on the GPU via `graphicsLayer` and commits a single IPC batch on drop for instant, stutter-free reordering.
* **Verification:** Verified **2,448 / 2,448** offline unit tests passing.

<p align="center">
  <img src="https://raw.githubusercontent.com/sudhanshu632008-hash/Musicpaglu/main/docs/readme/svg/divider-wave.svg" alt="" width="100%" />
</p>

## 04 // DOWNLOAD THE RIGHT EDITION

| Edition | APK Filename | Package Name | Best For |
| :--- | :--- | :--- | :--- |
| **Universal** | `MusicPaglu-v4.0.0-arm64-v8a.apk` | `com.sudhanshu.musicpaglu` | All Android 8.0+ devices (`arm64-v8a`) |
| **Vivo / iQOO OriginOS** | `MusicPaglu-v4.0.0-vivo-origin-arm64-v8a.apk` | `com.tencent.qqmusic` | Vivo & iQOO phones for native **Origin Island** live pill & lyrics |

> **Vivo / iQOO Note:** Uninstall QQ Music first if installed, or use the Universal edition (`com.sudhanshu.musicpaglu`).

---
<sub>Built by <a href="https://github.com/sudhanshu632008-hash">Sudhanshu Singh</a> · Inspired by Melo, LastWave &amp; Dial by Sheetube · Licensed under GPL-3.0</sub>
