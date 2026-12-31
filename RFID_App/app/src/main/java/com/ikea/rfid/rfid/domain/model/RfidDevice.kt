package com.ikea.rfid.rfid.domain.model

data class RfidDevice(
    val name: String,
    val address: String,
    val isPaired: Boolean
)

class RfidConnectionException(
    val failure: RfidConnectionFailure
) : Exception(failure.name)
