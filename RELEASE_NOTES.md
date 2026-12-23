![Music Paglu v4.1.1](https://raw.githubusercontent.com/sudhanshu632008-hash/Musicpaglu/main/Banner.png)

# Music Paglu v4.1.1

Fluid motion, Mochy-inspired Halo lyrics & Like heart choreography, Bento Settings hub, smooth audio pause/resume fades, and strict 3-edition in-app updates—built on the v4.1.0 ThermalGuard baseline.

## What's New

### Lyrics & Audio Engine
- **Mochy-Style Halo Lyrics:** Rebuilt Halo lyrics with SF Pro Bold typography, per-character electric wave & damped spring pull, per-word sine float, proportional word timing, slow S-curve auto-scroll, and depth blur.
- **Smooth Pause / Resume Audio Fades:** Added perceptual 2000ms smoothstep pause fade-out with 80ms tail settle and gentle resume ramp.
- **Fixed Silent Audio Output Bug:** Resolved a volume-lock bug where starting a new track or skipping after a smooth pause could leave playback at `0` volume; added an automatic playback volume watchdog.

### Fluid Motion & Interface
- **Continuous Splash-to-Home `P` Logo Glide:** Replaced the double-logo splash with a single continuous 1350ms 2-beat upward lift and leftward glide directly into the homescreen header.
- **Mochy Bento Settings Hub & Slow Translucent Morph:** Redesigned Settings into categorized Bento cards with a slow, continuous card-origin morph (680ms open / 580ms close) that keeps live themes (Winter, Vibrant, Liquid Glass, Frost, Neo-Brutalist) visible with zero white flash.
- **Mochy Like Heart + Glittering Floating Hearts:** Liking a song on the player now launches a full-screen white-to-crimson-to-pastel-pink-to-white heart from the Like button to center artwork with radial glow, heartbeat pulse, enlarged glittering floating hearts, twinkling sparkles, and a smooth return flight back into the Like button.
- **12-Color WYSIWYG App Icon Picker & Splash Sync:** Rebuilt the categorized icon picker with accurate live previews, homescreen hold fix, and synchronized splash icon.
- **All-Theme Polish & Zero-Lag Glass:** Smooth swipe-down dismiss across all themes, zero-lag Liquid Glass PlayerPanel & NavBar, colored Settings icons, fixed Listen Together navigation, and eliminated PlayerPanel minimize/maximize surface flashes.

### Playlists, Updater & ThermalGuard
- **Offline & Online Playlists Upgrade:** Fixed offline playlist visibility in the Playlists tab, fixed playlist creation and track-adding bugs, and added long-press Select All bulk actions and drag-to-reorder.
- **Strict 3-Edition In-App Updater:** Universal, Vivo / iQOO OriginOS, and Lite builds now strictly match and download only their own edition APK (`arm64-v8a`) via a dedicated HTTP/1.1 downloader with `PackageInstaller` session support.
- **v4.1.0 ThermalGuard Preserved:** Retained the exact v4.1.0 thermal and Coil cache baseline (`BitChordApplication.kt` unchanged) with zero idle animation overhead.

## Choose Your Edition (`arm64-v8a`)

- **Universal** (`com.sudhanshu.musicpaglu`): `MusicPaglu-v4.1.1-arm64-v8a.apk` — All Android 8.0+ phones & tablets.
- **Vivo / iQOO OriginOS** (`com.tencent.qqmusic`): `MusicPaglu-v4.1.1-vivo-origin-arm64-v8a.apk` — Native Origin Island pill & status-bar lyrics.
- **Lite (Low-End)** (`com.sudhanshu.musicpaglu.lite`): `MusicPaglu-v4.1.1-lite-arm64-v8a.apk` — Always-on lightweight rendering & lower thermals.

---
Built by **Sudhanshu Singh** · GPL-3.0
