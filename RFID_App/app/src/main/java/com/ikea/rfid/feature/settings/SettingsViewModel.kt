package com.ikea.rfid.feature.settings

import androidx.lifecycle.ViewModel
import com.ikea.rfid.feature.settings.contract.SettingsEffect
import com.ikea.rfid.feature.settings.contract.SettingsEvent
import com.ikea.rfid.feature.settings.contract.SettingsState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class SettingsViewModel : ViewModel() {
    private val _state = MutableStateFlow(SettingsState())
    val state = _state.asStateFlow()

    private val effectChannel = Channel<SettingsEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    fun onEvent(event: SettingsEvent) {
        when (event) {
            SettingsEvent.BackClicked -> publishEffect(SettingsEffect.NavigateBackToHome)
        }
    }

    private fun publishEffect(effect: SettingsEffect) {
        check(effectChannel.trySend(effect).isSuccess) {
            "Unable to queue Settings effect: $effect"
        }
    }
}
