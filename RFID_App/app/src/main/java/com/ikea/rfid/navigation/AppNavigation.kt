package com.ikea.rfid.navigation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.ikea.rfid.R
import com.ikea.rfid.feature.about.AboutRoute
import com.ikea.rfid.feature.connect.ConnectRoute
import com.ikea.rfid.feature.home.contract.HomeState
import com.ikea.rfid.feature.setting.AntennaStrengthScreen
import com.ikea.rfid.view.screens.ConnectScreen
import com.ikea.rfid.feature.home.HomeScreen
import com.ikea.rfid.view.screens.LocateTagScreen
import com.ikea.rfid.feature.setting.SettingsScreen
import com.ikea.rfid.view.screens.ValidateTagScreen
import com.ikea.rfid.view.screens.WriteTagScreen
import com.ikea.rfid.feature.locate.LocateTagRoute
import com.ikea.rfid.feature.settings.SettingsRoute
import com.ikea.rfid.feature.validate.ValidateTagRoute
import com.ikea.rfid.feature.write.WriteTagRoute

private val tabDestinations = listOf(
    AppDestination.Home,
    AppDestination.WriteTag,
    AppDestination.ValidateTag,
    AppDestination.LocateTag,
    AppDestination.Settings
)

@Composable
fun AppNavigation(
    navController: NavHostController,
    homeState: HomeState,
    onDestinationSelected: (AppDestination) -> Unit,
    onBackToHome: () -> Unit,
    onReaderStatusClicked: () -> Unit,
    onScreenChanged: (AppDestination) -> Unit,
    onConfirmNavigation: () -> Unit,
    onDismissNavigation: () -> Unit
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val currentDestination = AppDestination.entries.firstOrNull { it.route == route }
        ?: if (route == NavigationConstants.ANTENNA_STRENGTH_ROUTE) {
            AppDestination.Settings
        } else {
            AppDestination.Home
        }

    LaunchedEffect(currentDestination) {
        onScreenChanged(currentDestination)
    }

    Scaffold(
        bottomBar = {
            BottomNavigation(
                selectedDestination = currentDestination,
                isScrollable = homeState.isBottomNavigationScrollable,
                onDestinationSelected = onDestinationSelected
            )
        }
    ) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Home.route,
            modifier = Modifier.padding(contentPadding)
        ) {
            composable(AppDestination.Home.route) {
                HomeScreen(
                    destinations = homeState.destinations,
                    isReaderConnected = homeState.isReaderConnected,
                    onDestinationSelected = onDestinationSelected,
                    onReaderStatusClicked = onReaderStatusClicked
                )
            }
            composable(AppDestination.WriteTag.route) {
                WriteTagRoute(onBackToHome = onBackToHome)
            }
            composable(AppDestination.ValidateTag.route) {
                ValidateTagRoute(onBackToHome = onBackToHome)
            }
            composable(AppDestination.About.route) {
                AboutRoute(onBackToHome = onBackToHome)
            }
            composable(AppDestination.Settings.route) {
                SettingsScreen(
                    isBottomNavigationScrollable = homeState.isBottomNavigationScrollable,
                    onBottomNavigationScrollableChanged = onBottomNavigationScrollableChanged,
                    onAntennaStrengthClick = {
                        navController.navigate(NavigationConstants.ANTENNA_STRENGTH_ROUTE)
                    },
                    onBack = { onDestinationSelected(AppDestination.Home) }
                )
            }
            composable(NavigationConstants.ANTENNA_STRENGTH_ROUTE) {
                AntennaStrengthScreen(onBack = { navController.popBackStack() })
            }
            composable(AppDestination.LocateTag.route) {
                LocateTagRoute(onBackToHome = onBackToHome)
            }
            composable(AppDestination.Connect.route) {
                ConnectRoute(onBackToHome = onBackToHome)
            }
        }
    }

    homeState.pendingDestination?.let {
        AlertDialog(
            onDismissRequest = onDismissNavigation,
            title = { Text(stringResource(R.string.unsaved_changes_title)) },
            text = { Text(stringResource(R.string.unsaved_changes_message)) },
            confirmButton = {
                TextButton(onClick = onConfirmNavigation) {
                    Text(stringResource(R.string.discard_changes))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissNavigation) {
                    Text(stringResource(R.string.cancel))
                }
            },
            containerColor = colorResource(R.color.ikeaWhite)
        )
    }
}

@Composable
private fun BottomNavigation(
    selectedDestination: AppDestination,
    isScrollable: Boolean,
    onDestinationSelected: (AppDestination) -> Unit
) {
    val scrollState = rememberScrollState()
    Surface(color = colorResource(R.color.ikeaWhite), shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .then(if (isScrollable) Modifier.horizontalScroll(scrollState) else Modifier)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            tabDestinations.forEach { destination ->
                NavigationBarItem(
                    selected = selectedDestination == destination,
                    onClick = { onDestinationSelected(destination) },
                    icon = { Text(text = destination.tabIcon) },
                    label = { Text(stringResource(destination.tabLabelRes), maxLines = 1) },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorResource(R.color.ikeaBlue),
                        selectedTextColor = colorResource(R.color.ikeaBlue),
                        indicatorColor = colorResource(R.color.ikeaYellow),
                        unselectedIconColor = colorResource(R.color.ikeaNavy),
                        unselectedTextColor = colorResource(R.color.ikeaSecondaryText)
                    ),
                    modifier = if (isScrollable) {
                        Modifier.width(84.dp)
                    } else {
                        Modifier.weight(1f)
                    }
                )
            }
        }
    }
}

private val AppDestination.tabIcon: String
    get() = when (this) {
        AppDestination.Home -> "⌂"
        AppDestination.WriteTag -> "✎"
        AppDestination.ValidateTag -> "✓"
        AppDestination.About -> "ⓘ"
        AppDestination.Settings -> "⚙"
        AppDestination.LocateTag -> "⌖"
        AppDestination.Connect -> "↔"
    }

@Preview(showBackground = true)
@Composable
private fun AppNavigationPreview() {
    AppNavigation(
        navController = rememberNavController(),
        homeState = HomeState(),
        onDestinationSelected = {},
        onBackToHome = {},
        onReaderStatusClicked = {},
        onScreenChanged = {},
        onConfirmNavigation = {},
        onDismissNavigation = {}
    )
}
