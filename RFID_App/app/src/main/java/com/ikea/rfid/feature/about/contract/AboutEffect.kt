package com.ikea.rfid.feature.about.contract

sealed interface AboutEffect {
    data class OpenSupportEmail(val email: String) : AboutEffect
    data class OpenSupportPhone(val phone: String) : AboutEffect
    data object NavigateBackToHome : AboutEffect
}
