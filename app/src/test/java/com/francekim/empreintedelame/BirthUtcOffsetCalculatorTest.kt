package com.francekim.empreintedelame

import com.francekim.empreintedelame.domain.calculator.BirthUtcOffsetCalculator.calculateOffsetMinutes
import org.junit.Assert.assertEquals
import org.junit.Test

class BirthUtcOffsetCalculatorTest {
    @Test
    fun decalagesConnus() {
        assertEquals(60,   calculateOffsetMinutes("Europe/Paris", 1970, 7, 15, 12, 0))    // pas encore d'heure d'été
        assertEquals(120,  calculateOffsetMinutes("Europe/Paris", 1990, 7, 15, 12, 0))
        assertEquals(-240, calculateOffsetMinutes("America/Toronto", 1990, 7, 15, 12, 0))
        assertEquals(-300, calculateOffsetMinutes("America/Toronto", 1990, 1, 15, 12, 0))
        assertEquals(120,  calculateOffsetMinutes("Europe/Madrid", 1990, 7, 15, 12, 0))
        assertEquals(0,    calculateOffsetMinutes("Africa/Algiers", 1975, 1, 15, 12, 0))
        assertEquals(60,   calculateOffsetMinutes("Africa/Algiers", 1990, 1, 15, 12, 0))
        assertEquals(330,  calculateOffsetMinutes("Asia/Calcutta", 1990, 1, 15, 12, 0))
        assertEquals(0,    calculateOffsetMinutes("Europe/London", 1990, 1, 15, 12, 0))
    }
}
