# ZYNTRA

**ZYNTRA** is a standalone Android workspace prototype. The current app foundation is an offline-first Java Android application with a dark dashboard and isolated placeholder modules.

## Android APK

The standalone Android project is in `android-app/`. It does not inject into, patch, or modify third-party applications. See [BUILD_ANDROID.md](BUILD_ANDROID.md) for the build process.

GitHub Actions workflow: [Build ZYNTRA Android APK](.github/workflows/android-apk.yml). A successful run publishes the debug APK as the `ZYNTRA-Android-debug` artifact.

## Current status

- Android application scaffold: committed.
- Java 17 / Android SDK 35 build workflow: committed.
- APK: not yet verified; the first GitHub Actions run must complete successfully.
- UI modules are initial placeholders and will be implemented incrementally.

## Legacy source and attribution

The earlier MargyT-derived source is not part of this standalone Android app's build. Any future distribution or reuse of that legacy source must preserve its GPL-3.0-or-later licence and the additional attribution terms in the original project.

ZYNTRA is not affiliated with or endorsed by TikTok or ByteDance.
