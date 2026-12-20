<p align="center">
  <img src="./Banner.png" alt="Music Paglu Banner" width="100%" />
</p>

<h1 align="center">Music Paglu</h1>

<p align="center">
  <b>Hi-Res lossless audio, LastWave-inspired lyrics modes, and native Vivo / iQOO OriginOS &amp; Origin Island support.</b>
</p>

<p align="center">
  <a href="https://github.com/sudhanshu632008-hash/MusicpagluNew/releases/tag/v3.2.0">
    <img src="https://img.shields.io/badge/Release-v3.2.0-8b5cf6?style=for-the-badge" alt="Release v3.2.0" />
  </a>
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-22c55e?style=for-the-badge" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/ABI-arm64--v8a-0ea5e9?style=for-the-badge" alt="arm64-v8a" />
  <a href="./LICENSE">
    <img src="https://img.shields.io/badge/License-GPL--3.0-f59e0b?style=for-the-badge" alt="GPL-3.0 License" />
  </a>
</p>

<p align="center">
  <a href="https://github.com/sudhanshu632008-hash/MusicpagluNew/releases/latest">
    <img src="https://img.shields.io/badge/Download%20Latest%20APK-e11d48?style=for-the-badge&logo=android&logoColor=white" alt="Download Latest APK" />
  </a>
</p>

<p align="center">
  <a href="#screenshots">Screenshots</a> ·
  <a href="#downloads">Downloads</a> ·
  <a href="#highlights">Highlights</a> ·
  <a href="#lyrics-styles">Lyrics Styles</a> ·
  <a href="#performance--thermals">Performance</a> ·
  <a href="./RELEASE_NOTES.md">Release Notes</a>
</p>

---

## Screenshots

<table>
  <tr>
    <td align="center" width="50%">
      <img src="./docs/readme/home.png" alt="Music Paglu Home Screen" width="100%" /><br />
      <sub><b>Home &amp; Mood Chips</b></sub>
    </td>
    <td align="center" width="50%">
      <img src="./docs/readme/now-playing.png" alt="Music Paglu Now Playing Screen" width="100%" /><br />
      <sub><b>Now Playing &amp; Live Lyric Strip</b></sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="./docs/readme/library.png" alt="Music Paglu Library Screen" width="100%" /><br />
      <sub><b>Library, Artists &amp; Mixes</b></sub>
    </td>
    <td align="center" width="50%">
      <img src="./docs/readme/sources.png" alt="Music Paglu Sources and Addons" width="100%" /><br />
      <sub><b>Sources, Addons &amp; Wait Toggle</b></sub>
    </td>
  </tr>
  <tr>
    <td align="center" colspan="2">
      <img src="./docs/readme/origin-island.png" alt="OriginOS Media Card & Lockscreen Controls" width="55%" /><br />
      <sub><b>OriginOS / Lock-Screen Media Card</b></sub>
    </td>
  </tr>
</table>

---

## Downloads

| Variant | Package ID | APK Artifact | Best For |
| :--- | :--- | :--- | :--- |
| **Standard** | `com.sudhanshu.musicpaglu` | `MusicPaglu-v3.2.0-arm64-v8a.apk` | All Android 8.0+ (`arm64-v8a`) devices. |
| **Vivo / iQOO OriginOS** | `com.tencent.qqmusic` *(allowlisted)* | `MusicPaglu-v3.2.0-vivo-origin-arm64-v8a.apk` | Native **Origin Island** &amp; lock-screen media card support. Installs separately; cannot coexist with QQ Music. |

---

## Highlights

* **Multi-Source Lossless Playback:** Play local FLAC / Hi-Res files (up to 24-bit / 192 kHz), WebDAV/SMB shares, and user-configured sources/addons alongside YouTube Music.
* **Fast Source Startup:** Tightened addon lookup and fallback wait budgets (`30s → 4.5s`) and initial buffer thresholds (`500ms → 250ms`) so tracks start quickly while higher-quality upgrades run in the background.
* **Native Vivo / iQOO OriginOS Integration:** Full `com.vivo.musicwidgetmix` support with live LRC lyrics (4-second refresh while playing), heart/favorite sync, loop/shuffle controls, browse lists, and a silent `IMPORTANCE_DEFAULT` notification channel so OriginOS keeps lock-screen controls visible.
* **Accurate Lyrics Matching:** Strict `SongMatch` title, artist, and duration validation across LastWave and Unison providers, smarter YouTube/Bollywood pipe-suffix cleanup in `LyricsQuery`, and `200ms` foreground playhead polling.

---

## Lyrics Styles

Inspired by **LastWave** while keeping Music Paglu's existing player backdrop untouched (*Settings › Player › Lyrics Style*):

| Style | Behaviour |
| :--- | :--- |
| **Wave** *(default)* | Smooth left-to-right progressive karaoke sweep, gentle word lift, and soft luminous active glow. |
| **Flow** | High-contrast spotlight focus that scales down inactive lines while keeping upcoming lines sharp. |
| **Halo** | Theatrical focus where previous lines gently fade out, future lines carry soft progressive blur, and the active line glows brightly. |
| **Pop** | Classic word-pop highlight for word-synced tracks. |

Includes automatic `FontFamily.Default` bold fallback for Devanagari, Indic, and other non-Latin scripts.

---

## Performance & Thermals

* **Single-Pass Lyrics Glow:** Replaced stacked blur passes with a single lightweight halo mounted only on the actively moving row (`PHASE_MOVING`)—zero offscreen GPU buffers on idle rows.
* **Smart Blur Gating:** Skips `RenderEffect` blur allocations when blur radius is `0.dp` (`> 0.25.dp` only).
* **Thermal-Aware Ambient Pacing:** Stepped `AmbientBlobs` (`220ms → 360ms`) with `ThermalGuard` throttling (`720ms` floor when warm) to reduce GPU load during long sessions.
* **Cleaner Launch:** Removed the Appearance capsule and startup welcome/stats overlay for a distraction-free start straight into your music.

---

## Build & Release

Dual `arm64-v8a` APKs are compiled automatically via GitHub Actions (`.github/workflows/build-music-paglu.yml`). Public releases are controlled manually (`publish_release`). See [RELEASE_NOTES.md](./RELEASE_NOTES.md) for the full `v3.2.0` changelog.
