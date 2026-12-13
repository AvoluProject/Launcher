# Spatial Launcher

An original spatial Android launcher built on the mature native launcher core of [Vulcan](https://github.com/krishnanunnir/vulcan-launcher).

**Design language:** Material You foundations, adaptive tonal surfaces, clear elevation, spatial depth, and fluid motion. No Liquid Glass or blur-based imitation.

## Build 01: Spatial Foundation

- Independent Android application ID: app.avolu.spatiallauncher.
- Stable upstream Kotlin namespace, preserving Android component names and existing launcher internals.
- New application label and adaptive launcher icon.
- Native SpatialMaterial tokens for shapes, elevation and motion.
- SpatialSurfaceDrawable, a Canvas-based tonal surface renderer.
- Shared rounded-surface factory routed through the new renderer.
- Existing home, dock, drawer, folders, widgets, gestures and storage are retained.

## Build locally

Requirements: JDK 21 and Android SDK platform 36 / build-tools 36.0.0.

    ./gradlew --no-daemon testDebugUnitTest assembleDebug

Debug APK: app/build/outputs/apk/debug/app-debug.apk.

## Principles

- Preserve and mature the existing launcher engines instead of replacing them with mock screens.
- Keep the UI native Android Views and Canvas.
- Use Material You as the semantic colour foundation, extended by one consistent spatial design system.
- No networking, analytics, ads or unnecessary runtime dependencies.
- Each build is a separate, testable maturation step.

## Upstream attribution

Derived from Vulcan Launcher. The upstream MIT license and copyright notices are retained. This fork develops a distinct product identity and design language.
