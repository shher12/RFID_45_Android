package com.ikea.rfid.feature.validate.contract

sealed interface ValidateTagEvent {
    data object BackClicked : ValidateTagEvent
}
