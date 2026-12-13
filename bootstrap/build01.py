#!/usr/bin/env python3
"""Materialize Build 01 on top of the clean Vulcan launcher source tree."""
from pathlib import Path
import re
import sys
root = Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()

def read(rel):
    p = root / rel
    if not p.is_file():
        raise SystemExit(f"Build 01: required source file missing: {rel}")
    return p, p.read_text(encoding="utf-8")

def replace_once(text, pattern, replacement, rel):
    updated, count = re.subn(pattern, replacement, text, count=1, flags=re.MULTILINE)
    if count != 1:
        raise SystemExit(f"Build 01: expected exactly one match in {rel}, found {count}: {pattern}")
    return updated

p, s = read("app/build.gradle.kts")
s = replace_once(s, r'^(\s*applicationId\s*=\s*)"dev\.vulcanlauncher"\s*$', r'\1"app.avolu.spatiallauncher"', "app/build.gradle.kts")
s = replace_once(s, r'^(\s*versionCode\s*=\s*)38\s*$', r'\g<1>1', "app/build.gradle.kts")
s = replace_once(s, r'^(\s*versionName\s*=\s*)"0\.36"\s*$', r'\1"0.1.0"', "app/build.gradle.kts")
p.write_text(s, encoding="utf-8")

p, s = read("app/src/main/res/values/strings.xml")
s = replace_once(s, r'<string name="app_name" translatable="false">Vulcan</string>',
                 '<string name="app_name" translatable="false">Spatial Launcher</string>',
                 "app/src/main/res/values/strings.xml")
p.write_text(s, encoding="utf-8")

foreground = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#F3F5FF" android:pathData="M54,13 L88,31 L88,73 L54,94 L20,73 L20,31 Z" />
    <path android:fillColor="#536DDF" android:pathData="M54,25 L77,37 L77,65 L54,78 L31,65 L31,37 Z" />
    <path android:fillColor="#AFC1FF" android:pathData="M54,25 L77,37 L54,50 L31,37 Z" />
    <path android:fillColor="#344EAE" android:pathData="M54,50 L77,37 L77,65 L54,78 Z" />
    <path android:fillColor="#FFBE68" android:pathData="M54,37 L65,43 L54,50 L43,43 Z" />
</vector>
"""
(root / "app/src/main/res/drawable/ic_launcher_foreground.xml").write_text(foreground, encoding="utf-8")

background = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#151B2D" android:pathData="M0,0h108v108h-108z" />
</vector>
"""
(root / "app/src/main/res/drawable/ic_launcher_background.xml").write_text(background, encoding="utf-8")

