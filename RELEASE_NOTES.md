# Music Paglu v3.2.0

A major upgrade bringing **LastWave-inspired Lyrics Styles**, **native Vivo / iQOO OriginOS & Origin Island support**, **faster playback startup**, **improved lyrics accuracy**, and **cooler, smoother 60/120fps performance** across the entire app.

---

## Lyrics Styles & Accuracy Overhaul

* **4 Synced Lyrics Styles (Settings › Player › Lyrics Style):**
  * **Wave (Default):** Smooth left-to-right progressive karaoke fill, subtle word lift, soft luminous active glow, and balanced line falloff—all while keeping your existing player background untouched.
  * **Flow:** High-contrast spotlight focus that smoothly scales down inactive lines while keeping upcoming lines sharp and legible.
  * **Halo:** Theatrical focus mode with previous lines gently fading out, soft progressive blur on upcoming lines, airy spacing, and a brighter active halo.
  * **Pop:** Classic Music Paglu word-pop highlight for word-synced tracks.
* **Crisp Hindi & Non-Latin Rendering:** Automatic system bold fallback for Devanagari, Indic, and CJK scripts so Hindi lyrics remain sharp during karaoke sweep.
* **Fixed Lyrics Mismatch & Sync Delay:**
  * Added strict title, artist, and duration matching (`SongMatch`) across lyrics providers (including LastWave and Unison) plus smarter cleanup for YouTube/Bollywood pipe suffixes (`| Movie | Official Video`).
  * Cut lyrics startup wait and tightened live playhead polling (`500ms → 200ms`) for noticeably tighter beat-to-word synchronization.

---

## Vivo / iQOO OriginOS & Origin Island Support

* **Dedicated OriginOS Edition (`MusicPaglu-v3.2.0-vivo-origin-arm64-v8a.apk`):** Built with the OriginOS-allowlisted package identity (`com.tencent.qqmusic`) so Music Paglu appears natively inside **Origin Island** and the **OriginOS lock-screen music card**.
* **Full `com.vivo.musicwidgetmix` Protocol:** Supports live whole-song LRC lyrics on Origin Island (with automatic 4-second refresh so lyrics survive island collapse and lock-screen redraws), heart/favorite sync, loop/shuffle mode controls, and queue/favorites/local browse lists.
* **Lock-Screen Media Card Fix:** Uses a silent `IMPORTANCE_DEFAULT` notification channel on Vivo/iQOO devices so OriginOS never suppresses playback controls.

---

## Faster Playback Startup, Cooler Thermals & Buttery Smooth UI

* **Much Faster Song Start:** Reduced addon lookup and fallback wait budgets (`30s → 4.5s`) and trimmed initial playback buffer thresholds (`500ms → 250ms`) so tracks begin playing rapidly while higher-quality upgrades continue seamlessly in the background.
* **Eliminated Heat & Lag Spikes:**
  * Replaced stacked blur passes on lyrics with a single lightweight glow active only on the currently singing line—zero offscreen GPU buffers on idle rows.
  * Skipped unnecessary `RenderEffect` blur allocations on sharp rows and retuned ambient backdrop stepping with automatic `ThermalGuard` pacing for cooler long sessions.
* **Cleaner Interface:** Removed the extra Appearance capsule and the startup name/stats prompt for a distraction-free launch straight into your music.

---

## Which APK Should You Install?

* **`MusicPaglu-v3.2.0-arm64-v8a.apk` (Standard — All Android Devices):** Recommended for everyone. Installs under `com.sudhanshu.musicpaglu` (Android 8.0+ / `arm64-v8a`).
* **`MusicPaglu-v3.2.0-vivo-origin-arm64-v8a.apk` (Vivo / iQOO OriginOS Edition):** For Vivo/iQOO users who want native **Origin Island** and **OriginOS music card** lyrics & controls. Installs separately from the standard build and cannot coexist with QQ Music due to OriginOS package allowlisting.
