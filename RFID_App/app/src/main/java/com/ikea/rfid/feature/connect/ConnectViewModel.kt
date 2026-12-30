package com.ikea.rfid.feature.connect

import androidx.lifecycle.ViewModel
import com.ikea.rfid.feature.connect.contract.ConnectEffect
import com.ikea.rfid.feature.connect.contract.ConnectEvent
import com.ikea.rfid.feature.connect.contract.ConnectState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class ConnectViewModel : ViewModel() {
    private val _state = MutableStateFlow(ConnectState())
    val state = _state.asStateFlow()

    private val effectChannel = Channel<ConnectEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    fun onEvent(event: ConnectEvent) {
        when (event) {
            ConnectEvent.BackClicked -> publishEffect(ConnectEffect.NavigateBackToHome)
        }
    }

    private fun publishEffect(effect: ConnectEffect) {
        check(effectChannel.trySend(effect).isSuccess) {
            "Unable to queue Connect effect: $effect"
        }
    }
}
