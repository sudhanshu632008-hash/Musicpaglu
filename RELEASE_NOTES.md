![Music Paglu v4.1.0](https://raw.githubusercontent.com/sudhanshu632008-hash/Musicpaglu/main/Banner.png)

# Music Paglu v4.1.0 — The Neo-Brutalist Release

A ground-up visual, interactive, and performance upgrade featuring tactile Neo-Brutalist 3D physics, custom `P` soundwave branding, zero-IPC queue reordering, real-time `ThermalGuard`, a new **Swipe to Skip Tracks** toggle, and a dedicated **Lite Edition** for low-end devices.

## What's New

- **Neo-Brutalist 3D Design:** Crisp ink outlines, hard offset shadows, press-down touch physics, and refined color tokens across the Player, Mini-Player, Library, Settings, Audio Pipeline, `...` menus, Queue, and Lyrics.
- **Custom `P` Soundwave Branding:** Unified icon across adaptive/monochrome launcher icons, custom icon packs, splash reveal, notifications, and the animated homescreen header.
- **New Swipe to Skip Toggle:** Turn horizontal swipe-to-skip on or off for both the full player and mini-player inside **Settings > Mini-Player > Swipe to Skip Tracks**.
- **Edition-Safe In-App Updater:** Fixed the update checker URL, stopped edition suffixes (`-vivo-origin`, `-lite`) from triggering false v4.1.0 update prompts, and matched downloads strictly to your installed edition so updates never install a duplicate app.
- **Cleaner R8 + Resource Shrinking:** Enabled `isShrinkResources = true` alongside R8 code optimization (`isMinifyEnabled = true`) and ART Baseline Profiles.
- **Real-Time `ThermalGuard`:** Automatically scales blur and pauses decorative animations when the device warms up or Battery Saver is active.
- **Zero-IPC Queue Reordering:** Dragging songs in the Queue runs smoothly on the GPU (`graphicsLayer`) and commits once on drop.

## Choose Your Edition (arm64-v8a)

| Edition | APK File | Package Name | Best For |
| :--- | :--- | :--- | :--- |
| **Universal** | `MusicPaglu-v4.1.0-arm64-v8a.apk` | `com.sudhanshu.musicpaglu` | All Android 8.0+ phones & tablets |
| **Vivo / iQOO OriginOS** | `MusicPaglu-v4.1.0-vivo-origin-arm64-v8a.apk` | `com.tencent.qqmusic` | Vivo & iQOO phones (native Origin Island pill & lyrics) |
| **Lite (Low-End)** | `MusicPaglu-v4.1.0-lite-arm64-v8a.apk` | `com.sudhanshu.musicpaglu.lite` | Budget / low-RAM phones (lighter rendering & lower thermals) |

> **Vivo / iQOO Note:** Uninstall QQ Music first if installed, or use the Universal edition. If you previously ended up with two Music Paglu icons after an older in-app update, uninstall the extra one once—future updates stay strictly inside your installed edition.

---
Built by **Sudhanshu Singh** · Inspired by **Melo**, **LastWave** & **Dial by Sheetube** · Licensed under **GPL-3.0**