spatial = r'''package dev.vulcanlauncher.ui

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable

/** Shared spatial design tokens layered over the existing Material You palette. */
data class SpatialShapeTokens(
    val compact: Float = 12f,
    val control: Float = 16f,
    val card: Float = 22f,
    val panel: Float = 28f,
    val container: Float = 32f,
)

data class SpatialMotionTokens(
    val micro: Long = 110L,
    val control: Long = 180L,
    val panel: Long = 280L,
    val workspace: Long = 360L,
    val springDamping: Float = 0.82f,
    val springStiffness: Float = 420f,
)

data class SpatialElevationTokens(
    val flat: Float = 0f,
    val raised: Float = 2f,
    val floating: Float = 6f,
    val overlay: Float = 12f,
)

/**
 * Native Material You + Spatial foundation.
 * Material You remains the semantic colour source. This layer adds shared shape, depth and
 * motion tokens without Compose, blur, refraction or third-party runtime dependencies.
 */
class SpatialMaterial(val palette: Palette) {
    val shapes = SpatialShapeTokens()
    val motion = SpatialMotionTokens()
    val elevation = SpatialElevationTokens()

    private val edgeLight = if (palette.dark) 0x24FFFFFF else 0x30FFFFFF
    private val edgeShade = if (palette.dark) 0x36000000 else 0x18000000

    fun surface(color: Int, radius: Float, stroke: Int = 0, strokeWidth: Float = 0f): GradientDrawable =
        SpatialSurfaceDrawable(color, radius, stroke, strokeWidth, edgeLight, edgeShade)
}

/** Canvas-rendered tonal surface: base fill, restrained top light and lower edge definition. */
class SpatialSurfaceDrawable(
    color: Int,
    private val radius: Float,
    stroke: Int,
    strokeWidth: Float,
    private val edgeLight: Int,
    private val edgeShade: Int,
) : GradientDrawable() {
    private val highlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        this.strokeWidth = 1f
    }
    private val wash = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    init {
        shape = RECTANGLE
        setColor(color)
        cornerRadius = radius
        if (stroke != 0 && strokeWidth > 0f) setStroke(strokeWidth.toInt().coerceAtLeast(1), stroke)
    }

    override fun draw(canvas: Canvas) {
        super.draw(canvas)
        val b = bounds
        if (b.width() <= 1 || b.height() <= 1) return
        val rect = RectF(b.left + 0.75f, b.top + 0.75f, b.right - 0.75f, b.bottom - 0.75f)
        val r = (radius - 0.75f).coerceAtLeast(0f)
        wash.shader = LinearGradient(rect.left, rect.top, rect.left, rect.bottom,
            intArrayOf(edgeLight, Color.TRANSPARENT), floatArrayOf(0f, 0.72f), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, r, r, wash)
        highlight.shader = LinearGradient(rect.left, rect.top, rect.left, rect.bottom,
            intArrayOf(edgeLight, edgeShade), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, r, r, highlight)
        wash.shader = null
        highlight.shader = null
    }
}
'''
spatial_path = root / "app/src/main/java/dev/vulcanlauncher/ui/SpatialMaterial.kt"
spatial_path.parent.mkdir(parents=True, exist_ok=True)
spatial_path.write_text(spatial, encoding="utf-8")

p, s = read("app/src/main/java/dev/vulcanlauncher/ui/Kit.kt")
old = """fun VulcanActivity.rounded(color: Int, radius: Float, stroke: Int = 0, strokeWidth: Float = dp) =
    GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius
        if (stroke != 0) setStroke(strokeWidth.roundToInt(), stroke)
    }"""
new = """fun VulcanActivity.rounded(color: Int, radius: Float, stroke: Int = 0, strokeWidth: Float = dp) =
    spatial.surface(color, radius, stroke, strokeWidth)"""
if s.count(old) != 1:
    raise SystemExit(f"Build 01: expected one rounded() factory in Kit.kt, found {s.count(old)}")
p.write_text(s.replace(old, new), encoding="utf-8")

p, s = read("app/src/main/java/dev/vulcanlauncher/VulcanActivity.kt")
if "import dev.vulcanlauncher.ui.SpatialMaterial" not in s:
    s = s.replace("import dev.vulcanlauncher.ui.Palette\n", "import dev.vulcanlauncher.ui.Palette\nimport dev.vulcanlauncher.ui.SpatialMaterial\n")
s = replace_once(s, r'    lateinit var m3: Palette',
    '    lateinit var m3: Palette\n    /** Shared native Material You + spatial surface engine. */\n    lateinit var spatial: SpatialMaterial',
    "VulcanActivity.kt")
s = replace_once(s, r'        m3 = palette\(this, darkPanels, looks\.str\("accent"\), looks\.colors\(\)\)',
    '        m3 = palette(this, darkPanels, looks.str("accent"), looks.colors())\n        spatial = SpatialMaterial(m3)',
    "VulcanActivity.kt")
p.write_text(s, encoding="utf-8")

readme = """# Spatial Launcher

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
"""
(root / "README.md").write_text(readme, encoding="utf-8")

notes = """# Build 01: Spatial Foundation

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
"""
(root / "docs/BUILD-01.md").write_text(notes, encoding="utf-8")
print("Build 01 source transformation completed.")
