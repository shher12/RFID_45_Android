package com.ikea.rfid.feature.about.contract

data class AboutState(
    val appName: String,
    val version: String,
    val disclaimer: String,
    val usageHelp: List<String>,
    val supportEmail: String,
    val supportPhone: String
) {
    val isSupportEmailValid: Boolean
        get() = supportEmail.matches(EMAIL_PATTERN)

    val isSupportPhoneValid: Boolean
        get() {
            val digits = supportPhone.count(Char::isDigit)
            return digits in MIN_PHONE_DIGITS..MAX_PHONE_DIGITS &&
                supportPhone.matches(PHONE_PATTERN)
        }

    private companion object {
        val EMAIL_PATTERN = Regex(
            "^[A-Z0-9.!#\$%&'*+/=?^_`{|}~-]+@[A-Z0-9](?:[A-Z0-9-]*[A-Z0-9])?" +
                "(?:\\.[A-Z0-9](?:[A-Z0-9-]*[A-Z0-9])?)+$",
            RegexOption.IGNORE_CASE
        )
        val PHONE_PATTERN = Regex("^\\+?[0-9](?:[0-9 ()-]*[0-9])?$")
        const val MIN_PHONE_DIGITS = 7
        const val MAX_PHONE_DIGITS = 15
    }
}
