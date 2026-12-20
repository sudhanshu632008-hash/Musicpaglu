<div align="center">
  <img src="./Banner.png" alt="Music Paglu 3.2.0 — Available Now" width="100%" />

  <h1>Music Paglu</h1>

  <p>
    <b>Native Android music player for Hi-Res lossless audio, multi-source streaming, synchronized lyrics, and Vivo / iQOO OriginOS integration.</b>
  </p>

  <p>
    <a href="https://github.com/sudhanshu632008-hash/Musicpaglu/releases/latest">
      <img src="https://img.shields.io/github/v/release/sudhanshu632008-hash/Musicpaglu?style=for-the-badge&color=a855f7&label=RELEASE" alt="Latest Release" />
    </a>
    <a href="https://github.com/sudhanshu632008-hash/Musicpaglu/releases">
      <img src="https://img.shields.io/github/downloads/sudhanshu632008-hash/Musicpaglu/total?style=for-the-badge&color=ec4899&label=DOWNLOADS" alt="Total Downloads" />
    </a>
    <a href="https://github.com/sudhanshu632008-hash/Musicpaglu/stargazers">
      <img src="https://img.shields.io/github/stars/sudhanshu632008-hash/Musicpaglu?style=for-the-badge&color=f59e0b&label=STARS" alt="GitHub Stars" />
    </a>
    <a href="./LICENSE">
      <img src="https://img.shields.io/github/license/sudhanshu632008-hash/Musicpaglu?style=for-the-badge&color=0ea5e9&label=LICENSE" alt="License" />
    </a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-22c55e?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/ABI-arm64--v8a-334155?style=for-the-badge" alt="arm64-v8a" />
  </p>

  <p>
    <a href="https://github.com/sudhanshu632008-hash/Musicpaglu/releases/latest">
      <img src="https://img.shields.io/badge/Download%20Latest%20APK-e11d48?style=for-the-badge&logo=android&logoColor=white" alt="Download Latest APK" />
    </a>
  </p>

  <p>
    <a href="#overview">Overview</a> ·
    <a href="#screenshots">Screenshots</a> ·
    <a href="#features">Features</a> ·
    <a href="#getting-started">Getting Started</a> ·
    <a href="#building-from-source">Building</a> ·
    <a href="#support-music-paglu">Support</a> ·
    <a href="./RELEASE_NOTES.md">Release Notes</a>
  </p>
</div>

---

## Overview

**Music Paglu** is a free, open-source native Android music application built for listeners who want high-resolution audio playback, flexible multi-source listening, expressive synchronized lyrics, and deep visual customization in a single lightweight client.

Alongside YouTube Music playback and local Hi-Res FLAC support, Music Paglu supports modular audio addons, WebDAV and SMB shares, four LastWave-inspired real-time lyrics modes, thermal-aware rendering optimizations, and native **Vivo / iQOO OriginOS & Origin Island** media integration.

---

## Screenshots

<table>
  <tr>
    <td align="center" width="33.3%">
      <img src="./docs/readme/home.jpg" alt="Home and Mood Chips" width="100%" /><br />
      <sub><b>Home &amp; Mood Chips</b></sub>
    </td>
    <td align="center" width="33.3%">
      <img src="./docs/readme/library.jpg" alt="Library and Mixes" width="100%" /><br />
      <sub><b>Library &amp; Mixes</b></sub>
    </td>
    <td align="center" width="33.3%">
      <img src="./docs/readme/now-playing.jpg" alt="Now Playing" width="100%" /><br />
      <sub><b>Now Playing</b></sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33.3%">
      <img src="./docs/readme/addons.jpg" alt="Sources and Add-ons" width="100%" /><br />
      <sub><b>Sources &amp; Add-ons</b></sub>
    </td>
    <td align="center" width="33.3%">
      <img src="./docs/readme/origin-island.jpg" alt="Origin Island" width="100%" /><br />
      <sub><b>Origin Island</b></sub>
    </td>
    <td align="center" width="33.3%">
      <img src="./docs/readme/appearance.jpg" alt="Appearance and Icons" width="100%" /><br />
      <sub><b>Appearance &amp; Icons</b></sub>
    </td>
  </tr>
</table>

---

## Features

