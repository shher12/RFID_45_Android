package com.ikea.rfid.feature.sscc

object SSCCPlusEncoder {

    private const val HEADER = "F9"
    private const val TOGGLE_AND_FILTER = "6"
    private const val EPC_LENGTH = 24

    fun encode(sscc: String): String {

        require(SSCCValidator.isValid(sscc)) {
            "Invalid SSCC"
        }

        val epc = HEADER + TOGGLE_AND_FILTER + sscc

        return epc.padEnd(EPC_LENGTH, '0')
    }
}