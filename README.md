# PLAY

**PLAY** is an offline-first Android video player built with Kotlin, Jetpack Compose, and AndroidX Media3.

## Project goals

- Play video files stored locally on the device.
- Import multiple videos through Android's Storage Access Framework.
- Keep URI references instead of duplicating video files.
- Provide Dark, Light, and System appearance modes.
- Support playback speed, seeking, mute, subtitles, and touch gestures.
- Remember playback positions and organize videos into playlists.
- Keep the core experience usable without network access.

## Privacy

PLAY does not require an account, backend, cloud storage, analytics, or an internet connection for local playback. Imported document URIs are accessed through Android's document provider permissions. A reference can become unavailable if its source file is moved, deleted, or its access permission is revoked.

## Current implementation status

The first Android MVP is in the repository:

- Home and Library screens with multi-select local video import.
- Persisted read-URI permissions for selected document providers.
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

Android 6.0 (API 23).

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).
