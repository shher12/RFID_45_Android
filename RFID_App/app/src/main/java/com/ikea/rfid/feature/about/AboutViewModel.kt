package com.ikea.rfid.feature.about

import androidx.lifecycle.ViewModel
import com.ikea.rfid.feature.about.contract.AboutEffect
import com.ikea.rfid.feature.about.contract.AboutEvent
import com.ikea.rfid.feature.about.contract.AboutState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class AboutViewModel(initialState: AboutState) : ViewModel() {
    private val _state = MutableStateFlow(initialState)
    val state = _state.asStateFlow()

    private val effectChannel = Channel<AboutEffect>(Channel.UNLIMITED)
    val effects = effectChannel.receiveAsFlow()

    fun onEvent(event: AboutEvent) {
        val currentState = _state.value
        when (event) {
            AboutEvent.SupportEmailClicked -> {
                if (currentState.isSupportEmailValid) {
                    publishEffect(AboutEffect.OpenSupportEmail(currentState.supportEmail))
                }
            }
            AboutEvent.SupportPhoneClicked -> {
                if (currentState.isSupportPhoneValid) {
                    publishEffect(AboutEffect.OpenSupportPhone(currentState.supportPhone))
                }
            }
            AboutEvent.BackClicked -> publishEffect(AboutEffect.NavigateBackToHome)
        }
    }

    private fun publishEffect(effect: AboutEffect) {
        check(effectChannel.trySend(effect).isSuccess) {
            "Unable to queue About effect: $effect"
        }
    }
}
