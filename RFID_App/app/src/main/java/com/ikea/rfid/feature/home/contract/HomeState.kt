package com.ikea.rfid.feature.home.contract

import com.ikea.rfid.navigation.AppDestination

data class HomeState(
    val isReaderConnected: Boolean = false,
    val destinations: List<AppDestination> = listOf(
        AppDestination.WriteTag,
        AppDestination.ValidateTag,
        AppDestination.About,
        AppDestination.LocateTag,
        AppDestination.Settings,
        AppDestination.Connect
    ),
    val currentDestination: AppDestination = AppDestination.Home,
    val drafts: Map<AppDestination, String> = emptyMap(),
    val dirtyDestinations: Set<AppDestination> = emptySet(),
    val isBottomNavigationScrollable: Boolean = false,
    val pendingDestination: AppDestination? = null
) {
    val currentScreenIsDirty: Boolean
        get() = currentDestination in dirtyDestinations
}
