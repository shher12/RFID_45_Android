package com.ikea.rfid.feature.connect.contract

import com.ikea.rfid.feature.common.contract.BackToHomeEffect

sealed interface ConnectEffect : BackToHomeEffect {
    data object NavigateBackToHome : ConnectEffect
}
