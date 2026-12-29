package com.ikea.rfid.feature.sscc

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SSCCValidatorTest {

    @Test
    fun validSSCC_returnsTrue() {
        val sscc = "373226904420446565"

        assertTrue(SSCCValidator.isValid(sscc))
    }

    @Test
    fun invalidCheckDigit_returnsFalse() {
        val sscc = "373226904420446566"

        assertFalse(SSCCValidator.isValid(sscc))
    }

    @Test
    fun invalidLength_returnsFalse() {
        val sscc = "123456789"

        assertFalse(SSCCValidator.isValid(sscc))
    }

    @Test
    fun nonNumericSSCC_returnsFalse() {
        val sscc = "37322690442044656A"

        assertFalse(SSCCValidator.isValid(sscc))
    }
}