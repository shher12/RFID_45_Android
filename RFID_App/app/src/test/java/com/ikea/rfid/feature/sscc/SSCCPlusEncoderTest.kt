package com.ikea.rfid.feature.sscc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SSCCPlusEncoderTest {

    @Test
    fun encodeDocumentExample_returnsCorrectEPC() {
        val sscc = "373226914126011844"

        val expectedEpc = "F96373226914126011844000"

        assertEquals(expectedEpc, SSCCPlusEncoder.encode(sscc))
    }

    @Test
    fun encodePalletExample_returnsCorrectEPC() {
        val sscc = "373226904420446565"

        val expectedEpc = "F96373226904420446565000"

        assertEquals(expectedEpc, SSCCPlusEncoder.encode(sscc))
    }

    @Test
    fun encodeInvalidSSCC_throwsException() {
        val invalidSscc = "123456789"

        assertThrows(IllegalArgumentException::class.java) {
            SSCCPlusEncoder.encode(invalidSscc)
        }
    }
}