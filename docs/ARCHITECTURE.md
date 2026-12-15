# PLAY Architecture

## Current MVP

- A single Android application module.
- Jetpack Compose for the library, navigation, and settings surfaces.
- AndroidX Media3 ExoPlayer for local video playback.
- Android Storage Access Framework via OpenMultipleDocuments for multi-select imports.
- Persisted URI read permissions and a local SharedPreferences URI index for the first MVP.

## Planned next steps

1. Move library records and playback positions into Room.
2. Add resilient URI validation and a relink flow for unavailable sources.
3. Add playlist entities and playlist management.
4. Add external subtitle selection and track preferences.
5. Add playback speed, mute, brightness/volume gestures, and seek gestures.
6. Add a dedicated player settings model and UI tests.

## Offline and privacy boundary

The Android manifest intentionally declares no INTERNET permission. Local playback uses document URIs selected by the user. A provider that exposes cloud-only files may still require connectivity; PLAY cannot make a cloud-only source available offline.

## Storage behavior

PLAY does not copy imported media. It stores URI references and requests persistable read access. Users remain responsible for keeping original files available.
