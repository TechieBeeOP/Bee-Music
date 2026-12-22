# Bee Music (`com.bee.music`) — v1.1.0

Minimalist Android music player built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Media3 (ExoPlayer)**.

## What's New in v2
- **Liquid Glass Effect (iOS 26-style):** Global toggle inside **Themes & Colors -> Appearance** that works across **all 6 themes** (`Dynamic`, `Neon Lime`, `Minimal White`, `Warm Terracotta`, `Teal Yellow`, `Navy Coral`). Applies translucent frosted cards, specular gradient borders, and translucent mini-player / navigation bar.

## Themes & Logic
- **Dynamic**: Supports `Light` / `Dark` / `System` modes and **Use system Material You** toggle.
- **Neon Lime**, **Minimal White**, **Warm Terracotta**, **Teal Yellow**, **Navy Coral**: Fixed palettes where brightness & Material You toggles are automatically disabled.

## Settings
- **LOOK & FEEL**: Themes & Colors, Customization (`Now playing` removed)
- **CONTENT**: Scan media, Library, Playlists, Images
- **PLAYBACK**: Audio
- **APP**: Backup & restore, About

## Build APK via GitHub Actions
1. Upload this repository contents to GitHub (`main` branch).
2. Open the **Actions** tab and run **Build Bee Music APK**.
3. Download `BeeMusic-Debug-APK` from the workflow artifacts.
