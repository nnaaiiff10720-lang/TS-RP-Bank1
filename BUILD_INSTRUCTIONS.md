# Build instructions

## Quick start (Android Studio — recommended)

1. **Open** the `TS-RP-Bank/` folder in Android Studio Hedgehog (2023.1.1) or newer.
2. Android Studio will:
   - Detect Gradle 8.9 from `gradle/wrapper/gradle-wrapper.properties`.
   - Download the wrapper jar automatically (or fall back to bundled Gradle).
   - Sync dependencies (this can take a few minutes the first time).
3. **Run** the `app` configuration on an emulator or device with API 26+.

If Android Studio complains about a missing `gradle-wrapper.jar`, run this once in a terminal from inside the `TS-RP-Bank/` folder:

```bash
gradle wrapper --gradle-version 8.9 --distribution-type bin
```

(Requires Gradle 8.x installed locally; Android Studio's bundled Terminal can do it too.)

## Command line

```bash
# From inside TS-RP-Bank/
./gradlew assembleDebug          # builds app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # installs on connected device
./gradlew test                   # runs unit tests
```

## Signing for release

Edit `app/build.gradle.kts` and add a `signingConfigs` block pointing at your keystore:

```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file("my-release-key.jks")
            storePassword = "..."
            keyAlias = "..."
            keyPassword = "..."
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

Then `./gradlew assembleRelease`.