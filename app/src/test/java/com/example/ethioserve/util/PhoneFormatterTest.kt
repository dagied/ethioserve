package com.example.ethioserve.util

import com.example.ethioserve.core.util.PhoneFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneFormatterTest {

    @Test
    fun formatToEthiopian_convertsLocalMobileNumber() {
        val result = PhoneFormatter.formatToEthiopian("0912345678")
        assertEquals("+251912345678", result)
    }

    @Test
    fun formatToEthiopian_convertsAlternativeMobilePrefix() {
        val result = PhoneFormatter.formatToEthiopian("0712345678")
        assertEquals("+251712345678", result)
    }

    @Test
    fun formatToEthiopian_preservesValidInternationalFormat() {
        val result = PhoneFormatter.formatToEthiopian("+251912345678")
        assertEquals("+251912345678", result)
    }

    @Test
    fun isValidEthiopianPhone_validatesCorrectNumbers() {
        assertTrue(PhoneFormatter.isValidEthiopianPhone("+251912345678"))
        assertTrue(PhoneFormatter.isValidEthiopianPhone("0912345678"))
        assertTrue(PhoneFormatter.isValidEthiopianPhone("0712345678"))
    }

    @Test
    fun isValidEthiopianPhone_rejectsInvalidNumbers() {
        assertFalse(PhoneFormatter.isValidEthiopianPhone("12345"))
        assertFalse(PhoneFormatter.isValidEthiopianPhone("0812345678"))
        assertFalse(PhoneFormatter.isValidEthiopianPhone("+1234567890"))
    }

    @Test
    fun formatForDisplay_formatsWithSpaces() {
        val display = PhoneFormatter.formatForDisplay("0912345678")
        assertEquals("+251 91 234 5678", display)
    }
}
