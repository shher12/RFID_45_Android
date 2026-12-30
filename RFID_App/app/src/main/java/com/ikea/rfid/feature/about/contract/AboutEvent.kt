package com.ikea.rfid.feature.about.contract

sealed interface AboutEvent {
    data object SupportEmailClicked : AboutEvent
    data object SupportPhoneClicked : AboutEvent
    data object BackClicked : AboutEvent
}
