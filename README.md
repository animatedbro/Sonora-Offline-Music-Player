# Sonora — 100% Offline Music Player for Android

**Sonora** is a privacy-first, 100% offline music player for Android built with **Kotlin**, **Jetpack Compose (Material 3)**, and **AndroidX Media3 (ExoPlayer)**. It declares **no `INTERNET` permission**, includes **zero network, analytics, or ad libraries**, and keeps your entire music library, listening history, lyrics, and Wrapped stories strictly on your device.

---

## Highlights

### Full App Skins & Deep Personalization
Switch between **6 complete, mutually exclusive UI overhauls** in **Settings → Personalization → Full App Skin**, each with live animated preview cards:
- **Sonora Classic (Default)** — Warm editorial serif headings, coral & lavender accents, and full individual style mixing.
- **Liquid Glass Pop** — Translucent frosted glass cards, iridescent aurora blur, and spring-damped jelly physics.
- **Phantom Kinetic** — Stark pitch-black, electric crimson & acid yellow zine with skewed HUD tabs and diagonal slash wipes.
- **Tactile Hi-Fi** — Matte hardware deck surfaces, safety-orange LEDs, monospace readouts, and dual spinning cassette reels.
- **Y2K Chrome & Aero** — Glossy 3D gel buttons, brushed silver borders, and drifting aqua bubbles.
- **Swiss Monograph** — Archival paper, crisp 1dp architectural grid rules, and serif liner-note typography.

Or stay on **Sonora Classic** and customize 10 independent UI layers (bottom nav bar, song rows, background atmosphere, mini-player architecture, grid frames, home header, visualizer, Now Playing buttons, screen transitions, and iconography).

### Discovery & Interactive Features
- **Home Hub** — Time-of-Day Mood Pills (*Late Night*, *Morning Focus*, *High Energy*, *Forgotten Gems*), **Jump Back In**, **This Month So Far**, and **Recently Listened Albums**.
- **Daily Five & Showtime Pack** — Daily smart picks from your own library plus a once-a-day Persona-inspired **Showtime Calling Card** pack reveal (toggleable in Settings).
- **Music Reels** — Vertical swipeable snippet feed with smart shuffle, preloading, double-tap heart bursts, and swipe-right to Now Playing.
- **Intro Roulette** — Fast 4-second track-guessing mini-game using your own songs with combo multipliers and a local high-score board (toggleable in Settings).
- **Mini-Wrapped & Annual Wrapped** — Monthly 3-slide *Last Month in 15 Seconds* postcards on Home, plus a 10-slide **Sonora Wrapped** (unlocking December 2) with soundtrack generation, archive, and PNG sharing.
- **Insights** — Monthly weighted listening stats (60% listening time / 40% qualified plays) with animated charts and shareable summary cards.

### Library, Playlists & Audio Engine
- **Smart Browsing** — Dedicated **Songs**, **Library**, **Albums**, **Artists**, and **Genres** views with A–Z fast scroller, tap-to-play, and hold-to-browse detail sheets.
- **Custom Playlists** — Sleek `+` multi-select song picker and per-playlist customization across header style, browsing layout, icon style, and motion graphics.
- **Now Playing** — 4 distinct styles (*Default*, *Bubbly Art Pop*, *Artistic Aesthetic*, *Jap R&B*), synced `.lrc` lyrics (auto-matched, file-imported, or typed in-app with blurred full-screen mode), A–B Loop, 5-band Equalizer, ReplayGain, gapless playback, playback speed, and **End-of-Track Sleep Fade-Out**.
- **Quality of Life & Maintenance** — Duplicate & Low-Bitrate Finder, permanent local metadata & artwork overrides, Shake to Skip, 4 home screen widgets, and 11+ toggles in **Settings → Quality of Life**.
- **Battery & Backup Optimized** — Hardware DSP audio offload, lifecycle-aware animations, bounded artwork decoding, and automatic local JSON backup (`Documents/Sonora/sonora_auto_backup.json`) + Android Auto Backup.

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language & UI** | Kotlin, Jetpack Compose, Material 3, Palette API |
| **Architecture** | MVVM + Repository, Hilt DI, Kotlin Coroutines & Flow |
| **Audio & Media** | AndroidX Media3 (`ExoPlayer`, `MediaSessionService`), Hardware Audio Offload |
| **Storage** | Room Database, Jetpack DataStore Preferences, Local MediaStore |
| **Background & Art** | WorkManager, Coil (local-only, zero network) |
| **SDK Targets** | `minSdk = 26` (Android 8.0) · `targetSdk = 35` (Android 15) |

---

## Build the Debug APK

### Option 1: GitHub Actions (Recommended)
1. Push your repository to the `main` or `master` branch (or trigger **Build Sonora Debug APK** manually from the **Actions** tab).
2. Once the workflow finishes, download **`sonora-debug-apk`** (`app-debug.apk`) from the run's **Artifacts** section.
3. Because the project includes a consistent `app/debug.keystore`, new APK builds update cleanly over existing installs without uninstalling your data.

### Option 2: Local Build (Android Studio / Gradle)
```bash
git clone https://github.com/animatedbro/Sonora-Offline-Music-Player.git
cd Sonora-Offline-Music-Player
./gradlew assembleDebug
```
The output APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Optional: Bundle Fraunces & Inter Fonts

To keep the repository free of binary font assets, `Type.kt` defaults to `FontFamily.Serif` and `FontFamily.SansSerif` so CI builds succeed out of the box. To activate custom **Fraunces** and **Inter** fonts:
1. Download the `.ttf` files from Google Fonts (**Fraunces** and **Inter**).
2. Place them in `app/src/main/res/font/`:
   - `fraunces_regular.ttf`, `fraunces_semibold.ttf`, `fraunces_bold.ttf`
   - `inter_regular.ttf`, `inter_medium.ttf`, `inter_semibold.ttf`
3. Update `SonoraDisplayFont` and `SonoraBodyFont` in `app/src/main/java/com/sonora/player/ui/theme/Type.kt` to load `FontFamily(Font(R.font...))`.
