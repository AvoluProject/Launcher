package dev.vulcanlauncher.ui

import android.animation.TimeInterpolator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp

/**
 * A compact damped-spring curve for small spatial interactions.
 * It settles at exactly 1 while allowing a restrained, bounded overshoot on the way there.
 */
class SpatialSpringInterpolator(
    private val dampingRatio: Float = 0.82f,
    private val cycles: Float = 1.35f,
) : TimeInterpolator {
    init {
        require(dampingRatio > 0f) { "dampingRatio must be positive" }
        require(cycles > 0f) { "cycles must be positive" }
    }

    override fun getInterpolation(input: Float): Float {
        val t = input.coerceIn(0f, 1f)
        if (t == 0f || t == 1f) return t
        val envelope = exp(-5.5f * dampingRatio * t)
        val phase = 2f * PI.toFloat() * cycles * t
        return (1f - envelope * cos(phase)).coerceIn(0f, 1.08f)
    }
}
