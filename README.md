# PLAY

**PLAY** is an offline-first Android video player built with Kotlin, Jetpack Compose, and AndroidX Media3.

## Project goals

- Play video files stored locally on the device.
- Import multiple videos through Android's Storage Access Framework.
- Copy imported videos into app-private storage so they remain available if the gallery original is deleted.
- Provide Dark, Light, and System appearance modes.
- Support playback speed, seeking, mute, subtitles, and touch gestures.
- Remember playback positions and organize videos into playlists.
- Keep the core experience usable without network access.

## Privacy

PLAY does not require an account, backend, cloud storage, analytics, or an internet connection for local playback. When a user imports a video, PLAY copies it into the app's private files directory. The copy remains available offline and is independent of the original gallery file. Copies are removed if the app is uninstalled or its app data is cleared.

## Current implementation status

The first Android MVP is in the repository:

- Home and Library screens with multi-select local video import.
- Imported videos copied into app-private storage; playback uses the private copy.
- Video library paths and playback positions persisted locally.
- Local playback using Media3 ExoPlayer.
- Dark, Light, and System theme selection.
- Basic mute and playback-speed controls.
- Playback position saved locally when leaving the player.
- GitHub Actions workflow configured to build a debug APK.

Still planned: Room-backed library metadata, playlists, subtitle file selection, gesture controls, robust missing-file relinking, and expanded playback settings. The current MVP is not feature-complete.

## Tech stack

- Kotlin
- Jetpack Compose + Material 3
- AndroidX Media3 / ExoPlayer
- Room (planned for persistent library metadata and playback history)
- GitHub Actions for automated APK builds

## Build

Open this repository in a recent Android Studio version with Android SDK 37 installed, then sync and build the `:app` module.

GitHub Actions also builds a debug APK on pushes and pull requests to `main`.

## Minimum Android version

Android 7.0 (API 24).

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).
