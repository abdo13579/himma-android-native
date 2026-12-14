package com.himma.app.domain.text

import org.junit.Assert.assertEquals
import org.junit.Test

class StackPlatesFormatterTest {

    @Test
    fun `arabic follows singular, dual, plural 3-10, and singular 11 plus`() {
        assertEquals("0 بلاطة", StackPlatesFormatter.format(0.0, isArabic = true))
        assertEquals("بلاطة", StackPlatesFormatter.format(1.0, isArabic = true))
        assertEquals("بلاطتين", StackPlatesFormatter.format(2.0, isArabic = true))
        assertEquals("3 بلاطات", StackPlatesFormatter.format(3.0, isArabic = true))
        assertEquals("7 بلاطات", StackPlatesFormatter.format(7.0, isArabic = true))
        assertEquals("10 بلاطات", StackPlatesFormatter.format(10.0, isArabic = true))
        assertEquals("11 بلاطة", StackPlatesFormatter.format(11.0, isArabic = true))
        assertEquals("12 بلاطة", StackPlatesFormatter.format(12.0, isArabic = true))
        assertEquals("25 بلاطة", StackPlatesFormatter.format(25.0, isArabic = true))
        assertEquals("100 بلاطة", StackPlatesFormatter.format(100.0, isArabic = true))
        assertEquals("1.5 بلاطة", StackPlatesFormatter.format(1.5, isArabic = true))
        assertEquals("2.5 بلاطة", StackPlatesFormatter.format(2.5, isArabic = true))
    }

    @Test
    fun `english uses singular for 1 and plural otherwise`() {
        assertEquals("0 plates", StackPlatesFormatter.format(0.0, isArabic = false))
        assertEquals("1 plate", StackPlatesFormatter.format(1.0, isArabic = false))
        assertEquals("2 plates", StackPlatesFormatter.format(2.0, isArabic = false))
        assertEquals("11 plates", StackPlatesFormatter.format(11.0, isArabic = false))
        assertEquals("1.5 plates", StackPlatesFormatter.format(1.5, isArabic = false))
    }
}
