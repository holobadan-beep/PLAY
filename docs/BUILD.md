# Build PLAY

## Requirements

- JDK 17
- Gradle 9.6.0
- Android SDK Platform 37

## Android Studio

1. Open this repository in Android Studio.
2. Configure the Gradle distribution as a local Gradle 9.6.0 installation.
3. Install Android SDK Platform 37 when prompted.
4. Sync the project and run the `:app` configuration on a device or emulator.

This repository currently does not include the binary Gradle Wrapper JAR. The GitHub Actions workflow installs the pinned Gradle version directly.

## Command line

With JDK 17 and Android SDK environment variables configured:

```bash
gradle --no-daemon :app:assembleDebug
```

The debug APK is generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

Push to `main`, open a pull request targeting `main`, or manually dispatch the Android Build workflow. Download the `PLAY-debug` artifact from the completed workflow run.
