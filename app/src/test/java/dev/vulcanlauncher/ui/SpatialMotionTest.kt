package dev.vulcanlauncher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpatialMotionTest {
    @Test
    fun springStartsAndSettlesAtExactEndpoints() {
        val spring = SpatialSpringInterpolator()
        assertEquals(0f, spring.getInterpolation(0f), 0f)
        assertEquals(1f, spring.getInterpolation(1f), 0f)
    }

    @Test
    fun springHasBoundedOvershootAndNeverProducesNegativeProgress() {
        val spring = SpatialSpringInterpolator()
        val samples = (0..100).map { spring.getInterpolation(it / 100f) }

        assertTrue(samples.all { it >= 0f && it <= 1.08f })
        assertTrue(samples.any { it > 1f })
    }
}
