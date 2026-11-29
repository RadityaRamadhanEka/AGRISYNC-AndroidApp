package com.example.myapplication

import com.example.myapplication.data.AgriCalculations
import com.example.myapplication.data.FoliageHealthTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgriCalculationsTest {

    @Test
    fun calculateBepProjection_returnsLossBelowBreakEven() {
        val result = AgriCalculations.calculateBepProjection(currentHarvestKg = 80f)
        assertFalse(result.isProfit)
        assertFalse(result.isBreakEven)
        assertEquals(-454_400, result.estimatedNetRp)
    }

    @Test
    fun calculateBepProjection_returnsBreakEvenAtTarget() {
        val result = AgriCalculations.calculateBepProjection(currentHarvestKg = 112f)
        assertFalse(result.isProfit)
        assertTrue(result.isBreakEven)
        assertEquals(0, result.estimatedNetRp)
    }

    @Test
    fun calculateBepProjection_returnsProfitAboveBreakEven() {
        val result = AgriCalculations.calculateBepProjection(currentHarvestKg = 150f)
        assertTrue(result.isProfit)
        assertFalse(result.isBreakEven)
        assertEquals(539_600, result.estimatedNetRp)
    }

    @Test
    fun daysInMonth_handlesStandardAndLeapYears() {
        assertEquals(31, AgriCalculations.daysInMonth(monthZeroBased = 0, year = 2026))
        assertEquals(30, AgriCalculations.daysInMonth(monthZeroBased = 3, year = 2026))
        assertEquals(30, AgriCalculations.daysInMonth(monthZeroBased = 8, year = 2026))
        assertEquals(31, AgriCalculations.daysInMonth(monthZeroBased = 9, year = 2026))
        assertEquals(28, AgriCalculations.daysInMonth(monthZeroBased = 1, year = 2026))
        assertEquals(29, AgriCalculations.daysInMonth(monthZeroBased = 1, year = 2024))
        assertEquals(28, AgriCalculations.daysInMonth(monthZeroBased = 1, year = 1900))
        assertEquals(29, AgriCalculations.daysInMonth(monthZeroBased = 1, year = 2000))
    }

    @Test
    fun classifyFoliageRatios_undetectedBelowThreshold() {
        val result = AgriCalculations.classifyFoliageRatios(
            greenRatio = 0.03f,
            yellowRatio = 0.02f,
            brownRatio = 0.01f
        )
        assertEquals(FoliageHealthTier.UNDETECTED, result.tier)
        assertEquals(6, result.coveragePercent)
        assertEquals(0, result.healthScore)
    }

    @Test
    fun classifyFoliageRatios_healthyWhenGreenDominantAndLowBrown() {
        val result = AgriCalculations.classifyFoliageRatios(
            greenRatio = 0.75f,
            yellowRatio = 0.05f,
            brownRatio = 0.02f
        )
        assertEquals(FoliageHealthTier.HEALTHY, result.tier)
        assertTrue(result.healthScore in 84..97)
        assertTrue(result.spad in 38.0f..46.5f)
    }

    @Test
    fun classifyFoliageRatios_chlorosisWhenYellowDominatesBrown() {
        val result = AgriCalculations.classifyFoliageRatios(
            greenRatio = 0.20f,
            yellowRatio = 0.30f,
            brownRatio = 0.05f
        )
        assertEquals(FoliageHealthTier.CHLOROSIS, result.tier)
        assertTrue(result.healthScore in 58..78)
        assertTrue(result.spad in 26.0f..35.0f)
    }

    @Test
    fun classifyFoliageRatios_stressWhenBrownDominatesYellow() {
        val result = AgriCalculations.classifyFoliageRatios(
            greenRatio = 0.20f,
            yellowRatio = 0.05f,
            brownRatio = 0.30f
        )
        assertEquals(FoliageHealthTier.STRESS, result.tier)
        assertTrue(result.healthScore in 42..64)
        assertTrue(result.spad in 22.0f..32.0f)
    }
}
