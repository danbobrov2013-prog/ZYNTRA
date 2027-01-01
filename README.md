# ZYNTRA

**Android patcher and community fork based on MargyT 3.1.**

> This is a modified fork, not the original MargyT project and not a clean-room rewrite.

## Repository state

This GitHub repository is currently a bootstrap repository. The supplied source archive has been inspected, but the full source tree has **not yet been imported here**. Do not treat this repository as buildable or use it to distribute an APK yet.

The source contains a Python APK patcher, an Android patcher app built with Kotlin/Jetpack Compose, Java runtime additions, native hooks, a server, and regression tests.

## Branding and upstream separation

The ZYNTRA name and visual identity are new. Internal upstream package names and implementation identifiers are being retained until a separate, tested migration is possible.

The existing source still references upstream catalogue, updater, store, and API endpoints. Those services must be separated and verified before ZYNTRA can be considered independently operated.

## Licensing

The supplied MargyT source is licensed under **GPL-3.0-or-later with additional terms under GPL section 7**. Those terms require the original author/support notice to remain accessible from the mod's settings, at its original position and prominence, with its links intact. A modified build must clearly say it is modified and does not come from the original MargyT author.

ZYNTRA branding may be added beside the upstream notice; it must not replace, hide, reduce, or relocate it. A derivative distribution must remain under the same GPL terms and carry the additional terms.

Upstream source: https://git.narez.xyz/narezany/MargyT  
Upstream project channel: https://t.me/margymods

## Current verification

- Python source compilation: passed.
- Focused Python suite: 95 passed, 6 failed in the supplied snapshot.
- Full test suite: did not complete within the available run window.
- Android build: not run; Gradle and Android SDK were not available in the build environment.
- No APK is included. The patching script expects a compatible APK supplied locally by the builder.

ZYNTRA is not affiliated with or endorsed by TikTok or ByteDance.
