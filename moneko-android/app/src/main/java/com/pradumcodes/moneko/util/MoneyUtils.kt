package com.pradumcodes.moneko.util

import java.util.Locale

object MoneyUtils {

    fun rupeesToPaise(value: String): Long {
        return value
            .trim()
            .toBigDecimal()
            .movePointRight(2)
            .longValueExact()
    }

    fun paiseToRupees(value: Long): Double {
        return value / 100.0
    }

    fun formatAmount(paise: Long): String {
        return formatRupees(paiseToRupees(paise))
    }

    fun formatRupees(rupees: Double): String {
        return String.format(Locale.getDefault(), "%,.2f", rupees)
    }

    fun formatAmountCompact(paise: Long): String {
        val rupees = paiseToRupees(paise)
        return if (rupees >= 1000) {
            String.format(Locale.getDefault(), "%.1fk", rupees / 1000.0)
        } else {
            String.format(Locale.getDefault(), "%.0f", rupees)
        }
    }
}
