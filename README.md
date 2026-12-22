# Bee Music (`com.bee.music`) — v1.2.0

Minimalist Android music player built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Media3 (ExoPlayer)**.

## What's Fixed in v3
- **FullPlayerScreen (`Now Playing`):** Tapping the floating mini-player now opens the full-screen player with large album art, live seek bar, play/pause, next, and previous controls.
- **All 5 Fixed Themes are Light (White):** `Neon Lime`, `Minimal White`, `Warm Terracotta`, `Teal Yellow`, and `Navy Coral` now use `lightColorScheme` with matching `secondaryContainer` & `surfaceContainer` tokens.
- **Home Screen & Navigation Bar Colors Fixed:** Active chips (`All`, `Folders`, etc.) and bottom navigation bar indicator pills now strictly follow the selected theme instead of falling back to Material 3 purple.
