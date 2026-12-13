# Spatial Launcher

An original spatial Android launcher built on the mature native launcher core of [Vulcan](https://github.com/krishnanunnir/vulcan-launcher).

**Design language:** Material You foundations, adaptive tonal surfaces, deliberate elevation, spatial depth and spring-based motion. No Liquid Glass or blur-based imitation.

## Current build

### Build 02 · Spatial Dock · v0.2.0

- Adds **Spatial** as a new dock background option in the existing settings.
- Adds a native Canvas dock surface with directional tonal shading and a restrained edge rim.
- Adapts the dock capsule geometry to portrait and landscape layouts, including label spacing.
- Adds bounded spring press/release feedback to dock items and spring reveal when the dock becomes visible.
- Preserves existing dock pages, scrolling, item positions, drag-and-drop, gestures, icon rendering and accessibility actions.
- Keeps the previous dock styles available.

### Build 01 · Spatial Foundation · v0.1.0

- Independent application ID: `app.avolu.spatiallauncher`.
- New application label and adaptive launcher icon.
- Shared SpatialMaterial tokens for shapes, elevation and motion.
- Canvas-rendered tonal surfaces routed through the shared rounded-surface factory.

## Build locally

Requirements: JDK 21 and Android SDK platform 36 / build-tools 36.0.0.

    ./gradlew --no-daemon testDebugUnitTest assembleDebug

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Principles

- Mature the existing launcher engines instead of replacing them with mock screens.
- Keep the UI native Android Views and Canvas.
- Use Material You as the semantic colour foundation, extended by one consistent spatial design system.
- No networking, analytics, ads or unnecessary runtime dependencies.
- Each build is a separate, testable maturation step.

## Upstream attribution

Derived from Vulcan Launcher. The upstream MIT license and copyright notices are retained. This fork develops a distinct product identity and design language.
