package dev.vulcanlauncher.ui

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
