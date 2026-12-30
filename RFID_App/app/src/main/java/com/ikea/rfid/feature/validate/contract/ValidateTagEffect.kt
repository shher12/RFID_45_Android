package com.ikea.rfid.feature.validate.contract

import com.ikea.rfid.feature.common.contract.BackToHomeEffect

sealed interface ValidateTagEffect : BackToHomeEffect {
    data object NavigateBackToHome : ValidateTagEffect
}
