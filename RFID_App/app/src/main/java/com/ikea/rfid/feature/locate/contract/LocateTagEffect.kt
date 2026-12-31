package com.ikea.rfid.feature.locate.contract

import com.ikea.rfid.feature.common.contract.BackToHomeEffect

sealed interface LocateTagEffect : BackToHomeEffect {
    data object NavigateBackToHome : LocateTagEffect
}
