# Build 02: Spatial Dock

## Scope
- Add a first-class **Spatial** dock background option to the existing launcher settings.
- Render the dock with a native Canvas tonal shell, directional highlight and shaded rim.
- Use pill geometry that adapts to portrait and landscape layouts and reserves the label band only where labels are shown.
- Add a bounded spring response to dock icon press/release and dock reveal.
- Preserve the existing dock paging, gesture, drag/drop, icon, label and navigation-bar behavior.

## Validation
The Build 02 workflow runs the complete JVM unit-test suite and assembles one debug APK with JDK 21 and Android SDK 36. The APK is published as a GitHub Actions artifact.

## Notes
The new style is opt-in. Existing Housing, Glass, None, Rectangle, Rounded and Card settings remain available. The renderer uses Android Canvas and does not introduce blur, Liquid Glass, Compose or third-party runtime dependencies.
