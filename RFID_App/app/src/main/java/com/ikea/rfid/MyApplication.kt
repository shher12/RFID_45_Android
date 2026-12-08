package com.ikea.rfid

import android.app.Application
import android.widget.Toast
import com.honeywell.rfidservice.ConnectionState
import com.honeywell.rfidservice.RfidManager
import com.honeywell.rfidservice.TriggerMode
import com.honeywell.rfidservice.rfid.RfidReader

class MyApplication : Application() {
    lateinit var rfidMgr: RfidManager
     var mRfidReader: RfidReader? = null
    var macAddress: String? = null
    var mEPCSelected: String = ""
    var mInLocateMode: Boolean = false

    override fun onCreate() {
        super.onCreate()
        applicationInstance = this
    }

    @JvmOverloads
    fun checkIsRFIDReady(showToast: Boolean = true): Boolean {
        if (rfidMgr.connectionState !== ConnectionState.STATE_CONNECTED) {
            if (showToast) {
                Toast.makeText(this, "Device is not Connected!", Toast.LENGTH_SHORT)
                    .show()
            }
            return false
        }
        if (!rfidMgr.readerAvailable()) {
            if (showToast) {
                Toast.makeText(this, "Reader is null!", Toast.LENGTH_SHORT)
                    .show()
            }
            return false
        }
        if (rfidMgr.triggerMode !== TriggerMode.RFID) {
            if (showToast) {
                Toast.makeText(
                    this, "Current mode is not RFID mode!",
                    Toast.LENGTH_SHORT
                ).show()
            }
            return false
        }
        return true
    }

    companion object {
        private var applicationInstance: MyApplication? = null

        fun getInstance(): MyApplication =
            applicationInstance
                ?: throw IllegalStateException("Application instance is not initialized")

    }
}
