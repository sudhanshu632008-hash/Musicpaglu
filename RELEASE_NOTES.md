![Music Paglu v4.1.3](https://raw.githubusercontent.com/sudhanshu632008-hash/Musicpaglu/main/UpdateBanner.png?v=2)

# Music Paglu v4.1.3

> **Updating from v4.1.2?** If tapping **Install Now** inside the old v4.1.2 app does not open the installer on your phone, simply tap **Open in Browser** once to download and install **v4.1.3**. Starting with v4.1.3, in-app **Install Now** is fixed for all future updates.

Faster playback, upgraded Automix, infinite-scroll Favorite Artists, full Local & Liked sorting, pixelated font customization, and smoother animations & thermals across all 9 themes.

## What's New

### Favorite Artists & Discovery
- **Circular Infinite-Scroll Favorite Artists Picker:** Redesigned the Favorite Artists sheet into a 3-column circular artist grid with endless scroll discovery and strict zero-duplicate filtering.
- **Custom Artist-Heart Icon & Direct Artist Page Like:** Added a dedicated Artist-Heart button right beside **Play** on every artist page (whether opened from Search, Song menu, Home, or Library) and on the Library **Fav Artists** card, synced directly with the Queue **Favorite Artists** autoplay chip.
- **Full 9-Theme Styling:** Optimized the Favorite Artists sheet, Library card, and Artist page Like button with native frosted/glass surfaces and theme-matched accents across Light, Dark, AMOLED, Material You, Vibrant, Solid, Frost, Glass, and Neo-Brutalist themes.

### Library, Sorting & Playlists
- **Explicit Sorting Controls:** Added clear, frosted sort dropdown menus across **Local Music**, **Local Playlists**, and **Liked Songs** with Alphabetical (A–Z / Z–A), Date Added (Newest / Oldest), Date Modified (Newest / Oldest), and File Size (Largest / Smallest).
- **Add & Remove from Playlist Everywhere:** Fixed missing playlist actions so **Add to playlist** and **Remove from playlist** are always available from the Now Playing 3-dot menu and single-song long-press menu, even when signed out.

### Playback, Automix & Typography
- **Playback Reliability Upgrades:** Added fast-fail handling on rate-limited addons, automatic IPv4-first DNS retry fallback on dual-stack network errors, and a thermal-aware **Smart Track Buffering** toggle in Settings → Playback for quicker track starts.
- **Upgraded Automix Transitions:** Clamped Automix transitions to the final quarter of each track with aligned crossfade timing for cleaner, more natural song-to-song blends.
- **Pixelated Font & Size Customization:** Added a retro **Pixelated** font option with live **75%–135%** font size customization both inline in Settings → Appearance and inside the full-screen font customizer.

### Animations, Thermals & In-App Updater
- **Glitch-Free Like Heart & Smoother Lyrics:** Replaced bitmap-cached heart particles with pure GPU vector paths to eliminate visual glitches during Like animations, quantized per-line lyrics blur to stop GPU frame-drops, and refined the magnetic-pull lyrics curve.
- **Fluid Settings Animations & Proactive Thermals:** Restored unhurried, fluid Settings morph timing with zero-jitter GPU optimizations and tightened proactive thermal throttling so playback and visuals stay cool on long sessions.
- **Faster, More Reliable In-App Updates:** Upgraded in-app APK downloads with 256 KB buffered streaming, throttled progress updates, automatic IPv4 retry on network hiccups, instant cached-APK reuse, instant download cancel, immediate **Install Now** launch, and a crisp 16:9 update banner.
- **Ultra-Light Music Paglu Lite Edition (Low Storage, Low RAM & Lite UI):** Stripped heavy offline ML models & native runtimes exclusively from the Lite APK (~60% smaller download), tightened audio/canvas caches (128 MB default / 64 MB floor, 32 MB canvas cap, no whole-track background pre-caching), reduced ExoPlayer & UI RAM buffers, and enabled lite animations, lighter Liquid Glass, and elasticity-off exclusively on Lite—while Universal and Vivo Origin editions remain full-featured.
