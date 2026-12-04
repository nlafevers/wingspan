package com.wingspan.app.ui.report

import com.wingspan.app.domain.ballistics.UnitSystem
import com.wingspan.app.ui.Formatters
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppendixTextTest {

    @Test
    fun `methodology sections print no user-set values`() {
        // The appendix describes methodology; values chosen in Settings belong in the firing
        // record. No digit should appear in the effective-range or wind-buffer paragraphs.
        val digit = Regex("[0-9]")
        assertFalse(digit.containsMatchIn(AppendixText.EFFECTIVE_RANGE))
        assertFalse(digit.containsMatchIn(AppendixText.WIND_BUFFER))
    }

    @Test
    fun `methodology sections say the inputs are set by the user`() {
        assertTrue(AppendixText.EFFECTIVE_RANGE.contains("Settings"))
        assertTrue(AppendixText.EFFECTIVE_RANGE.contains("wind"))
        assertTrue(AppendixText.WIND_BUFFER.contains("Settings"))
    }

    @Test
    fun `positionLine for a GPS fix mentions GPS, accuracy and signed declination`() {
        val text = AppendixText.positionLine("P1", "GPS", 4.0, -7.3, UnitSystem.METRIC)

        assertTrue(text.contains("P1"))
        assertTrue(text.contains("GPS"))
        assertTrue(text.contains(Formatters.distance(4.0, UnitSystem.METRIC)))
        assertTrue(text.contains("-7.3"))
    }

    @Test
    fun `positionLine for a GPS fix with no accuracy says so without printing null or zero`() {
        val text = AppendixText.positionLine("P2", "GPS", null, 1.0, UnitSystem.METRIC)

        assertTrue(text.contains("accuracy not recorded"))
        assertFalse(text.contains("null"))
        assertFalse(text.contains("0 m"))
    }

    @Test
    fun `positionLine for a manual position says so and omits GPS`() {
        val text = AppendixText.positionLine("P3", "MANUAL", null, 1.0, UnitSystem.METRIC)

        assertTrue(text.contains("manual"))
        assertFalse(text.contains("GPS"))
    }

    @Test
    fun `positionLine omits the configuration tag when config is null`() {
        val text = AppendixText.positionLine("P1", "GPS", 4.0, -7.3, UnitSystem.METRIC, null)

        assertFalse(text.contains("Load configuration"))
    }

    @Test
    fun `positionLine appends the configuration tag when config is given`() {
        val text = AppendixText.positionLine("P1", "GPS", 4.0, -7.3, UnitSystem.METRIC, "B")

        assertTrue(text.contains("Load configuration B."))
    }
}
