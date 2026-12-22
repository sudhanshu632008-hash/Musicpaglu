<div align="center">

<img src="./Banner.png" alt="Music Paglu v4.0.0 — Neo-Brutalist Open Source Android Music Player" width="100%" />

<br />
<br />

# ▌ MUSIC PAGLU `v4.0.0`

### **NEO-BRUTALIST 3D AUDIO PLAYER · 2 INBUILT ADD-ONS · ZERO-LAG 120FPS ENGINE**

<p>
  <a href="https://github.com/sudhanshu632008-hash/Musicpaglu/releases/latest">
    <img src="https://img.shields.io/badge/RELEASE-v4.0.0-FFE600?style=for-the-badge&labelColor=141414&logo=github&logoColor=FFE600" alt="Release v4.0.0" />
  </a>
  <a href="https://github.com/sudhanshu632008-hash/Musicpaglu/releases/latest">
    <img src="https://img.shields.io/badge/ANDROID-8.0%2B%20ARM64-FF6B6B?style=for-the-badge&labelColor=141414&logo=android&logoColor=FF6B6B" alt="Android 8.0+ ARM64" />
  </a>
  <a href="#01--neo-brutalist-3d-design-system">
    <img src="https://img.shields.io/badge/THEME-NEO--BRUTALIST%203D-39D353?style=for-the-badge&labelColor=141414" alt="Neo-Brutalist 3D" />
  </a>
  <a href="#03--dual-apk-editions--downloads">
    <img src="https://img.shields.io/badge/VIVO%20%2F%20iQOO-ORIGIN%20ISLAND-2962FF?style=for-the-badge&labelColor=141414" alt="Vivo Origin Island" />
  </a>
  <a href="./LICENSE">
    <img src="https://img.shields.io/badge/LICENSE-GPL--3.0-F6F1E7?style=for-the-badge&labelColor=141414" alt="GPL-3.0 License" />
  </a>
</p>

<p>
  <a href="https://github.com/sudhanshu632008-hash/Musicpaglu/releases/latest"><b>[ ⬇ DOWNLOAD v4.0.0 APKs ]</b></a>
  &nbsp;·&nbsp;
  <a href="#02--visual-showcase"><b>[ ▣ SCREENSHOTS ]</b></a>
  &nbsp;·&nbsp;
  <a href="#04--feature-architecture"><b>[ ⚙ FEATURES ]</b></a>
  &nbsp;·&nbsp;
  <a href="./RELEASE_NOTES.md"><b>[ ▤ RELEASE NOTES ]</b></a>
  &nbsp;·&nbsp;
  <a href="#07--support-music-paglu"><b>[ ♥ SUPPORT ]</b></a>
</p>

</div>

---

```text
+==================================================================================+
|  MUSIC PAGLU v4.0.0  //  OPEN-SOURCE AUDIOPHILE ANDROID PLAYER                   |
+----------------------------------------------------------------------------------+
|  [■] UI ENGINE    :: NEO-BRUTALIST 3D PRESS PHYSICS  +  HARD INK SHADOWS         |
|  [■] PERFORMANCE  :: R8-MINIFIED 120FPS COMPOSE  +  REAL-TIME THERMAL GUARD      |
|  [■] AUDIO PATH   :: BIT-PERFECT USB DAC  +  24-BIT / 192 kHz HI-RES FLAC        |
|  [■] ADD-ONS      :: 2 INBUILT ADD-ON SUPPORT  +  MULTI-SOURCE STREAMING         |
|  [■] ORIGINOS     :: DEDICATED VIVO / iQOO ORIGIN ISLAND EDITION                 |
+==================================================================================+
```

**Music Paglu** is a free, open-source, native Android music player crafted with **Jetpack Compose**, **Media3 / ExoPlayer**, and a custom **C++ native audio & DSP engine**. Designed for listeners who refuse to choose between **raw tactile aesthetics**, **120fps thermal-controlled fluidity**, and **bit-perfect audiophile playback**.

