package com.pradumcodes.moneko.util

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
}
