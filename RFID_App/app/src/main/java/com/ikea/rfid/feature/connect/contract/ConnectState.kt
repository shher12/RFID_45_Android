package com.ikea.rfid.feature.connect.contract

import com.ikea.rfid.R
import com.ikea.rfid.feature.connect.domain.RfidDevice

enum class ConnectStatus {
    DISCONNECTED,
    SCANNING,
    CONNECTING,
    CONNECTED,
    CONNECTION_FAILED
}

data class ConnectState(
    val titleRes: Int = R.string.connect_device,
    val pairedDevices: List<RfidDevice> = emptyList(),
    val discoveredDevices: List<RfidDevice> = emptyList(),
    val hasBluetoothPermissions: Boolean = false,
    val isPermissionDenied: Boolean = false,
    val isPermissionPermanentlyDenied: Boolean = false,
    val isBluetoothSupported: Boolean = true,
    val isBluetoothEnabled: Boolean = false,
    val showBluetoothEnableDialog: Boolean = false,
    val isScanning: Boolean = false,
    val scanCompleted: Boolean = false,
    val connectionStatus: ConnectStatus = ConnectStatus.DISCONNECTED,
    val connectingDevice: RfidDevice? = null,
    val connectedDevice: RfidDevice? = null,
    val failedDevice: RfidDevice? = null,
    val errorMessageRes: Int? = null
) {
    val hasDevices: Boolean
        get() = pairedDevices.isNotEmpty() || discoveredDevices.isNotEmpty()
}
