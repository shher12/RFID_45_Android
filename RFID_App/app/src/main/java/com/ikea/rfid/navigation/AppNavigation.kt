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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.ikea.rfid.R
import com.ikea.rfid.view.HomeState
import com.ikea.rfid.view.screens.ConnectScreen
import com.ikea.rfid.view.screens.HomeScreen
import com.ikea.rfid.view.screens.LocateTagScreen
import com.ikea.rfid.view.screens.SearchPaletteScreen
import com.ikea.rfid.view.screens.SettingsScreen
import com.ikea.rfid.view.screens.ValidateTagScreen
import com.ikea.rfid.view.screens.WriteTagScreen

private val tabDestinations = listOf(
    AppDestination.Home,
    AppDestination.WriteTag,
    AppDestination.ValidateTag,
    AppDestination.SearchPalette,
    AppDestination.Settings
)

@Composable
fun AppNavigation(
    navController: NavHostController,
    homeState: HomeState,
    onDestinationSelected: (AppDestination) -> Unit,
    onReaderStatusClicked: () -> Unit,
    onScreenChanged: (AppDestination) -> Unit,
    onDraftChanged: (AppDestination, String) -> Unit,
    onBottomNavigationScrollableChanged: (Boolean) -> Unit,
    onConfirmNavigation: () -> Unit,
    onDismissNavigation: () -> Unit
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val currentDestination = AppDestination.entries.firstOrNull { it.route == route }
        ?: AppDestination.Home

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
                WriteTagScreen(
                    draft = homeState.drafts[AppDestination.WriteTag].orEmpty(),
                    onDraftChanged = { onDraftChanged(AppDestination.WriteTag, it) },
                    onBack = { onDestinationSelected(AppDestination.Home) }
                )
            }
            composable(AppDestination.ValidateTag.route) {
                ValidateTagScreen(
                    draft = homeState.drafts[AppDestination.ValidateTag].orEmpty(),
                    onDraftChanged = { onDraftChanged(AppDestination.ValidateTag, it) },
                    onBack = { onDestinationSelected(AppDestination.Home) }
                )
            }
            composable(AppDestination.SearchPalette.route) {
                SearchPaletteScreen(
                    draft = homeState.drafts[AppDestination.SearchPalette].orEmpty(),
                    onDraftChanged = { onDraftChanged(AppDestination.SearchPalette, it) },
                    onBack = { onDestinationSelected(AppDestination.Home) }
                )
            }
            composable(AppDestination.Settings.route) {
                SettingsScreen(
                    isBottomNavigationScrollable = homeState.isBottomNavigationScrollable,
                    onBottomNavigationScrollableChanged = onBottomNavigationScrollableChanged,
                    onBack = { onDestinationSelected(AppDestination.Home) }
                )
            }
            composable(AppDestination.LocateTag.route) {
                LocateTagScreen(onBack = { onDestinationSelected(AppDestination.Home) })
            }
            composable(AppDestination.Connect.route) {
                ConnectScreen(onBack = { onDestinationSelected(AppDestination.Home) })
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
        AppDestination.SearchPalette -> "⌕"
        AppDestination.Settings -> "⚙"
        AppDestination.LocateTag -> "⌖"
        AppDestination.Connect -> "↔"
    }
