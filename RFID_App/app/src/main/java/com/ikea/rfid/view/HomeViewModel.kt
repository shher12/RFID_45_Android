package com.ikea.rfid.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikea.rfid.navigation.AppDestination
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class HomeState(
    val isReaderConnected: Boolean = false,
    val destinations: List<AppDestination> = listOf(
        AppDestination.WriteTag,
        AppDestination.ValidateTag,
        AppDestination.SearchPalette,
        AppDestination.LocateTag,
        AppDestination.Settings,
        AppDestination.Connect
    )
)

sealed interface HomeEvent {
    data class DestinationSelected(val destination: AppDestination) : HomeEvent
    data class ReaderConnectionChanged(val isConnected: Boolean) : HomeEvent
    data object ReaderStatusClicked : HomeEvent
}


sealed interface HomeEffect {
    data class Navigate(val destination: AppDestination) : HomeEffect
}

class HomeViewModel : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()

    private val effectChannel = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.DestinationSelected -> {
                if (event.destination in _state.value.destinations) {
                    viewModelScope.launch {
                        effectChannel.send(HomeEffect.Navigate(event.destination))
                    }
                }
            }
            is HomeEvent.ReaderConnectionChanged -> {
                _state.value = _state.value.copy(isReaderConnected = event.isConnected)
            }
            HomeEvent.ReaderStatusClicked -> {
                if (!_state.value.isReaderConnected) {
                    connectReader()
                }
            }
        }
    }

    private fun connectReader() {
        // Honeywell data-collection connection flow will be added here.
    }
}
