package com.ikea.rfid.feature.settings.contract

sealed interface SettingsEvent {
    data object BackClicked : SettingsEvent
}
