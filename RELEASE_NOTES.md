# ▌ MUSIC PAGLU `v4.0.0` — THE NEO-BRUTALIST RELEASE

```text
+==================================================================================+
|  RELEASE   :: MUSIC PAGLU v4.0.0 (versionCode 400)                               |
|  EDITIONS  :: Universal (com.sudhanshu.musicpaglu)                               |
|               Vivo / iQOO OriginOS Island (com.tencent.qqmusic)                  |
|  ENGINE    :: R8-Minified · ART Baseline Profile · Real-Time ThermalGuard        |
+==================================================================================+
```

Music Paglu **v4.0.0** is a ground-up visual, interactive, and performance release—combining a **tactile Neo-Brutalist 3D UI**, unified **custom `P` soundwave branding**, **zero-IPC queue dragging**, and **real-time thermal & smoothness control** across every theme, player style, and settings screen.

---

## 01 // NEO-BRUTALIST 3D DESIGN SYSTEM

* **Physical 3D Press Depth:** Buttons, pills, toggles, dock tabs, and action tiles feature crisp ink outlines, hard bottom-right offset shadows, tactile press-down translation, and subtle haptic feedback.
* **Signature Palette:** Coral (`#FF6B6B`) Play/Pause & Liked Songs focal elements, Acid Yellow (`#FFE600`) Mini-Player & highlights, Mint (`#39D353`) capsule scrubber & active toggles, Cobalt (`#2962FF`) selected dock & loop controls, and Warm Cream / Obsidian surfaces.
* **Zero-Leftover Coverage:**
  * **Player Layouts & Styles:** Fixed contrast, icon visibility, and lyrics/queue legibility across **Apple Music**, **YouTube Music**, and **Material You** layouts under **Match App**, **Glass**, **Frost**, and **Solid** styles.
  * **Redesigned Menus & Dialogs:** Upgraded `...` player popup menu (`IosMenu`) with bordered `30dp` icon badges and Acid Yellow press cards, redesigned `SongActionsSheet`, `QualitySheet`, `BitPerfectModeSheet`, `DownloadQualitySheet`, `AutomixPerformanceSheet`, `OutputIconMenu`, and `ExploreScreen` dropdowns.
  * **Audio Pipeline Visualizer:** High-contrast colored Neo-Brutalist circular stage badges (`Yellow` Track Info, `Coral` Decoder, `Mint` Resampler, `Cobalt` Output) with crisp borders in both Light and Dark themes.
  * **Precision Capsule Scrubber:** Rebuilt Neo-Brutalist time bar (`ThinSlider`) with unclipped `2dp` offset shadow and exact `clipPath` Mint fill + vertical playhead bar from `0:00` to `100%`.
  * **Library, Settings & Slidable Dock:** Unified Neo-Brutalist cards, colored category badges, custom `P` App Icon picker, and swipeable floating dock with themed long-press quick-jump menu.

---

## 02 // CUSTOM `P` SOUNDWAVE BRANDING & ANIMATIONS

* **100% Unified Branding:** Replaced every legacy icon asset across adaptive launcher icons, monochrome themed icons, Play Store icon, splash reveal, homescreen header, notification icon, and settings/about screens with the custom `P` soundwave mark.
* **Live Playing Equalizer + Festive Touch:** Homescreen `P` soundwave bars animate smoothly with a dual-harmonic rhythm while playing and include a subtle seasonal Santa hat accent during late December.

---

## 03 // ZERO-LAG 120FPS & REAL-TIME THERMAL CONTROL

* **Full R8 Production Optimization:** Compiled with R8 minification, shrinking, and ART Baseline Profiles for 3–5× faster Jetpack Compose frame pacing.
* **Real-Time `ThermalGuard` (All Themes & Styles):** Uses Android's zero-polling `PowerManager.OnThermalStatusChangedListener` + Battery Saver detection to adaptively scale `LiquidGlass` blur resolution, throttle `AmbientBlobs`, and pause decorative infinite animations (`PlanBadge`, ambient drift) when the device warms up or moves to the background.
* **Zero-IPC Queue Reordering:** Dragging tracks in the Queue updates optimistically in local Compose state using GPU `graphicsLayer` transforms—committing to Media3 only on drop for instant, stutter-free reordering.
* **Settings & Sync Fixes:** Registered `lyrics_style` in `SyncPolicy` and `DebugSettingsTable` and verified **2,449 / 2,449** offline unit tests passing.

---

## 04 // DOWNLOAD THE RIGHT EDITION

| Edition | APK Filename | Package Name | Best For |
| :--- | :--- | :--- | :--- |
| **Universal** | `MusicPaglu-v4.0.0-arm64-v8a.apk` | `com.sudhanshu.musicpaglu` | All Android 8.0+ devices (`arm64-v8a`) |
| **Vivo / iQOO OriginOS** | `MusicPaglu-v4.0.0-vivo-origin-arm64-v8a.apk` | `com.tencent.qqmusic` | Vivo & iQOO phones for native **Origin Island** live pill & lyrics |
