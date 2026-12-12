package com.solanki.myapplication

import com.solanki.myapplication.ui.theme.AppThemeStyle
import com.solanki.myapplication.ui.viewmodel.ThemeScheduleHelper
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class ThemeScheduleHelperTest {

    @Test
    fun nextSwitchDelayMillis_isAlwaysBetween3And15Days() {
        val minMs = TimeUnit.DAYS.toMillis(3)
        val maxMs = TimeUnit.DAYS.toMillis(15)
        val rng = Random(42)
        repeat(100) {
            val delay = ThemeScheduleHelper.nextSwitchDelayMillis(rng)
            assertTrue("Delay $delay below 3 days", delay >= minMs)
            assertTrue("Delay $delay above 15 days", delay <= maxMs)
        }
    }

    @Test
    fun pickDifferentStyle_neverReturnsCurrentStyle() {
        val rng = Random(99)
        AppThemeStyle.entries.forEach { current ->
            repeat(20) {
                val picked = ThemeScheduleHelper.pickDifferentStyle(current, rng)
                assertNotEquals(current, picked)
            }
        }
    }
}