---

## 01 // NEO-BRUTALIST 3D DESIGN SYSTEM

Version **4.0.0** overhauls every screen, drawer, popup menu, and player layout with a unified Neo-Brutalist visual identity and custom **`P` soundwave branding**:

| Color Token | Hex | Role in Music Paglu v4.0.0 |
| :--- | :--- | :--- |
| ![Acid Yellow](https://img.shields.io/badge/ACID%20YELLOW-%23FFE600-FFE600?style=flat-square&labelColor=141414) | `#FFE600` | High-visibility floating Mini-Player, active chips, save CTAs & tactile press highlights |
| ![Coral](https://img.shields.io/badge/CORAL-%23FF6B6B-FF6B6B?style=flat-square&labelColor=141414) | `#FF6B6B` | Signature 3D Play/Pause focal button, Liked Songs hero card & heart actions |
| ![Mint](https://img.shields.io/badge/MINT-%2339D353-39D353?style=flat-square&labelColor=141414) | `#39D353` | Pixel-perfect capsule scrubber fill, active switches & live audio status badges |
| ![Cobalt](https://img.shields.io/badge/COBALT-%232962FF-2962FF?style=flat-square&labelColor=141414) | `#2962FF` | Selected floating dock tab, active queue/loop controls & primary dialog actions |
| ![Ink & Cream](https://img.shields.io/badge/INK%20%2F%20CREAM-%23141414%20%7C%20%23F6F1E7-F6F1E7?style=flat-square&labelColor=141414) | `#141414` / `#F6F1E7` | Crisp outlines, hard bottom-right 3D offset shadows & warm Light / Obsidian Dark surfaces |

* **Physical 3D Press Depth:** Buttons, pills, switches, dock tabs, and action cards translate down on touch, reducing shadow depth with subtle haptic feedback and springing smoothly back on release.
* **Custom `P` Soundwave Identity:** Applied consistently across adaptive launcher icons, monochrome themed icons, custom icon packs (Teal Glass, Red, Blue, Green, Pink), animated splash reveal, homescreen header (with live dual-harmonic playing equalizer animation + seasonal festive touch), and about screen.
* **Universal Theme & Layout Parity:** Works seamlessly across **Default**, **Apple**, **Google**, and **Neo-Brutalist** quick themes, **Apple Music / YouTube Music / Material You** player layouts, and **Match App / Glass / Frost / Solid** player styles—including full theming on the Audio Pipeline visualizer, `...` song menus, Queue drawer, Lyrics view, Library, and Settings sub-pages.

---

## 02 // VISUAL SHOWCASE

<div align="center">

<table>
  <tr>
    <td align="center" width="33%">
      <img src="./docs/readme/home.jpg" width="230" alt="Music Paglu v4.0.0 — Neo-Brutalist Home Screen" /><br />
      <b>[ 01 · HOME ]</b><br />
      <sub>Custom P logo · 3D mood chips · Speed Dial · Yellow Mini-Player</sub>
    </td>
    <td align="center" width="33%">
      <img src="./docs/readme/now-playing.jpg" width="230" alt="Music Paglu v4.0.0 — Neo-Brutalist Now Playing" /><br />
      <b>[ 02 · NOW PLAYING ]</b><br />
      <sub>Coral 3D Play/Like · Precision Scrubber · Automix · 3D Pill Bar</sub>
    </td>
    <td align="center" width="33%">
      <img src="./docs/readme/library.jpg" width="230" alt="Music Paglu v4.0.0 — Neo-Brutalist Library" /><br />
      <b>[ 03 · LIBRARY ]</b><br />
      <sub>Coral Liked Songs Card · Colored 3D Category Badges · Floating Dock</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="./docs/readme/appearance.jpg" width="230" alt="Music Paglu v4.0.0 — Appearance & App Icons" /><br />
      <b>[ 04 · APPEARANCE ]</b><br />
      <sub>One-Tap Quick Themes · Neo-Brutalist Toggle · Custom P Icon Grid</sub>
    </td>
    <td align="center" width="33%">
      <img src="./docs/readme/addons.jpg" width="230" alt="Music Paglu v4.0.0 — Modular Audio Addons" /><br />
      <b>[ 05 · ADD-ONS ]</b><br />
      <sub>2 Inbuilt Add-on Support · Source Switching · Lossless Quality Control</sub>
    </td>
    <td align="center" width="33%">
      <img src="./docs/readme/origin-island.jpg" width="230" alt="Music Paglu v4.0.0 — Vivo / iQOO Origin Island" /><br />
      <b>[ 06 · ORIGIN ISLAND ]</b><br />
      <sub>Native Vivo / iQOO Live Capsule · Album Art · Real-Time Lyrics</sub>
    </td>
  </tr>
</table>

</div>

---

## 03 // DUAL APK EDITIONS & DOWNLOADS

Grab the right build from [**GitHub Releases**](https://github.com/sudhanshu632008-hash/Musicpaglu/releases/latest). Both APKs are **R8-minified**, **ART Baseline Profile compiled**, and built for **`arm64-v8a`**:

| Edition | Release APK | Package Name | Best For |
| :--- | :--- | :--- | :--- |
| ![Universal](https://img.shields.io/badge/UNIVERSAL-STANDARD-FFE600?style=flat-square&labelColor=141414) | `MusicPaglu-v4.0.0-arm64-v8a.apk` | `com.sudhanshu.musicpaglu` | All Android 8.0+ phones & tablets |
| ![OriginOS](https://img.shields.io/badge/VIVO%20%2F%20iQOO-ORIGIN%20ISLAND-2962FF?style=flat-square&labelColor=141414) | `MusicPaglu-v4.0.0-vivo-origin-arm64-v8a.apk` | `com.tencent.qqmusic` | Vivo & iQOO devices running **OriginOS / Funtouch OS** |

> **Vivo / iQOO Note:** The OriginOS Edition uses the `com.tencent.qqmusic` package identifier so OriginOS natively unlocks the system **Origin Island** live media pill and status-bar lyrics. If QQ Music is installed, uninstall it first—or run the Universal edition (`com.sudhanshu.musicpaglu`) instead.

---

## 04 // FEATURE ARCHITECTURE

| Module | Capabilities |
| :--- | :--- |
| **Audiophile Playback & DSP** | Native C++ audio pipeline (`musicpaglu_exclusive`, `musicpaglu_usb`, `musicpaglu_dsd`, `musicpaglu_loopmix`), Bit-Perfect USB DAC output, Hi-Res FLAC (up to 24-bit / 192 kHz), DSD playback, ReplayGain, Skip Silence, Parametric EQ, Spatial Audio, and **Automix** beat-matched crossfading |
| **Live Audio Pipeline Inspector** | Real-time signal-path breakdown from **Track Info** → **Decoder** → **Resampler** → **Output**, displaying format, bit depth, sample rate, bitrate, PCM data rate, and hardware routing |
| **Zero-Lag 120fps + Thermal Guard** | Full R8 optimization, **zero-IPC optimistic Queue drag-and-drop** via GPU `graphicsLayer`, and real-time **`ThermalGuard`** (`PowerManager` thermal listener + Battery Saver) that adaptively scales glass/blur passes and pauses decorative loops when warm or backgrounded |
| **2 Inbuilt Add-on Support** | Modular multi-source audio & lyrics addon engine with per-track audio source switching, lossless quality upgrading, offline downloads, and local library/cache management |
| **Synced Lyrics Engine** | Word-by-word and line-synced lyrics across **Wave**, **Flow**, **Halo**, and **Pop** visual modes with adaptive bright/dark artwork contrast, translations, and per-song lyrics offset |
| **Slidable Floating Dock** | Tactile floating navigation bar (`Home`, `Podcasts`, `Library`, `Search`) with swipeable selection and a themed long-press quick-jump menu (`Playlists`, `Explore`, `Mixes`, `For You`) |

---

## 05 // BUILDING FROM SOURCE

### Requirements
* **JDK 21** · **Android SDK** (API 36 / Build Tools 37.0.0) · **Android NDK 27+** · **CMake 3.22.1**

### Build Commands

```bash
# Universal Release APK (com.sudhanshu.musicpaglu)
./gradlew :app:assembleProdRelease -Parm64Only

# Vivo / iQOO OriginOS Release APK (com.tencent.qqmusic)
./gradlew :app:assembleVivoOriginRelease -Parm64Only

# Local R8-Optimized Performance Build (no release keystore needed)
./gradlew :app:assembleProdBenchmark -Parm64Only -PnoBenchmarkSuffix
./gradlew :app:assembleVivoOriginBenchmark -Parm64Only -PnoBenchmarkSuffix
```

```text
Musicpaglu/
├── app/                            # Android application, Audio/DSP engine, Flavors (prod / vivoOrigin)
├── shared/                         # Shared KMP playback, lyrics, streaming & sync core
├── sharedUi/                       # Shared Compose UI (Neo-Brutalist tokens, Scrubber, Player)
├── .github/workflows/              # Automated dual-APK GitHub Actions release pipeline
├── docs/readme/                    # README screenshots & UPI QR asset
├── Banner.png                      # Neo-Brutalist v4.0.0 hero banner
├── README.md                       # Project documentation (v4.0.0)
├── RELEASE_NOTES.md                # Release changelog (v4.0.0)
└── LICENSE                         # GNU General Public License v3.0
```

---

## 06 // ACKNOWLEDGEMENTS & CONTRIBUTORS

* [**Sudhanshu Singh (@sudhanshu632008-hash)**](https://github.com/sudhanshu632008-hash) — Creator & Maintainer ([Contributors](https://github.com/sudhanshu632008-hash/Musicpaglu/graphs/contributors))
* [**Melo**](https://github.com/aarush-io/melo) — Design inspiration for tactile Neo-Brutalist 3D button physics and hard-shadow visual hierarchy. *(Not affiliated with Music Paglu.)*
* [**LastWave**](https://github.com/Clash-Projects/LastWave-Native) — Inspiration for the Wave, Flow, Halo, and Pop lyrics modes and lyrics provider design. *(Not affiliated with Music Paglu.)*
* **Unison** — Lyrics provider integration, along with all upstream open-source libraries, codecs, and UI frameworks declared in Gradle dependencies.

Community translations and Pull Requests are welcome!

---

## 07 // SUPPORT MUSIC PAGLU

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

## 08 // DISCLAIMER & LICENSE

Music Paglu is a free, open-source, non-commercial project licensed under the [**GNU General Public License v3.0 (GPL-3.0)**](./LICENSE).

* **No Affiliation:** Music Paglu is an independent project and is not affiliated with, endorsed by, or sponsored by Google LLC, YouTube, YouTube Music, Vivo, iQOO, Tencent / QQ Music, Tidal, Qobuz, JioSaavn, Melo, or LastWave.
* **Third-Party Addons & Content:** Music Paglu does not host, supply, approve, or distribute copyrighted audio or third-party addons. Users are solely responsible for the sources, addons, and content they choose to access.
* **Trademarks:** All product names, logos, and trademarks belong to their respective owners.

---

<div align="center">
  <sub><b>MUSIC PAGLU v4.0.0</b> · Built by <a href="https://github.com/sudhanshu632008-hash">Sudhanshu Singh</a> · <a href="https://github.com/sudhanshu632008-hash/Musicpaglu">Repository</a> · <a href="https://github.com/sudhanshu632008-hash/Musicpaglu/releases/latest">Releases</a> · <a href="./LICENSE">GPL-3.0</a></sub>
</div>
