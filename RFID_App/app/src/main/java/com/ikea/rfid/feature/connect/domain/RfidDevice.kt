package com.ikea.rfid.feature.connect.domain

data class RfidDevice(
    val name: String,
    val address: String,
    val isPaired: Boolean
)

enum class RfidConnectionFailure {
    BLUETOOTH_DISABLED,
    PERMISSION_DENIED,
    CONNECTION_FAILED,
    INITIALIZATION_FAILED,
    TIMEOUT,
    DISCONNECTED,
    UNKNOWN
}

class RfidConnectionException(
    val failure: RfidConnectionFailure
) : Exception(failure.name)
