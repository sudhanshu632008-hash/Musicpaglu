# v3.1.1

A focused performance, UI elasticity, blur/theme consistency, and download engine release building on **v3.1.0**.

---

## Download System Upgrades

* **Flexible Download Organization:** Added configurable download folder structures—choose between **Single Folder**, **By Artist**, **By Album**, or **Artist / Album / Song**—alongside customizable download destination paths under **Settings › Downloads**.
* **Faster Parallel Downloads:** Upgraded batch download throughput with **4 parallel download workers**, larger stream buffers, smoother queue handling, cleaner cancellation, and consistent progress reporting.

---

## UI Elasticity, Blur & Visual Fixes

* **Major UI Elasticity Improvements:** Refined elastic touch physics, press/stretch response, and liquid droplet dock interactions for a noticeably more tactile and responsive feel across interactive controls.
* **Blur & Live Appearance Fixes:** Fixed multiple areas where dynamic blur, glass effects, and live appearance changes failed to apply or retain properly—resolving backdrop snapshot observation, shape highlight caching, and live syncing across theme switches, style changes, and back navigation.
* **Crisp Surface & Corner Highlights:** Improved glass surface clarity, corner specular highlights, and layered backdrop rendering without visual artifacts.

---

## Animations & Performance

* **More Stable & Smoother Animations:** Enabled full R8 Compose optimization paired with Baseline Profile AOT compilation for consistent **60/120fps** scrolling, page transitions, and lower frame drops.
* **Upgraded Like & Menu Motion:** Introduced a bouncier heart-pop animation with **1-second floating mini-hearts** and burst particles, alongside retuned spring physics for faster, snappier context and popup menus.
* **Lower Heat & Audio Stability:** Improved stream fallback reliability alongside lock-free audio buffering and low-allocation DSP paths for cooler, stutter-free playback.

---

## Additional Polish

* **Notification & Status Icon Refinement:** Cleaned up playback and download notification icons for sharp, consistent rendering across Android versions.
* **Reliable In-App Updates:** Improved APK archive validation before installation and cleaned up update prompt formatting.

---

## Installation Notes

* **Architecture:** `arm64-v8a` (Android 8.0 / API 26+).
* **Upgrading from v3.1.0:** Installs directly over the previous release build when signed with the same key. If upgrading from an unsigned or debug test APK, uninstall the test build first before installing this release.
