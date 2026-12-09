package com.ikea.rfid.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ikea.rfid.view.HomeState
import com.ikea.rfid.view.screens.HomeScreen
import com.ikea.rfid.view.screens.SearchPaletteScreen
import com.ikea.rfid.view.screens.SettingsScreen
import com.ikea.rfid.view.screens.ValidateTagScreen
import com.ikea.rfid.view.screens.WriteTagScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    homeState: HomeState,
    isReaderConnected: Boolean,
    onDestinationSelected: (AppDestination) -> Unit
) {
    NavHost(navController = navController, startDestination = AppDestination.Home.route) {
        composable(AppDestination.Home.route) {
            HomeScreen(
                destinations = homeState.destinations,
                isReaderConnected = isReaderConnected,
                onDestinationSelected = onDestinationSelected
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
                        AppDestination.Settings -> SettingsScreen(onBack)
                        AppDestination.Home -> Unit
                    }
                }
            }
    }
}
