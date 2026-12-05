# 🎧 Sonora — Offline-First Music Player for Android

**Sonora** is a vibrant, privacy-first, **offline-first** Android music player crafted with **Kotlin**, **Jetpack Compose (Material 3)**, and **AndroidX Media3 (ExoPlayer)**. 🎵

Your entire music library, listening history, playlists, Insights, and Wrapped stories live **strictly on your device** with **zero ads, zero tracking, and zero cloud accounts**—while optional, user-triggered network features power **Chromecast streaming** 📺 on your local Wi-Fi and **LRCLIB mass `.lrc` lyrics downloading** 📝.

---

## 📸 Screenshots

| 🏠 Home Hub & Daily Five | 🎶 Hi-Res Now Playing | 🎨 6 Full App Skins & Reactions |
|---|---|---|
| ![Home Hub](assets/screenshots/screen_home.png) | ![Now Playing](assets/screenshots/screen_now_playing.png) | ![Skins & Reactions](assets/screenshots/screen_skins_wrapped.png) |

---

## ✨ Highlights

### 🔊 Audiophile Engine, Formats & Connectivity
- 🎼 **High-Res Native Audio** — Media3 ExoPlayer with float/native sample-rate `DefaultAudioSink` passthrough for pure, unaltered sound.
- 💿 **Wide Format Support** — Plays `FLAC`, `ALAC`, `Opus`, `WAV`, `MP3`, `M4A / AAC`, `OGG`, `Dolby Atmos / EAC3-JOC`, `AC3`, `WMA`, `AIFF`, and `DSF/DFF`.
- 🏷️ **Live Quality Badges** — Toggleable Now Playing quality pill (`HI-RES · FLAC · 24-bit · 96kHz`, `ATMOS · EAC3`, `MP3 · 320 kbps`) in **Settings → Quality of Life**.
- 📺 **Chromecast Streaming** — Cast local audio directly from your phone to your TV or smart speakers over local Wi-Fi using the Cast button in Now Playing.
- 🚗 **Android Auto Support** — Full `MediaLibraryService` browsing tree (*All Songs*, *Liked Songs*, *Albums*, *Artists*) for in-car head units.
- 🔀 **True Gapless, Shuffle, Repeat & Drag-and-Drop Queue** — Hold and drag tracks in **Up Next** with haptic feedback to reorder your queue on the fly.

### 📝 Synced Lyrics & Smart Library
- 🎤 **Embedded & Synced `.lrc` Lyrics** — Automatically extracts embedded lyrics (`ID3v2 USLT`, `Vorbis LYRICS`, `M4A ©lyr`), pairs local `.lrc` files, supports `.lrc` import & in-app editing, and includes a blurred full-screen lyrics mode.
- 🌐 **LRCLIB Mass Lyrics Downloader** — Pick any music folder in **Settings → Library & Playback** to scan every track and save matching `.lrc` synced lyrics right beside your audio files.
- 📂 **Custom Music Folders** — Add any folder on your device in Settings to recursively scan every subfolder for tracks missed by MediaStore.
- 🧹 **Tag Editor & Maintenance** — Permanent local metadata & cover art editor, Duplicate & Low-Bitrate Finder, and local JSON auto-backup (`Documents/Sonora/sonora_auto_backup.json`).

### 🎨 6 Full App Skins & Deep Personalization
Switch anytime in **Settings → Personalization → Full App Skin** with live animated preview cards:
- ✨ **Sonora Classic (Default)** — Editorial serif headings, coral & lavender accents, and full individual style mixing.
- 🫧 **Liquid Glass Pop** — Translucent frosted glass cards, iridescent aurora blur, and spring-damped jelly physics.
- ⚡ **Phantom Kinetic** — Stark pitch-black, electric crimson & acid yellow zine with skewed HUD tabs and diagonal slash wipes.
- 📻 **Tactile Hi-Fi** — Matte hardware deck surfaces, safety-orange LEDs, monospace readouts, and dual spinning cassette reels.
- 🌐 **Y2K Chrome & Aero** — Glossy 3D gel buttons, brushed silver borders, and drifting aqua bubbles.
- 📰 **Swiss Monograph** — Archival paper, crisp 1dp architectural grid rules, and serif liner-note typography.

Or stay on **Sonora Classic** and mix **10 independent UI style layers**, **4 Now Playing styles**, **4 home screen widgets**, and **12+ Quality of Life toggles**.

### 🃏 Discovery, Mini-Games & Character Reactions
- 🕰️ **Time-of-Day Mood Pills** — One-tap *Late Night*, *Morning Focus*, *High Energy*, and *Forgotten Gems* mixes computed locally from your listening history.
- 🎴 **Daily Five & Showtime Pack** — Daily smart picks plus a once-a-day calling-card pack reveal featuring masked character portraits reacting to each track.
- 📱 **Music Reels & Intro Roulette** — Vertical swipeable snippet feed plus a 4-second track-guessing mini-game with combo multipliers and a local high-score board.
- 📊 **Insights, Wrapped & 200+ Character Reactions** — Monthly weighted analytics, 10-slide annual **Sonora Wrapped**, Mini-Wrapped monthly postcards, and 206 masked character portraits reacting to your stats, Wrapped slides, and created playlists.

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Language & UI** | Kotlin, Jetpack Compose, Material 3, Palette API |
| **Architecture** | MVVM + Repository, Hilt DI, Kotlin Coroutines & Flow |
| **Audio, Auto & Cast** | AndroidX Media3 (`ExoPlayer`, `MediaLibraryService`, `CastPlayer`), Google Cast Framework |
| **Storage & Lyrics** | Room Database, Jetpack DataStore, MediaStore + SAF, LRCLIB (`lrclib.net`) |
| **Background & Art** | WorkManager, Coil |
| **SDK Targets** | `minSdk = 26` (Android 8.0) · `targetSdk = 35` (Android 15) |

---

## 🚀 Build the Debug APK

### Option 1: GitHub Actions (Recommended)
1. Push your repository to `main` or `master` (or trigger **Build Sonora Debug APK** manually from **Actions**).
2. Download **`sonora-debug-apk`** (`app-debug.apk`) from the completed run's **Artifacts** section.
3. Because the project includes a consistent `app/debug.keystore`, new builds update cleanly over existing installs.

### Option 2: Local Build
```bash
git clone https://github.com/animatedbro/Sonora-Offline-Music-Player.git
cd Sonora-Offline-Music-Player
./gradlew assembleDebug
```
The output APK will be at `app/build/outputs/apk/debug/app-debug.apk`.