<table>
  <tr>
    <td valign="top" width="50%">
      <h3>Playback &amp; Sources</h3>
      <ul>
        <li><b>Multi-source playback</b> combining always-on YouTube Music catalogue &amp; radio with user-configured sources and addons.</li>
        <li><b>Modular addon support</b> with priority ordering, custom addon entry, and a <i>Wait for Addon Sources</i> toggle with automatic YouTube Music fallback.</li>
        <li><b>Local &amp; network libraries</b> supporting on-device storage plus WebDAV and SMB shares.</li>
        <li><b>Fast source startup</b> with tightened lookup/fallback budgets (<code>30s → 4.5s</code>) and reduced initial buffer thresholds (<code>500ms → 250ms</code>).</li>
        <li><b>Automix transitions</b> directly integrated into the player flow.</li>
      </ul>
    </td>
    <td valign="top" width="50%">
      <h3>Audio Quality</h3>
      <ul>
        <li><b>Hi-Res &amp; lossless FLAC playback</b> up to <b>24-bit / 192 kHz</b> for local files and supported lossless sources.</li>
        <li><b>Background source upgrades</b> so tracks begin playing immediately while higher-quality streams resolve.</li>
        <li><b>Flexible format handling</b> across lossless FLAC and standard streaming catalogues.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h3>Lyrics &amp; Synchronization</h3>
      <ul>
        <li><b>Four real-time styles</b> (<i>Settings › Player › Lyrics Style</i>):
          <ul>
            <li><b>Wave</b> <i>(default)</i> — progressive left-to-right karaoke sweep, gentle word lift, and soft active glow.</li>
            <li><b>Flow</b> — high-contrast spotlight focus scaling inactive lines while keeping upcoming lines sharp.</li>
            <li><b>Halo</b> — theatrical focus fading previous lines, softening upcoming lines, and glowing the active line.</li>
            <li><b>Pop</b> — word-pop highlight for word-synced tracks.</li>
          </ul>
        </li>
        <li><b>LastWave &amp; Unison providers</b> with strict <code>SongMatch</code> title, artist, and duration validation.</li>
        <li><b>Cleaner matching &amp; timing</b> via YouTube/Bollywood pipe-suffix cleanup in <code>LyricsQuery</code> and <code>200ms</code> foreground playhead polling.</li>
        <li><b>Non-Latin script support</b> with automatic bold <code>FontFamily.Default</code> fallback for Devanagari, Indic, and other scripts.</li>
      </ul>
    </td>
    <td valign="top" width="50%">
      <h3>Vivo / iQOO OriginOS Integration</h3>
      <ul>
        <li><b>Native Origin Island &amp; lock-screen media card</b> powered by <code>com.vivo.musicwidgetmix</code>.</li>
        <li><b>Live LRC lyrics</b> with 4-second refresh while playing.</li>
        <li><b>Two-way controls</b> including heart/favorite synchronization, loop, and shuffle toggles.</li>
        <li><b>System browse lists</b> and a silent <code>IMPORTANCE_DEFAULT</code> media notification channel.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h3>Personalization</h3>
      <ul>
        <li><b>Quick Themes</b> for one-tap presets (<i>Default</i>, <i>Apple</i>, <i>Google</i>, and savable <i>Custom</i> layouts).</li>
        <li><b>Theme modes</b> across <i>System</i>, <i>Light</i>, <i>Dark</i>, and <i>Vibrant</i> palettes.</li>
        <li><b>Customizable App Icons</b> with built-in color variants (Teal Glass, Red, Blue, Green, Pink) plus <b>Choose App Icon from Gallery</b>.</li>
        <li><b>Live lyric strip</b> integrated cleanly into the Now Playing backdrop.</li>
      </ul>
    </td>
    <td valign="top" width="50%">
      <h3>Performance &amp; Optimization</h3>
      <ul>
        <li><b>Single-pass lyrics glow</b> restricted to the actively moving row (<code>PHASE_MOVING</code>) — no stacked offscreen blur passes on idle lines.</li>
        <li><b>Smart blur gating</b> skipping <code>RenderEffect</code> allocations when blur radius is <code>0.dp</code> (active only above <code>0.25.dp</code>).</li>
        <li><b>ThermalGuard &amp; ambient pacing</b> stepping <code>AmbientBlobs</code> (<code>220ms → 360ms</code>) with a <code>720ms</code> floor when warm.</li>
        <li><b>Streamlined startup</b> with the appearance capsule and startup welcome/stats overlay removed.</li>
      </ul>
    </td>
  </tr>
</table>

---

## Getting Started

### Choose Your APK Variant

