![Music Paglu v4.1.4](https://raw.githubusercontent.com/sudhanshu632008-hash/Musicpaglu/main/UpdateBanner.png?v=3)

# Music Paglu v4.1.4

Full-screen Lock Screen Player, Complete Offline Mode, Independent Per-Song Custom Cover Art, Best Part jump, smoother playlists & library transitions, cleaner top-bar menus, and stability & security upgrades across Universal, Vivo / iQOO OriginOS, and Lite editions.

## What's New

### Full-Screen Lock Screen Player
- **Dedicated Lock Screen Experience:** Full-bleed edge-to-edge album artwork, Tall Artwork (3:4), Canvas support, synced lyrics, Music Paglu branding, and smooth playback controls directly over your lock screen. *(Credit: BitChord for the Lock Screen Player design & implementation inspiration.)*
- **Direct Settings Access:** Added a dedicated **Lock Screen** tile right inside **Settings → Look & Interface** so you can toggle and customize lock screen playback without searching.

### Complete Offline Mode
- **True Offline Home Screen:** Dedicated offline experience that hides online feeds, suggestions, and streaming chips while keeping your downloaded and local library front and center.
- **Offline Recently Played Shelf:** Quickly resume your recently played downloaded and local tracks even without an internet connection.
- **Strict Offline Guard & Quick Access:** Offline Mode blocks accidental streaming requests and is accessible in one tap from the Home, Playlists, Library, and Profile menus as well as **Settings → Playback**.

### Best Part Jump
- **Jump Straight to the Hook:** Tap the theme-matched **Best Part** pill on the Now Playing screen to jump directly to the most replayed section or chorus of a track.
- **Smart Auto-Hide & Reappear:** Automatically disappears once playback passes the Best Part timestamp and smoothly reappears if you rewind before it, with a lightweight background fetch that never slows down song startup.
- **Toggleable in Settings:** Turn **Best Part** ON or OFF anytime under **Settings → Player → Toggle Visibility**.

### Independent Per-Song Custom Cover Art
- **Per-Song Artwork Customization:** Set or remove a custom cover directly from any song's 3-dot menu—keyed strictly per individual track so changing one song never overwrites an album or other songs.
- **PNG Transparency & Dynamic Color Matching:** Supports JPG, WebP, and transparent PNG images across Home, Library, Queue, Mini-Player, Now Playing, Lock Screen, and MediaSession, feeding directly into dynamic player and lock-screen background gradients.

### UI Polish, Animations & New Year 2027
- **Cleaner Menus & Top Bar:** Consolidated top-right pills across Home, Playlists, and Library into a clutter-free 2-icon layout, and upgraded the top-right Profile & Settings popup to the same frosted glass menu style as the Home menu.
- **Smooth Playlists & Library Transitions:** Added fluid open and close transitions for Home playlist cards and Library rows with crisp square-artwork morphing and zero minimize artifacts.
- **New Year 2027 Celebration:** Added a subtle 2027 badge and live countdown beside the Home logo with a festive kinetic 2026 → 2027 launch celebration through the first week of January.

### Stability, Playback & Security Fixes
- **Core Stability & Audio Safety:** Fixed service teardown race conditions during crossfade/fade-out, guarded native DSP handles with thread-safe references, fixed Cast next/previous track routing, and prevented coroutine cancellation leaks.
- **Network & Privacy Hardening:** Added strict local/private-network SSRF protection for addon fetches, enforced provider host verification, and excluded sensitive addon credentials from Android cloud backups.
- **Three Optimized Editions:** Ships as **Universal** (`MusicPaglu-v4.1.4-arm64-v8a.apk`), **Vivo / iQOO OriginOS** (`MusicPaglu-v4.1.4-vivo-origin-arm64-v8a.apk`), and ultra-light **Lite** (`MusicPaglu-v4.1.4-lite-arm64-v8a.apk`), with full in-app update download and one-tap **Install Now** support across all editions.
