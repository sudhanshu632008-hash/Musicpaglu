# Music Paglu — Neo Brutalist Beta Integration Notes

## Scope of this experimental source ZIP

This branch-style source snapshot adds **Neo Brutalist** as a fourth Quick Themes preset and wires its visual foundation into the existing root Compose theme. It does not alter the package/application ID, launcher assets, playback engine, providers, codecs, DSP, queue, downloads, lyrics implementation, production release configuration, or release tags.

## Implemented

- Added `QuickTheme.NEO_BRUTALIST` to the existing Quick Themes enum and preset mapping.
- Added a selectable `Neo Brutalist · BETA` entry to the existing Quick Themes segmented selector.
- Added a compact colour preview using warm paper, black ink, cobalt, acid yellow and muted vermilion.
- Added a dedicated Material 3 colour scheme and sharper global shape scale, activated only while the Neo Brutalist preset is the active Quick Theme.
- Kept existing Default, Apple and Google presets unchanged in their preset values.
- Added a focused unit test for the new preset's values, matching and persistence key recognition.

## Current design tokens

- Paper: `#F3EEDC`
- Surface: `#FFF9E9`
- Ink: `#111111`
- Cobalt: `#2457E6`
- Acid yellow: `#E8F04A`
- Vermilion: `#E45B45`

## Important verification limitation

A complete UI-by-UI migration has **not** been completed in this snapshot. Components that draw hard-coded colours, shapes, shadows or custom Canvas graphics may retain parts of their previous appearance. The new Material 3 scheme and shape scale affect components that consume `MaterialTheme`, but they do not automatically rewrite every bespoke component.

The Gradle test/build attempt could not start because the Gradle wrapper distribution was not cached and this environment could not resolve `services.gradle.org` (`UnknownHostException`). Therefore no successful compile, unit-test run, APK build, emulator run or physical-device test is claimed.

## Next implementation pass

Continue the full component audit, prioritising Now Playing, Mini Player, navigation, song/album/artist rows, library/detail screens, sheets, dialogs, menus, settings controls, loading/empty/error states and custom drawing surfaces. Replace hard-coded styling with theme-aware tokens while keeping existing visual behaviour unchanged when Neo Brutalist is inactive.
