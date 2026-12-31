package com.ikea.rfid.feature.settings.contract

import com.ikea.rfid.feature.common.contract.BackToHomeEffect

sealed interface SettingsEffect : BackToHomeEffect {
    data object NavigateBackToHome : SettingsEffect
}
