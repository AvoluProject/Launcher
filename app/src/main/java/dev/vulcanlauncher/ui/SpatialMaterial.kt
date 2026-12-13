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

    fun dockSurface(color: Int, radius: Float, density: Float, horizontalDock: Boolean): GradientDrawable =
        SpatialDockDrawable(color, radius, density, horizontalDock, edgeLight, edgeShade, palette.dark)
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


/**
 * Geometry for the floating Spatial dock. The same cross-axis extent is used for the horizontal
 * phone dock and the vertical landscape dock, so its ends stay capsule-shaped in both orientations.
 */
data class SpatialDockMetrics(
    val extentDp: Int,
    val cornerRadiusDp: Float,
    val elevationDp: Float = 8f,
)

fun spatialDockMetrics(iconSizeDp: Int, labelsEnabled: Boolean, landscape: Boolean): SpatialDockMetrics {
    val icon = iconSizeDp.coerceIn(32, 128)
    val labelBand = if (labelsEnabled && !landscape) 22 else 0
    val extent = icon + 34 + labelBand
    return SpatialDockMetrics(extentDp = extent, cornerRadiusDp = extent / 2f)
}

/** Native tonal dock shell with a directional highlight, shaded rim and no blur dependency. */
class SpatialDockDrawable(
    private val baseColor: Int,
    private val radius: Float,
    private val density: Float,
    private val horizontalDock: Boolean,
    private val edgeLight: Int,
    private val edgeShade: Int,
    private val dark: Boolean,
) : GradientDrawable() {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = density.coerceAtLeast(1f)
    }
    private val highlightColor = blend(baseColor, Color.WHITE, if (dark) 0.12f else 0.22f)
    private val shadeColor = blend(baseColor, Color.BLACK, if (dark) 0.22f else 0.09f)

    init {
        shape = RECTANGLE
        setColor(baseColor)
        cornerRadius = radius
    }

    override fun draw(canvas: Canvas) {
        super.draw(canvas)
        val b = bounds
        if (b.width() <= density * 2f || b.height() <= density * 2f) return

        val inset = (density * 0.85f).coerceAtLeast(0.75f)
        val rect = RectF(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset)
        val r = (radius - inset).coerceAtLeast(0f)
        val x1 = if (horizontalDock) rect.left else rect.right
        val y1 = if (horizontalDock) rect.bottom else rect.top

        fill.shader = LinearGradient(
            rect.left, rect.top, x1, y1,
            intArrayOf(highlightColor, baseColor, shadeColor),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(rect, r, r, fill)

        val inner = RectF(rect).apply { inset(density * 0.7f, density * 0.7f) }
        val innerRadius = (r - density * 0.7f).coerceAtLeast(0f)
        rim.shader = LinearGradient(
            rect.left, rect.top, x1, y1,
            intArrayOf(edgeLight, edgeShade),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(inner, innerRadius, innerRadius, rim)
        fill.shader = null
        rim.shader = null
    }
}
