package com.ikea.rfid.feature.connect.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface RfidDeviceRepository {
    val connectedDevice: StateFlow<RfidDevice?>

    fun isBluetoothSupported(): Boolean
    fun isBluetoothEnabled(): Boolean
    suspend fun initialize()
    fun pairedDevices(): List<RfidDevice>
    fun scanDevices(): Flow<RfidDevice>
    suspend fun connect(device: RfidDevice)
    suspend fun cancelConnection()
    suspend fun disconnect()
}
