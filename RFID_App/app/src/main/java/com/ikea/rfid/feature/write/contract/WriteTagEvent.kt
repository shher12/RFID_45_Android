package com.ikea.rfid.feature.write.contract

sealed interface WriteTagEvent {
    data object BackClicked : WriteTagEvent
}
