# Sonora — Offline-First Music Player for Android

**Sonora** is a privacy-first, **offline-first** music player for Android built with **Kotlin**, **Jetpack Compose (Material 3)**, and **AndroidX Media3 (ExoPlayer)**. Your entire music library, listening history, playlists, Insights, and Wrapped stories live strictly on your device with **zero ads, zero tracking, and zero cloud accounts**—while optional, user-triggered network features power **Chromecast streaming** on your local Wi-Fi and **LRCLIB mass `.lrc` lyrics downloading**.

---

## Highlights

### Audio Engine, Formats & Connectivity
- **High-Res Audio Output** — Media3 ExoPlayer with float/native sample-rate `DefaultAudioSink` passthrough for pure, unaltered playback.
- **Wide Format Support** — Plays `FLAC`, `ALAC`, `Opus`, `WAV`, `MP3`, `M4A / AAC`, `OGG`, `Dolby Atmos / EAC3-JOC`, `AC3`, `WMA`, `AIFF`, and `DSF/DFF`.
- **True Gapless Playback & Quality Badges** — Seamless track transitions plus toggleable live **Quality Badges** (`HI-RES · FLAC · 24-bit · 96kHz`, `ATMOS · EAC3`, `MP3 · 320 kbps`) on Now Playing.
- **Chromecast Streaming** — Cast local audio directly from your phone to your TV or smart speakers over local Wi-Fi using the Cast button in Now Playing.
- **Android Auto Support** — Full `MediaLibraryService` browsing tree (*All Songs*, *Liked Songs*, *Albums*, *Artists*) for in-car head units.
- **Drag-and-Drop Queue Management** — Hold and drag tracks in the **Up Next** sheet with haptic feedback to reorder your queue on the fly.

### Lyrics & Library Management
- **Embedded & Synced `.lrc` Lyrics** — Automatically extracts embedded lyrics (`ID3v2 USLT`, `Vorbis LYRICS`, `M4A ©lyr`), matches local `.lrc` files, supports `.lrc` import and in-app editing, and includes a blurred full-screen lyrics view.
- **LRCLIB Mass Lyrics Downloader** — Pick any music folder in **Settings → Library & Playback** to scan every track and automatically download matching `.lrc` synced lyrics saved right beside your audio files.
- **Custom Music Folders & Thorough Scanner** — Add any folder on your device in Settings to recursively scan subfolders for tracks missed by MediaStore.
- **Metadata & Maintenance** — Permanent local metadata & cover art editor, Duplicate & Low-Bitrate Finder, and local JSON auto-backup (`Documents/Sonora/sonora_auto_backup.json`).

### Full App Skins & Deep Personalization
Switch between **6 complete, mutually exclusive UI overhauls** in **Settings → Personalization → Full App Skin**, each with live animated preview cards:
- **Sonora Classic (Default)** — Editorial serif headings, coral & lavender accents, and full individual style mixing.
- **Liquid Glass Pop** — Translucent frosted glass cards, iridescent aurora blur, and spring-damped jelly physics.
- **Phantom Kinetic** — Stark pitch-black, electric crimson & acid yellow zine with skewed HUD tabs and diagonal slash wipes.
- **Tactile Hi-Fi** — Matte hardware deck surfaces, safety-orange LEDs, monospace readouts, and dual spinning cassette reels.
- **Y2K Chrome & Aero** — Glossy 3D gel buttons, brushed silver borders, and drifting aqua bubbles.
- **Swiss Monograph** — Archival paper, crisp 1dp architectural grid rules, and serif liner-note typography.

Or stay on **Sonora Classic** and customize 10 independent UI layers, 4 Now Playing layouts, 4 home screen widgets, and 12+ Quality of Life toggles.

### Discovery, Mini-Games & Analytics
- **Home Hub** — Time-of-Day Mood Pills (*Late Night*, *Morning Focus*, *High Energy*, *Forgotten Gems*), **Jump Back In**, **This Month So Far**, and **Recently Listened Albums**.
- **Daily Five & Showtime Pack** — Daily smart picks plus a once-a-day calling-card pack reveal featuring masked character portraits and reactions.
- **Music Reels** — Vertical swipeable snippet feed with smart shuffle, preloading, double-tap heart bursts, and swipe-right to Now Playing.
- **Intro Roulette** — Fast 4-second track-guessing mini-game using your own library with combo multipliers and a local high-score board.
- **Insights, Wrapped & Character Reactions** — Monthly weighted listening stats, 10-slide annual **Sonora Wrapped**, Mini-Wrapped monthly postcards, and 200+ masked character portraits reacting to your stats, Wrapped slides, and created playlists.

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language & UI** | Kotlin, Jetpack Compose, Material 3, Palette API |
| **Architecture** | MVVM + Repository, Hilt DI, Kotlin Coroutines & Flow |
| **Audio, Auto & Cast** | AndroidX Media3 (`ExoPlayer`, `MediaLibraryService`, `CastPlayer`), Google Cast Framework |
| **Storage & Lyrics** | Room Database, Jetpack DataStore, Local MediaStore + SAF, LRCLIB (`lrclib.net`) |
| **Background & Art** | WorkManager, Coil |
| **SDK Targets** | `minSdk = 26` (Android 8.0) · `targetSdk = 35` (Android 15) |

---

## Build the Debug APK

### Option 1: GitHub Actions (Recommended)
1. Push your repository to the `main` or `master` branch (or trigger **Build Sonora Debug APK** manually from the **Actions** tab).
2. Download **`sonora-debug-apk`** (`app-debug.apk`) from the completed run's **Artifacts** section.
3. Because the repository includes a consistent `app/debug.keystore`, new builds update cleanly over existing installs.

### Option 2: Local Build (Android Studio / Gradle)
```bash
git clone https://github.com/animatedbro/Sonora-Offline-Music-Player.git
cd Sonora-Offline-Music-Player
./gradlew assembleDebug
```
The output APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
