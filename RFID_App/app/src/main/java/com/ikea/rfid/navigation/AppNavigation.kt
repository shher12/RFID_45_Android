package com.ikea.rfid.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ikea.rfid.view.HomeState
import com.ikea.rfid.view.screens.ConnectScreen
import com.ikea.rfid.view.screens.LocateTagScreen
import com.ikea.rfid.view.screens.HomeScreen
import com.ikea.rfid.view.screens.SearchPaletteScreen
import com.ikea.rfid.view.screens.SettingsScreen
import com.ikea.rfid.view.screens.ValidateTagScreen
import com.ikea.rfid.view.screens.WriteTagScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    homeState: HomeState,
    onDestinationSelected: (AppDestination) -> Unit,
    onReaderStatusClicked: () -> Unit
) {
    NavHost(navController = navController, startDestination = AppDestination.Home.route) {
        composable(AppDestination.Home.route) {
            HomeScreen(
                destinations = homeState.destinations,
                isReaderConnected = homeState.isReaderConnected,
                onDestinationSelected = onDestinationSelected,
                onReaderStatusClicked = onReaderStatusClicked
            )
        }
        AppDestination.entries
            .filter { it != AppDestination.Home }
            .forEach { destination ->
                composable(destination.route) {
                    val onBack: () -> Unit = { navController.popBackStack() }
                    when (destination) {
                        AppDestination.WriteTag -> WriteTagScreen(onBack)
                        AppDestination.ValidateTag -> ValidateTagScreen(onBack)
                        AppDestination.SearchPalette -> SearchPaletteScreen(onBack)
                        AppDestination.LocateTag -> LocateTagScreen(onBack)
                        AppDestination.Settings -> SettingsScreen(onBack)
                        AppDestination.Connect -> ConnectScreen(onBack)
                        AppDestination.Home -> Unit
                    }
                }
            }
    }
}
