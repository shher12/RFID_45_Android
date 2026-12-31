package com.ikea.rfid.feature.connect.contract

import com.ikea.rfid.feature.common.contract.BackToHomeEffect

sealed interface ConnectEffect : BackToHomeEffect {
    data object NavigateBackToHome : ConnectEffect
    data object RequestBluetoothPermissions : ConnectEffect
    data object RequestBluetoothEnable : ConnectEffect
    data object OpenApplicationSettings : ConnectEffect
}
