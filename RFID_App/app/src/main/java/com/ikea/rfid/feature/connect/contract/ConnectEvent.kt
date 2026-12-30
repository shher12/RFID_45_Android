package com.ikea.rfid.feature.connect.contract

sealed interface ConnectEvent {
    data object BackClicked : ConnectEvent
}
