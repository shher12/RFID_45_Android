package com.ikea.rfid.feature.write

import androidx.lifecycle.ViewModel
import com.ikea.rfid.feature.write.contract.WriteTagEffect
import com.ikea.rfid.feature.write.contract.WriteTagEvent
import com.ikea.rfid.feature.write.contract.WriteTagState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class WriteTagViewModel : ViewModel() {
    private val _state = MutableStateFlow(WriteTagState())
    val state = _state.asStateFlow()

    private val effectChannel = Channel<WriteTagEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    fun onEvent(event: WriteTagEvent) {
        when (event) {
            WriteTagEvent.BackClicked -> publishEffect(WriteTagEffect.NavigateBackToHome)
        }
    }

    private fun publishEffect(effect: WriteTagEffect) {
        check(effectChannel.trySend(effect).isSuccess) {
            "Unable to queue Write Tag effect: $effect"
        }
    }
}
