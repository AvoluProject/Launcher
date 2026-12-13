# Build 01: Spatial Foundation

## Scope
- Establish the independent Spatial Launcher app identity.
- Keep existing Kotlin package/class paths stable.
- Introduce a shared Material You + Spatial token layer.
- Route the common rounded component surface factory through a native Canvas drawable.
- Preserve the upstream launcher feature and storage engines.

## Validation
CI runs unit tests and assembles a debug APK using JDK 21 and Android SDK 36. The APK is uploaded as a GitHub Actions artifact, not a production release.

## Deliberately out of scope
No Liquid Glass, blur/refraction renderer, package-wide class rename, widget-host rewrite, or privileged system integration.
