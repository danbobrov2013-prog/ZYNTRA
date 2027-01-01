# ZYNTRA

**ZYNTRA Patcher** is an independently branded community modification of MargyT. It is not the original MargyT project.

## Android APK

The Android companion app is a Kotlin + Jetpack Compose Gradle project. See [BUILD_ANDROID.md](BUILD_ANDROID.md) for build instructions and AIDE compatibility notes.

A GitHub Actions workflow is prepared at `.github/workflows/android-apk.yml`. It can build a debug APK after the complete source tree is imported into this repository. The repository currently contains bootstrap documentation only, so the workflow cannot produce an APK until that import is complete.

## Project structure

- `patcher/` — Android companion application and patcher core.
- `margyt/`, `inject/`, `native/` — upstream-derived implementation components.
- `server/` — server-side project components.
- `tests/` — regression tests and fixtures.
- `third_party/` — bundled third-party components and notices.

## Attribution and licence

This is a modified fork of MargyT. It retains the original author/support attribution and links required by the upstream additional terms. The project is distributed under GPL-3.0-or-later with the additional terms supplied in `ADDITIONAL-TERMS.md`. See [BRANDING.md](BRANDING.md) and [IMPORT_STATUS.md](IMPORT_STATUS.md).

Upstream project: https://git.narez.xyz/narezany/MargyT  
Upstream community channel: https://t.me/margymods

ZYNTRA is not affiliated with or endorsed by TikTok or ByteDance.
