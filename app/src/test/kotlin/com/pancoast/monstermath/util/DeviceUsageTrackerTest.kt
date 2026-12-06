package com.pancoast.monstermath.util

import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceUsageTrackerTest {
    @Test
    fun mergeEventIntoJson_aggregatesSessionsAndEvents() {
        val first = DeviceUsageTracker.mergeEventIntoJson(
            existingJson = null,
            appName = "MonsterMathApp",
            incrementSession = true,
            type = "screen_view",
            screen = "MainActivity"
        )
        val second = DeviceUsageTracker.mergeEventIntoJson(
            existingJson = first,
            appName = "MonsterMathApp",
            incrementSession = true,
            type = "screen_view",
            screen = "MainActivity"
        )
        assertTrue(second.contains("\"sessions\": 2"))
        assertTrue(second.contains("\"count\":2"))
    }
}
