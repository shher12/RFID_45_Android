package com.ikea.rfid.feature.write.contract

import com.ikea.rfid.feature.common.contract.BackToHomeEffect

sealed interface WriteTagEffect : BackToHomeEffect {
    data object NavigateBackToHome : WriteTagEffect
}
