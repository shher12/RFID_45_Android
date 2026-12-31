package com.ikea.rfid.feature.locate.contract

sealed interface LocateTagEvent {
    data object BackClicked : LocateTagEvent
}
