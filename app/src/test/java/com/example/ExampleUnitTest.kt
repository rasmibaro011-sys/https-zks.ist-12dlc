package com.example

import com.example.data.model.CrosshairStyle
import com.example.data.model.FloatingWindowConfig
import com.example.data.model.PerformanceMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun performanceModes_orderedAndBounded() {
        val multipliers = PerformanceMode.entries.map { it.targetBoostMultiplier }
        assertEquals(listOf(0.65f, 0.82f, 0.94f, 1.0f), multipliers)
        assertEquals("DIABLO", PerformanceMode.DIABLO.title)
    }

    @Test
    fun floatingWindowConfig_defaultsAreValid() {
        val config = FloatingWindowConfig()
        assertFalse(config.overlayServiceActive)
        assertTrue(config.showTelemetryWindow)
        assertEquals(CrosshairStyle.TACTICAL, config.crosshairStyle)
        assertEquals(PerformanceMode.RISE, config.performanceMode)
    }
}
