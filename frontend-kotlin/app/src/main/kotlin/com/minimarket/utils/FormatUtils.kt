package com.minimarket.utils

object FormatUtils {
    fun formatCurrency(value: Double): String {
        return String.format("S/. %.2f", value)
    }

    fun formatPercentage(value: Double): String {
        return String.format("%.1f%%", value)
    }

    fun formatInteger(value: Int): String {
        return value.toString()
    }

    fun calculateChange(totalAmount: Double, paidAmount: Double): Double {
        return paidAmount - totalAmount
    }

    fun calculateTax(subtotal: Double, taxRate: Double = AppConstants.TAX_RATE): Double {
        return subtotal * taxRate
    }

    fun calculateTotal(subtotal: Double, tax: Double): Double {
        return subtotal + tax
    }
}
