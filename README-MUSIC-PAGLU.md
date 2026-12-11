# Music Paglu — native Android source

This repository uses Dial/BitChord as the native Android music-client base and vendors Square's Compose liquid-glass toolkit for the planned UI integration.

## Open in Android Studio / GitHub Codespaces

1. Open the repository root (the folder containing `settings.gradle.kts`).
2. Use JDK 17 as configured by the upstream Android build.
3. Install Android SDK 37 and NDK/CMake versions required by `app/build.gradle.kts`.
4. Sync Gradle, then build the `app` module. On a local machine with the Android SDK configured, the root settings file includes the Android module.
5. Review `INTEGRATION_STATUS.md` before treating any feature as complete.

## Upstream projects

- Dial: https://github.com/shteeeb/Dial
- Square: https://github.com/Lelonio/Square

## Licensing

See `LICENSE-DIAL-GPL-3.0`, `LICENSE-SQUARE-GPL-3.0`, and the retained upstream notices. This derivative is intended to remain GPL-3.0.
