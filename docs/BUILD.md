# Build PLAY

## Requirements

- JDK 17
- Android SDK Platform 37
- Gradle 9.6.0 (the GitHub Actions workflow installs this version)

## Android Studio

1. Clone this repository.
2. Open the project root in Android Studio.
3. Install Android SDK Platform 37 when prompted.
4. Sync Gradle.
5. Run the `:app` configuration on an Android device or emulator.

## Command line

With Android SDK environment variables configured:

```bash
gradle --no-daemon :app:assembleDebug
```

The debug APK is generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

Push to `main`, open a pull request targeting `main`, or manually dispatch the Android Build workflow. Download the `PLAY-debug` artifact from the completed workflow run.
