package com.ikea.rfid.view

import android.app.Application
import androidx.lifecycle.AndroidViewModel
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

sealed interface HomeEvent {
    data class DestinationSelected(val destination: AppDestination) : HomeEvent
    data class ScreenChanged(val destination: AppDestination) : HomeEvent
    data class DraftChanged(val destination: AppDestination, val value: String) : HomeEvent
    data class BottomNavigationScrollableChanged(val enabled: Boolean) : HomeEvent
    data class ReaderConnectionChanged(val isConnected: Boolean) : HomeEvent
    data object ConfirmNavigation : HomeEvent
    data object DismissNavigation : HomeEvent
    data object ReaderStatusClicked : HomeEvent
}

sealed interface HomeEffect {
    data class Navigate(val destination: AppDestination) : HomeEffect
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = application.getSharedPreferences(PREFERENCES_NAME, 0)
    private val _state = MutableStateFlow(
        HomeState(
            isBottomNavigationScrollable = preferences.getBoolean(
                KEY_SCROLLABLE_BOTTOM_NAVIGATION,
                false
            )
        )
    )
    val state = _state.asStateFlow()

    private val effectChannel = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.DestinationSelected -> requestNavigation(event.destination)
            is HomeEvent.ScreenChanged -> {
                _state.value = _state.value.copy(currentDestination = event.destination)
            }
            is HomeEvent.DraftChanged -> {
                val current = _state.value
                _state.value = current.copy(
                    drafts = current.drafts + (event.destination to event.value),
                    dirtyDestinations = current.dirtyDestinations + event.destination
                )
            }
            is HomeEvent.BottomNavigationScrollableChanged -> {
                preferences.edit()
                    .putBoolean(KEY_SCROLLABLE_BOTTOM_NAVIGATION, event.enabled)
                    .apply()
                _state.value = _state.value.copy(isBottomNavigationScrollable = event.enabled)
            }
            is HomeEvent.ReaderConnectionChanged -> {
                _state.value = _state.value.copy(isReaderConnected = event.isConnected)
            }
            HomeEvent.ConfirmNavigation -> {
                val current = _state.value
                val destination = current.pendingDestination ?: return
                _state.value = current.copy(
                    drafts = current.drafts - current.currentDestination,
                    dirtyDestinations = current.dirtyDestinations - current.currentDestination,
                    pendingDestination = null
                )
                navigate(destination)
            }
            HomeEvent.DismissNavigation -> {
                _state.value = _state.value.copy(pendingDestination = null)
            }
            HomeEvent.ReaderStatusClicked -> {
                if (!_state.value.isReaderConnected) connectReader()
            }
        }
    }

    private fun requestNavigation(destination: AppDestination) {
        val current = _state.value
        if (destination == current.currentDestination || destination !in current.destinations &&
            destination !in bottomNavigationDestinations
        ) {
            return
        }
        if (current.currentScreenIsDirty) {
            _state.value = current.copy(pendingDestination = destination)
        } else {
            navigate(destination)
        }
    }

    private fun navigate(destination: AppDestination) {
        viewModelScope.launch {
            effectChannel.send(HomeEffect.Navigate(destination))
        }
    }

    private fun connectReader() {
        // Honeywell data-collection connection flow will be added here.
    }

    private companion object {
        const val PREFERENCES_NAME = "ikea_rfid_preferences"
        const val KEY_SCROLLABLE_BOTTOM_NAVIGATION = "scrollable_bottom_navigation"
        val bottomNavigationDestinations = setOf(
            AppDestination.Home,
            AppDestination.WriteTag,
            AppDestination.ValidateTag,
            AppDestination.SearchPalette,
            AppDestination.Settings
        )
    }
}
