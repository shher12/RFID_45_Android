package com.ikea.rfid.feature.sscc

object SSCCValidator {

    fun isValid(sscc: String): Boolean {

        // SSCC must contain exactly 18 numeric digits
        if (sscc.length != 18 || !sscc.all { it in '0'..'9' }) {
            return false
        }

        var sum = 0

        // Calculate GS1 Modulo-10 check digit
        for (i in 0 until 17) {

            val digit = sscc[i].digitToInt()
            val weight = if (i % 2 == 0) 3 else 1

            sum += digit * weight
        }

        val calculatedCheckDigit = (10 - (sum % 10)) % 10
        val actualCheckDigit = sscc[17].digitToInt()

        return calculatedCheckDigit == actualCheckDigit
    }
}