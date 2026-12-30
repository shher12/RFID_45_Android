package com.ikea.rfid.feature.locate

import androidx.lifecycle.ViewModel
import com.ikea.rfid.feature.locate.contract.LocateTagEffect
import com.ikea.rfid.feature.locate.contract.LocateTagEvent
import com.ikea.rfid.feature.locate.contract.LocateTagState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class LocateTagViewModel : ViewModel() {
    private val _state = MutableStateFlow(LocateTagState())
    val state = _state.asStateFlow()

    private val effectChannel = Channel<LocateTagEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    fun onEvent(event: LocateTagEvent) {
        when (event) {
            LocateTagEvent.BackClicked -> publishEffect(LocateTagEffect.NavigateBackToHome)
        }
    }

    private fun publishEffect(effect: LocateTagEffect) {
        check(effectChannel.trySend(effect).isSuccess) {
            "Unable to queue Locate Tag effect: $effect"
        }
    }
}
