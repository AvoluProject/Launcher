package dev.vulcanlauncher.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SpatialDockTest {
    @Test
    fun portraitDockUsesPillGeometryAndAddsRoomForLabels() {
        val compact = spatialDockMetrics(iconSizeDp = 64, labelsEnabled = false, landscape = false)
        val labelled = spatialDockMetrics(iconSizeDp = 64, labelsEnabled = true, landscape = false)

        assertEquals(98, compact.extentDp)
        assertEquals(49f, compact.cornerRadiusDp)
        assertEquals(120, labelled.extentDp)
        assertEquals(60f, labelled.cornerRadiusDp)
    }

    @Test
    fun landscapeDockKeepsTheSameCrossAxisSizeEvenWhenLabelsAreEnabled() {
        val withoutLabels = spatialDockMetrics(iconSizeDp = 64, labelsEnabled = false, landscape = true)
        val withLabels = spatialDockMetrics(iconSizeDp = 64, labelsEnabled = true, landscape = true)

        assertEquals(withoutLabels, withLabels)
        assertEquals(98, withLabels.extentDp)
    }

    @Test
    fun iconSizeIsClampedBeforeBuildingDockGeometry() {
        val small = spatialDockMetrics(iconSizeDp = 1, labelsEnabled = false, landscape = false)
        val large = spatialDockMetrics(iconSizeDp = 900, labelsEnabled = false, landscape = false)

        assertEquals(66, small.extentDp)
        assertEquals(162, large.extentDp)
    }
}
