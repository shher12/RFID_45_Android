package com.ikea.rfid.feature.home.contract

import com.ikea.rfid.navigation.AppDestination

sealed interface HomeEvent {
    data class DestinationSelected(val destination: AppDestination) : HomeEvent
    data object BackToHomeClicked : HomeEvent
    data class ScreenChanged(val destination: AppDestination) : HomeEvent
    data class DraftChanged(val destination: AppDestination, val value: String) : HomeEvent
    data class BottomNavigationScrollableChanged(val enabled: Boolean) : HomeEvent
    data class ReaderConnectionChanged(val isConnected: Boolean) : HomeEvent
    data object ConfirmNavigation : HomeEvent
    data object DismissNavigation : HomeEvent
    data object ReaderStatusClicked : HomeEvent
}
