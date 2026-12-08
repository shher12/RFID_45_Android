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
    val destinations: List<AppDestination> = listOf(
        AppDestination.WriteTag,
        AppDestination.ValidateTag,
        AppDestination.SearchPalette,
        AppDestination.Settings
    )
)

sealed interface HomeEvent {
    data class DestinationSelected(val destination: AppDestination) : HomeEvent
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
        }
    }
}
