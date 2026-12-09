package com.ikea.rfid.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.ikea.rfid.MainActivity
import com.ikea.rfid.MyApplication
import com.ikea.rfid.navigation.AppNavigation

class HomeActivity : ComponentActivity() {
    private val app: MyApplication
        get() = application as MyApplication

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        app.initializeRfidManager(this)

        setIntent( Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))

        setContent {
            val homeViewModel: HomeViewModel = viewModel()
            val state = homeViewModel.state.collectAsStateWithLifecycle()
            val readerConnected = app.readerConnected.collectAsStateWithLifecycle()
            val navController = rememberNavController()

            LaunchedEffect(homeViewModel, readerConnected.value) {
                homeViewModel.onEvent(
                    HomeEvent.ReaderConnectionChanged(readerConnected.value)
                )
            }

            LaunchedEffect(homeViewModel, navController) {
                homeViewModel.effects.collect { effect ->
                    when (effect) {
                        is HomeEffect.Navigate -> navController.navigate(effect.destination.route)
                    }
                }
            }

            MaterialTheme {
                Surface {
                    AppNavigation(
                        navController = navController,
                        homeState = state.value,
                        onDestinationSelected = { destination ->
                            homeViewModel.onEvent(HomeEvent.DestinationSelected(destination))
                        },
                        onReaderStatusClicked = {
                            homeViewModel.onEvent(HomeEvent.ReaderStatusClicked)
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        app.updateReaderConnectionState()
    }
}
