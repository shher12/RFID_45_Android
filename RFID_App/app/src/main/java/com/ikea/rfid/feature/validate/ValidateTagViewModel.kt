package com.ikea.rfid.feature.validate

import androidx.lifecycle.ViewModel
import com.ikea.rfid.feature.validate.contract.ValidateTagEffect
import com.ikea.rfid.feature.validate.contract.ValidateTagEvent
import com.ikea.rfid.feature.validate.contract.ValidateTagState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class ValidateTagViewModel : ViewModel() {
    private val _state = MutableStateFlow(ValidateTagState())
    val state = _state.asStateFlow()

    private val effectChannel = Channel<ValidateTagEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    fun onEvent(event: ValidateTagEvent) {
        when (event) {
            ValidateTagEvent.BackClicked ->
                publishEffect(ValidateTagEffect.NavigateBackToHome)
        }
    }

    private fun publishEffect(effect: ValidateTagEffect) {
        check(effectChannel.trySend(effect).isSuccess) {
            "Unable to queue Validate Tag effect: $effect"
        }
    }
}
