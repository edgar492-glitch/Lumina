package com.example.proyectokotlin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CorrelationMathTest {
    @Test fun `perfect positive correlation`() = assertEquals(1.0, CorrelationMath.calculatePearson(listOf(
        DayRecord("1", 1, 1), DayRecord("2", 2, 2), DayRecord("3", 3, 3)
    )), 0.000001)

    @Test fun `perfect negative correlation`() = assertEquals(-1.0, CorrelationMath.calculatePearson(listOf(
        DayRecord("1", 1, 5), DayRecord("2", 2, 4), DayRecord("3", 3, 3)
    )), 0.000001)

    @Test fun `no variation is zero`() = assertEquals(0.0, CorrelationMath.calculatePearson(listOf(
        DayRecord("1", 2, 3), DayRecord("2", 2, 4)
    )))

    @Test fun `short lists are zero`() {
        assertEquals(0.0, CorrelationMath.calculatePearson(emptyList()))
        assertEquals(0.0, CorrelationMath.calculatePearson(listOf(DayRecord("1", 1, 1))))
    }

    @Test fun `demo has fourteen days and clear positive pattern`() {
        val demo = generateDemo14Days()
        assertEquals(14, demo.size)
        assertTrue(demo.all { it.mood in 1..5 })
        assertTrue(CorrelationMath.calculatePearson(demo) > 0.85)
    }
}
