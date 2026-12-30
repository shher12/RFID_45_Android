package com.ikea.rfid.feature.connect.contract

import com.ikea.rfid.feature.connect.domain.RfidDevice

sealed interface ConnectEvent {
    data object BackClicked : ConnectEvent
    data class ScreenOpened(
        val hasPermissions: Boolean,
        val isBluetoothSupported: Boolean,
        val isBluetoothEnabled: Boolean
    ) : ConnectEvent
    data class PermissionsResult(
        val granted: Boolean,
        val permanentlyDenied: Boolean
    ) : ConnectEvent
    data object RequestPermissionsClicked : ConnectEvent
    data object OpenAppSettingsClicked : ConnectEvent
    data object BluetoothEnableConfirmed : ConnectEvent
    data object BluetoothEnableCancelled : ConnectEvent
    data class BluetoothStateChanged(val isEnabled: Boolean) : ConnectEvent
    data object SearchClicked : ConnectEvent
    data object RetryClicked : ConnectEvent
    data class DeviceDiscovered(val device: RfidDevice) : ConnectEvent
    data object ScanFinished : ConnectEvent
    data class ScanFailed(val messageRes: Int) : ConnectEvent
    data class ConnectDeviceClicked(val device: RfidDevice) : ConnectEvent
    data object DisconnectClicked : ConnectEvent
    data object CancelConnectionClicked : ConnectEvent
    data class ConnectionChanged(val device: RfidDevice?) : ConnectEvent
    data class ConnectionFailed(
        val device: RfidDevice,
        val messageRes: Int
    ) : ConnectEvent
}
