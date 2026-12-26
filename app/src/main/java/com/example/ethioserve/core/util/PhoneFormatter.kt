package com.example.ethioserve.core.util

object PhoneFormatter {
    fun formatToEthiopian(input: String): String {
        val digits = input.filter { it.isDigit() }
        return when {
            digits.startsWith("251") && digits.length == 12 -> "+$digits"
            digits.startsWith("0") && digits.length == 10 -> "+251${digits.substring(1)}"
            digits.length == 9 && (digits.startsWith("9") || digits.startsWith("7")) -> "+251$digits"
            else -> input.trim()
        }
    }

    fun isValidEthiopianPhone(phone: String): Boolean {
        val formatted = formatToEthiopian(phone)
        val regex = Regex("^\\+251(9|7)\\d{8}$")
        return regex.matches(formatted)
    }

    fun formatForDisplay(phone: String): String {
        val formatted = formatToEthiopian(phone)
        if (isValidEthiopianPhone(formatted)) {
            val digits = formatted.removePrefix("+251")
            return "+251 ${digits.substring(0, 2)} ${digits.substring(2, 5)} ${digits.substring(5)}"
        }
        return phone
    }
}
