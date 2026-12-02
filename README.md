# Sonora — Offline Music Player for Android

Sonora is a 100% offline Android music player built with Kotlin, Jetpack Compose (Material 3), Hilt, Room, WorkManager, Coil, and AndroidX Media3 (ExoPlayer). It declares **no `INTERNET` permission** and has zero network dependencies.

## Build the Debug APK on GitHub Actions

1. Unzip `Sonora.zip`.
2. Copy all files inside `Sonora/` (including the hidden `.github/` folder and `.gitignore`) into the root of a GitHub repository.
3. Push to the `main` or `master` branch (or trigger **Build Sonora Debug APK** manually from the **Actions** tab).
4. Once the workflow finishes, download **`Sonora-debug-apk`** (`app-debug.apk`) from the workflow run's **Artifacts** section.

## Optional: Bundle Fraunces & Inter Fonts

To keep the repository free of binary font assets, `Type.kt` defaults to `FontFamily.Serif` and `FontFamily.SansSerif` so the project compiles immediately. To activate **Fraunces** and **Inter**:

1. Download the free `.ttf` files from Google Fonts (`Fraunces` and `Inter`).
2. Place them in `app/src/main/res/font/`:
   - `fraunces_regular.ttf`
   - `fraunces_semibold.ttf`
   - `fraunces_bold.ttf`
   - `inter_regular.ttf`
   - `inter_medium.ttf`
   - `inter_semibold.ttf`
3. In `app/src/main/java/com/sonora/player/ui/theme/Type.kt`, replace `FontFamily.Serif` and `FontFamily.SansSerif` with `FontFamily(Font(R.font.fraunces_regular, FontWeight.Normal), ...)`.
