# Building ZYNTRA Patcher for Android

## APK build

The Android companion app is a Kotlin + Jetpack Compose Gradle project. The supported build uses JDK 17, Gradle 8.11.1, Android Gradle Plugin 8.6.1, and Android SDK 35.

### Build on GitHub

1. Open the repository's **Actions** tab.
2. Select **Build ZYNTRA Patcher APK**.
3. Press **Run workflow**.
4. Wait for the workflow to finish successfully.
5. Open the completed run and download the **ZYNTRA-Patcher-debug** artifact.
6. Extract the ZIP; it contains `app-debug.apk`.

The debug APK is signed with the standard debug key and is intended for testing. It is not a production release and cannot update an installation signed with a different key.

## AIDE compatibility

The current project uses Kotlin, Jetpack Compose, Android Gradle Plugin 8.6.1, and a two-module Gradle build. It is **not a conventional Java/XML AIDE project**. Do not import it into an older AIDE version and assume it will compile. Build it with the Gradle toolchain above, or migrate the UI and build configuration as a separate engineering task.

## Build locally

From the `patcher` directory:

```sh
gradle --no-daemon :app:assembleDebug
```

Output:

```
app/build/outputs/apk/debug/app-debug.apk
```

No signing secrets are required for the debug build. Do not commit keystores or signing passwords.
