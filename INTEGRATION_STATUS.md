# Music Paglu — source merge status

## What this repository is based on

- **Native Android engine and product base:** Dial / BitChord source tree, preserved as the active Android application. This retains its source providers, search, library, playback service, queue, lyrics, account/source integrations, audio processing, and Android UI architecture.
- **Liquid-glass toolkit:** Square's Compose glass source tree is vendored under `app/src/main/java/com/music/bitchord/ui/glass/square/`. The toolkit includes backdrop/refraction shaders, continuous shapes, morphing glass, elastic drag physics, liquid sliders, bottom-tab and floating-tab components, and related controls.
- **Music Paglu identity:** Android launcher label changed to Music Paglu and supplied logo copied into drawable resources.

## Important: what is and is not integrated

- Dial is the active app/core. It is not a small set of copied algorithms; the full Dial Android source tree is retained.
- Square's glass toolkit source is included and its internal package references have been rebased to the Dial app namespace and Square-only theme tokens have host-side compatibility locals.
- **The Square glass toolkit has NOT yet replaced every Dial screen/control.** Dial's existing navigation/player surfaces remain active until each Square component is deliberately connected to the matching screen and tested. In particular, the Square dock/slider/refraction toolkit is present as source, but a full screen-by-screen visual migration is not claimed complete.
- Music Paglu's supplied archive contains a web/Vite frontend alongside a partial native Android implementation. It is not used as the app engine; mixing its web runtime into this native Android app would contradict the native-only requirement. Its app logo is included.
- No claim is made that every feature of Square or Dial is enabled in Music Paglu without account setup, API credentials, platform support, or backend configuration.

## Build status

This package has been assembled and its ZIP archive is integrity-checked. A complete Android Gradle build has **not** been verified in this environment. The first GitHub Actions build is required to expose any Kotlin/Gradle integration errors. Do not treat this ZIP as a verified APK release.

## Licensing

Dial and Square source are GPL-3.0. Their license texts are retained as separate files. The combined derivative must remain GPL-3.0-compatible and preserve upstream copyright/attribution notices. The vendored Backdrop and Liquid Glass notices are retained separately.
