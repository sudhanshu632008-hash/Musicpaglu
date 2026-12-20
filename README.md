<div align="center">
  <img src="./Banner.png" alt="Music Paglu 3.2.0 — Available Now" width="100%" />

  <h1>Music Paglu</h1>

  <p>
    <b>Hi-Res lossless audio, LastWave-inspired lyrics modes, and native Vivo / iQOO OriginOS &amp; Origin Island support.</b>
  </p>

  <p>
    <a href="https://github.com/sudhanshu632008-hash/musicpaglu/releases/latest">
      <img src="https://img.shields.io/github/v/release/sudhanshu632008-hash/musicpaglu?style=for-the-badge&color=a855f7&label=RELEASE" alt="Latest Release" />
    </a>
    <a href="https://github.com/sudhanshu632008-hash/musicpaglu/releases">
      <img src="https://img.shields.io/github/downloads/sudhanshu632008-hash/musicpaglu/total?style=for-the-badge&color=ec4899&label=DOWNLOADS" alt="Total Downloads" />
    </a>
    <a href="https://github.com/sudhanshu632008-hash/musicpaglu/stargazers">
      <img src="https://img.shields.io/github/stars/sudhanshu632008-hash/musicpaglu?style=for-the-badge&color=f59e0b&label=STARS" alt="GitHub Stars" />
    </a>
    <a href="./LICENSE">
      <img src="https://img.shields.io/github/license/sudhanshu632008-hash/musicpaglu?style=for-the-badge&color=0ea5e9&label=LICENSE" alt="License" />
    </a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-22c55e?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/ABI-arm64--v8a-334155?style=for-the-badge" alt="arm64-v8a" />
  </p>

  <p>
    <a href="https://github.com/sudhanshu632008-hash/musicpaglu/releases/latest">
      <img src="https://img.shields.io/badge/Download%20Latest%20APK-e11d48?style=for-the-badge&logo=android&logoColor=white" alt="Download Latest APK" />
    </a>
  </p>

  <p>
    <a href="#screenshots">Screenshots</a> ·
    <a href="#downloads">Downloads</a> ·
    <a href="#highlights">Highlights</a> ·
    <a href="#lyrics-styles">Lyrics Styles</a> ·
    <a href="#performance--thermals">Performance</a> ·
    <a href="#support-development">Support</a> ·
    <a href="./RELEASE_NOTES.md">Release Notes</a>
  </p>
</div>

---

## Screenshots

<table>
  <tr>
    <td align="center" width="33.3%">
      <img src="./docs/readme/home.jpg" alt="App First Page & Mood Chips" width="100%" /><br />
      <sub><b>Home &amp; Mood Chips</b></sub>
    </td>
    <td align="center" width="33.3%">
      <img src="./docs/readme/library.jpg" alt="Library, Artists & Mixes" width="100%" /><br />
      <sub><b>Library &amp; Mixes</b></sub>
    </td>
    <td align="center" width="33.3%">
      <img src="./docs/readme/now-playing.jpg" alt="Song Player & Live Lyric Strip" width="100%" /><br />
      <sub><b>Now Playing</b></sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33.3%">
      <img src="./docs/readme/addons.jpg" alt="In-built Addons & Sources" width="100%" /><br />
      <sub><b>Sources &amp; Add-ons</b></sub>
    </td>
    <td align="center" width="33.3%">
      <img src="./docs/readme/origin-island.jpg" alt="OriginOS Island Media Card" width="100%" /><br />
      <sub><b>Origin Island</b></sub>
    </td>
    <td align="center" width="33.3%">
      <img src="./docs/readme/appearance.jpg" alt="Appearance, Themes & App Icons" width="100%" /><br />
      <sub><b>Appearance &amp; Icons</b></sub>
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

* **Multi-Source Lossless Playback:** Local FLAC / Hi-Res playback (up to 24-bit / 192 kHz), WebDAV/SMB shares, and user-configured sources/addons alongside YouTube Music.
* **Fast Source Startup:** Tightened addon lookup and fallback wait budgets (`30s → 4.5s`) and initial buffer thresholds (`500ms → 250ms`) so tracks start quickly while upgrades continue in the background.
* **Native Vivo / iQOO OriginOS Integration:** Full `com.vivo.musicwidgetmix` support with 4-second LRC refresh while playing, heart/favorite sync, loop/shuffle controls, browse lists, and a silent `IMPORTANCE_DEFAULT` notification channel.
* **Accurate Lyrics Matching:** Strict `SongMatch` title, artist, and duration validation across LastWave and Unison providers, smarter YouTube/Bollywood pipe-suffix cleanup in `LyricsQuery`, and `200ms` foreground playhead polling.

---

## Lyrics Styles

Inspired by **LastWave** while keeping Music Paglu's existing player backdrop untouched (*Settings › Player › Lyrics Style*):

| Style | Behaviour |
| :--- | :--- |
| **Wave** *(default)* | Progressive left-to-right karaoke sweep, gentle word lift, and soft active glow. |
| **Flow** | High-contrast spotlight focus scaling down inactive lines while keeping upcoming lines sharp. |
| **Halo** | Theatrical focus where previous lines fade out, upcoming lines soften, and the active line glows. |
| **Pop** | Word-pop highlight for word-synced tracks. |

Includes automatic `FontFamily.Default` bold fallback for Devanagari, Indic, and other non-Latin scripts.

---

## Performance & Thermals

* **Single-Pass Lyrics Glow:** Single lightweight halo on the actively moving row (`PHASE_MOVING`) — no stacked offscreen blur passes on idle rows.
* **Smart Blur Gating:** Skips `RenderEffect` blur allocations when blur radius is `0.dp` (`> 0.25.dp` only).
* **Thermal-Aware Ambient Pacing:** Stepped `AmbientBlobs` (`220ms → 360ms`) with `ThermalGuard` throttling (`720ms` floor when warm).
* **Cleaner Launch:** Removed the Appearance capsule and startup welcome/stats overlay.

---

## Support Development

<div align="center">

<br />

<img src="https://img.shields.io/badge/Support%20via%20UPI-India%20%F0%9F%87%AE%F0%9F%87%B3-7c3aed?style=for-the-badge" alt="Support via UPI" />

<p><b>Enjoying Music Paglu?</b> Tipping is completely optional and supports device testing, audio/addon research, and ongoing <b>v3.2.0+</b> updates.</p>

| Payment Method | UPI ID | Quick Pay (Mobile / Browser) |
| :---: | :---: | :---: |
| **GPay · PhonePe · Paytm · BHIM** | **`sudhanshu18@nyes`** | [`upi://pay?pa=sudhanshu18@nyes&pn=Music%20Paglu&cu=INR`](upi://pay?pa=sudhanshu18@nyes&pn=Music%20Paglu&cu=INR) |

<sub>Note: GitHub web/app kabhi-kabhi <code>upi://</code> links block kar deta hai. Agar tap karne par open na ho, toh UPI ID <code>sudhanshu18@nyes</code> copy karke kisi bhi UPI app mein paste kar lein.</sub>

<br />

</div>

---

## Build & Release

Dual `arm64-v8a` APKs are compiled via GitHub Actions (`.github/workflows/build-music-paglu.yml`). See [RELEASE_NOTES.md](./RELEASE_NOTES.md) for the full `v3.2.0` changelog.
