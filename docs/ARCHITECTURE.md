# PLAY Architecture

## Current MVP

- A single Android application module.
- Jetpack Compose for the library, navigation, and settings surfaces.
- AndroidX Media3 ExoPlayer for local video playback.
- Android Storage Access Framework via OpenMultipleDocuments for multi-select imports.
- A local SharedPreferences index of copied video paths.
- Imported media copied from the selected document URI into `filesDir/media/videos/` on an IO dispatcher.
- Media3 playback and playback-position keys use the app-private file, not the original provider URI.

## Planned next steps

1. Move library records and playback positions into Room.
2. Add resilient URI validation and a relink flow for unavailable sources.
3. Add playlist entities and playlist management.
4. Add external subtitle selection and track preferences.
5. Add playback speed, mute, brightness/volume gestures, and seek gestures.
6. Add a dedicated player settings model and UI tests.

## Offline and privacy boundary

The Android manifest intentionally declares no INTERNET permission. Import reads the selected document URI once and stores a complete copy in app-private storage. If the selected provider exposes a cloud-only file, connectivity may be required during that initial copy; playback of a completed import is local.

## Storage behavior

PLAY stores imported media under `filesDir/media/videos/` and persists each copied file's path in SharedPreferences. Deleting or moving the original gallery file does not affect the imported copy. Clearing PLAY's app data or uninstalling PLAY removes these private copies.
