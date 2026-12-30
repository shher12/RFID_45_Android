//package com.ikea.rfid.view
//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Surface
//import androidx.compose.material3.lightColorScheme
//import androidx.compose.runtime.LaunchedEffect
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import androidx.lifecycle.compose.LocalLifecycleOwner
//import androidx.lifecycle.Lifecycle
//import androidx.lifecycle.repeatOnLifecycle
//import androidx.lifecycle.viewmodel.compose.viewModel
//import androidx.navigation.compose.rememberNavController
//import androidx.compose.ui.res.colorResource
//import com.ikea.rfid.R
//import com.ikea.rfid.MyApplication
//import com.ikea.rfid.feature.home.HomeViewModel
//import com.ikea.rfid.feature.home.contract.HomeEffect
//import com.ikea.rfid.feature.home.contract.HomeEvent
//import com.ikea.rfid.navigation.AppDestination
//import com.ikea.rfid.navigation.AppNavigation
//
//class HomeActivity : ComponentActivity() {
//    private val app: MyApplication
//        get() = application as MyApplication
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        app.initializeRfidManager(this)
//
//        setContent {
//            val homeViewModel: HomeViewModel = viewModel()
//            val state = homeViewModel.state.collectAsStateWithLifecycle().value
//            val readerConnected = app.readerConnected.collectAsStateWithLifecycle().value
//            val navController = rememberNavController()
//            val lifecycleOwner = LocalLifecycleOwner.current
//
//            LaunchedEffect(homeViewModel, readerConnected) {
//                homeViewModel.onEvent(
//                    HomeEvent.ReaderConnectionChanged(readerConnected)
//                )
//            }
//
//            LaunchedEffect(homeViewModel, navController, lifecycleOwner) {
//                lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
//                    homeViewModel.effects.collect { effect ->
//                        when (effect) {
//                            is HomeEffect.Navigate -> navController.navigate(effect.destination.route) {
//                                popUpTo(AppDestination.Home.route)
//                                launchSingleTop = true
//                            }
//                        }
//                    }
//                }
//            }
//
//            MaterialTheme(
//                colorScheme = lightColorScheme(
//                    primary = colorResource(R.color.ikeaBlue),
//                    onPrimary = colorResource(R.color.ikeaWhite),
//                    secondary = colorResource(R.color.ikeaYellow),
//                    onSecondary = colorResource(R.color.ikeaNavy),
//                    background = colorResource(R.color.ikeaBackground),
//                    surface = colorResource(R.color.ikeaWhite),
//                    onSurface = colorResource(R.color.ikeaText),
//                    primaryContainer = colorResource(R.color.ikeaYellow),
//                    onPrimaryContainer = colorResource(R.color.ikeaNavy)
//                )
//            ) {
//                Surface(color = colorResource(R.color.ikeaBackground)) {
//                    AppNavigation(
//                        navController = navController,
//                        homeState = state,
//                        onDestinationSelected = { destination ->
//                            homeViewModel.onEvent(HomeEvent.DestinationSelected(destination))
//                        },
//                        onBackToHome = {
//                            homeViewModel.onEvent(HomeEvent.BackToHomeClicked)
//                        },
//                        onReaderStatusClicked = {
//                            homeViewModel.onEvent(HomeEvent.ReaderStatusClicked)
//                        },
//                        onScreenChanged = { destination ->
//                            homeViewModel.onEvent(HomeEvent.ScreenChanged(destination))
//                        },
//                        onDraftChanged = { destination, value ->
//                            homeViewModel.onEvent(HomeEvent.DraftChanged(destination, value))
//                        },
//                        onBottomNavigationScrollableChanged = { enabled ->
//                            homeViewModel.onEvent(
//                                HomeEvent.BottomNavigationScrollableChanged(enabled)
//                            )
//                        },
//                        onConfirmNavigation = {
//                            homeViewModel.onEvent(HomeEvent.ConfirmNavigation)
//                        },
//                        onDismissNavigation = {
//                            homeViewModel.onEvent(HomeEvent.DismissNavigation)
//                        }
//                    )
//                }
//            }
//        }
//    }
//
//    override fun onResume() {
//        super.onResume()
//        app.updateReaderConnectionState()
//    }
//}
