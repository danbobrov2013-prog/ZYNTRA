# Building the ZYNTRA Android app

The repository now contains a standalone Java Android application in `android-app/`. It is separate from the MargyT-derived patcher source and does not modify or inject into third-party apps.

## GitHub Actions

1. Open the repository's Actions tab.
2. Select **Build ZYNTRA Android APK**.
3. Choose **Run workflow** (or push a change under `android-app/`).
4. When the run succeeds, download the `ZYNTRA-Android-debug` artifact.
5. Extract the ZIP to get the debug APK.

The debug APK is signed with the standard Android debug key and is intended for testing. It is not a Play Store release. A production release needs a separately managed signing key; never commit that key or its password.

## Local build

Requirements: JDK 17, Android SDK 35, Gradle 8.11.1.

```sh
gradle --no-daemon :android-app:assembleDebug
```

The APK is generated under `android-app/build/outputs/apk/debug/`.

## AIDE

This is a standard Java Android project with a programmatic UI and no Kotlin or Compose dependency. AIDE compatibility still depends on the installed AIDE/Gradle plugin version; verify on the target phone before relying on it.
