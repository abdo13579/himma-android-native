package com.himma.app.domain.text

import kotlin.math.abs

/**
 * Formats stack plate counts following Arabic grammatical number rules:
 * - 1 -> "بلاطة"
 * - 2 -> "بلاطتين"
 * - 3..10 -> "<n> بلاطات"
 * - 11..∞ (and 0 or fractional values) -> "<n> بلاطة"
 *
 * In English:
 * - 1 -> "1 plate"
 * - otherwise -> "<n> plates"
 */
object StackPlatesFormatter {

    fun format(count: Double, isArabic: Boolean): String {
        val cleanNumber = formatNumber(count)
        val isWhole = abs(count % 1.0) < 1e-6
        val intValue = count.toInt()

        if (!isArabic) {
            return if (isWhole && intValue == 1) "1 plate" else "$cleanNumber plates"
        }

        if (isWhole) {
            return when (intValue) {
                1 -> "بلاطة"
                2 -> "بلاطتين"
                in 3..10 -> "$cleanNumber بلاطات"
                else -> "$cleanNumber بلاطة"
            }
        }
        return "$cleanNumber بلاطة"
    }

    private fun formatNumber(value: Double): String {
        return if (abs(value % 1.0) < 1e-6) {
            value.toInt().toString()
        } else {
            value.toBigDecimal().stripTrailingZeros().toPlainString()
        }
    }
}