Download the latest release from [**GitHub Releases**](https://github.com/sudhanshu632008-hash/Musicpaglu/releases/latest):

| Variant | Package ID | APK Artifact | Best For |
| :--- | :--- | :--- | :--- |
| **Standard** | `com.sudhanshu.musicpaglu` | `MusicPaglu-v3.2.0-arm64-v8a.apk` | All Android 8.0+ (`arm64-v8a`) devices. |
| **Vivo / iQOO OriginOS** | `com.tencent.qqmusic` *(allowlisted)* | `MusicPaglu-v3.2.0-vivo-origin-arm64-v8a.apk` | Native **Origin Island** and OriginOS lock-screen media card support. |

> **Package Identity Note:** The Vivo / iQOO OriginOS build uses the `com.tencent.qqmusic` package ID to satisfy OriginOS system allowlisting for Origin Island and lock-screen media cards. It installs separately from the Standard build and **cannot coexist with QQ Music** on the same device.

### Quick Setup

1. Download the APK variant that matches your device from [**Releases**](https://github.com/sudhanshu632008-hash/Musicpaglu/releases/latest).
2. Install the APK on your Android 8.0+ (`arm64-v8a`) device (allow installing from unknown sources if prompted).
3. Open **Music Paglu** and allow required media/notification permissions.
4. Open **Sources** to enable or add your preferred audio addons, WebDAV/SMB shares, and toggle *Wait for Addon Sources* if desired.
5. Visit **Settings › Appearance** to choose your theme and app icon, and **Settings › Player › Lyrics Style** to pick between **Wave**, **Flow**, **Halo**, or **Pop**.
6. On Vivo / iQOO OriginOS devices using the OriginOS variant, enable media notifications for Origin Island and lock-screen card integration.

---

## Building from Source

### Prerequisites

* **Git** and **Android SDK** configured with `ANDROID_HOME` (or `local.properties` pointing to your SDK path)
* **JDK** compatible with the repository's Android Gradle Plugin configuration

### Automated CI Builds

Dual `arm64-v8a` release APKs (**Standard** and **Vivo / iQOO OriginOS**) are built automatically via GitHub Actions:

* Workflow: [`.github/workflows/build-music-paglu.yml`](./.github/workflows/build-music-paglu.yml)

### Local Build

```bash
# Clone the repository
git clone https://github.com/sudhanshu632008-hash/Musicpaglu.git
cd Musicpaglu

# List available Gradle build tasks and flavors
./gradlew tasks --group="build"
```

Refer to `.github/workflows/build-music-paglu.yml` for the exact flavor assembly tasks and release signing environment variables used for the Standard and Vivo OriginOS APK artifacts.

---

## Project Structure

Key documentation and release files in the repository root:

```text
Musicpaglu/
├── .github/
│   └── workflows/
│       └── build-music-paglu.yml   # GitHub Actions workflow for Standard & Vivo OriginOS APKs
├── docs/
│   └── readme/                     # Curated README screenshots & UPI QR asset
│       ├── home.jpg
│       ├── library.jpg
│       ├── now-playing.jpg
│       ├── addons.jpg
│       ├── origin-island.jpg
│       ├── appearance.jpg
│       └── upi-qr.jpg
├── Banner.png                      # Main repository hero banner
├── README.md                       # Project documentation
├── RELEASE_NOTES.md                # Version changelog (v3.2.0)
└── LICENSE                         # GNU General Public License v3.0
```

---

## Support Music Paglu

<div align="center">

<p>Help support the continued development of <b>Music Paglu</b>.<br />
<sub>Your support is completely optional and helps with development, testing devices, and audio research.</sub></p>

<table align="center">
  <tr>
    <td align="center" style="padding: 16px;">
      <img src="./docs/readme/upi-qr.jpg" alt="Support Music Paglu — UPI QR Code (sudhanshu18@nyes)" width="340" />
    </td>
  </tr>
  <tr>
    <td align="center">
      <b>Sudhanshu Singh</b><br />
      <code>sudhanshu18@nyes</code><br />
      <sub>Google Pay · PhonePe · Paytm · BHIM · Navi</sub>
    </td>
  </tr>
</table>

</div>

---

## Acknowledgements & Credits

Music Paglu builds upon the work of the open-source Android music community:

* [**LastWave**](https://github.com/Clash-Projects/LastWave-Native) — Inspiration for the Wave, Flow, Halo, and Pop lyrics modes and lyrics provider design. *(LastWave is not affiliated with and does not endorse Music Paglu.)*
* **Unison** — Lyrics provider integration.
* All upstream open-source libraries, codecs, and UI frameworks declared in the project's Gradle dependencies and third-party license notices.

---

## Contributors

* [**Sudhanshu Singh (@sudhanshu632008-hash)**](https://github.com/sudhanshu632008-hash) — Creator & Maintainer

See the full repository contributor list on [**GitHub Contributors**](https://github.com/sudhanshu632008-hash/Musicpaglu/graphs/contributors).

---

## Translations

Community translations are welcome. If you would like to help localize Music Paglu into additional languages, feel free to open an issue or submit a Pull Request with updated string resources.

---

## Disclaimer

Music Paglu is a free, open-source, non-commercial project licensed under the [**GNU General Public License v3.0 (GPL-3.0)**](./LICENSE).

* **No Affiliation:** Music Paglu is an independent project and is not affiliated with, endorsed by, or sponsored by Google LLC, YouTube, YouTube Music, Vivo, iQOO, Tencent / QQ Music, Tidal, Qobuz, JioSaavn, or LastWave.
* **Third-Party Addons & Content:** Music Paglu does not host, supply, approve, or distribute copyrighted audio or third-party addons. Users are solely responsible for the sources, addons, and content they choose to access.
* **Trademarks:** All product names, logos, and trademarks belong to their respective owners.

---

<div align="center">
  <sub><b>Music Paglu</b> · Developed by <a href="https://github.com/sudhanshu632008-hash">Sudhanshu Singh</a> · <a href="https://github.com/sudhanshu632008-hash/Musicpaglu">Repository</a> · <a href="https://github.com/sudhanshu632008-hash/Musicpaglu/releases/latest">Latest Releases</a> · <a href="./LICENSE">GPL-3.0 License</a></sub>
</div>
