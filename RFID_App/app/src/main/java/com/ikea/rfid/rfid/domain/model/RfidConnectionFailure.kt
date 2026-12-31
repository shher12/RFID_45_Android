package com.ikea.rfid.rfid.domain.model

enum class RfidConnectionFailure {
    BLUETOOTH_DISABLED,
    PERMISSION_DENIED,
    CONNECTION_FAILED,
    INITIALIZATION_FAILED,
    TIMEOUT,
    DISCONNECTED,
    UNKNOWN
}