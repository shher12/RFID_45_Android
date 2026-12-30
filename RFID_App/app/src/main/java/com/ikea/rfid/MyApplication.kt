package com.ikea.rfid

import android.app.Application
import android.content.Context
import android.widget.Toast
import com.honeywell.rfidservice.EventListener
import com.honeywell.rfidservice.ConnectionState
import com.honeywell.rfidservice.RfidManager
import com.honeywell.rfidservice.TriggerMode
import com.honeywell.rfidservice.rfid.RfidReader
import com.ikea.rfid.rfid.data.HoneywellRfidDeviceRepository
import com.ikea.rfid.rfid.domain.repository.RfidDeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MyApplication : Application() {
    lateinit var rfidManager: RfidManager
    var mRfidReader: RfidReader? = null
    var macAddress: String? = null

    var mEPCSelected: String = ""
    var mInLocateMode: Boolean = false
    private var rfidManagerCreationStarted = false

    private val _rfidManagerState = MutableStateFlow<RfidManager?>(null)
    val rfidManagerState = _rfidManagerState.asStateFlow()

    private val _readerConnected = MutableStateFlow(false)
    val readerConnected = _readerConnected.asStateFlow()

    val rfidDeviceRepository: RfidDeviceRepository by lazy {
        HoneywellRfidDeviceRepository(this, this)
    }

    override fun onCreate() {
        super.onCreate()
        applicationInstance = this
    }

    @JvmOverloads
    fun checkIsRFIDReady(showToast: Boolean = true): Boolean {
        if (!::rfidManager.isInitialized) {
            if (showToast) {
                Toast.makeText(this, "RFID manager is not ready!", Toast.LENGTH_SHORT).show()
            }
            return false
        }
        if (rfidManager.connectionState !== ConnectionState.STATE_CONNECTED) {
            if (showToast) {
                Toast.makeText(this, "Device is not Connected!", Toast.LENGTH_SHORT)
                    .show()
            }
            return false
        }
        if (!rfidManager.readerAvailable()) {
            if (showToast) {
                Toast.makeText(this, "Reader is null!", Toast.LENGTH_SHORT)
                    .show()
            }
            return false
        }
        if (rfidManager.triggerMode !== TriggerMode.RFID) {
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

    fun initializeRfidManager(context: Context) {
        if (::rfidManager.isInitialized) {
            updateReaderConnectionState()
            return
        }
        if (rfidManagerCreationStarted) return
        rfidManagerCreationStarted = true

        RfidManager.create(context.applicationContext, object : RfidManager.CreatedCallback {
            override fun onCreated(rfidManager: RfidManager) {
                this@MyApplication.rfidManager = rfidManager
                rfidManager.addEventListener(rfidEventListener)
                _rfidManagerState.value = rfidManager
                updateReaderConnectionState()
            }
        })
    }

    fun updateReaderConnectionState() {
        _readerConnected.value = ::rfidManager.isInitialized &&
            rfidManager.isConnected && rfidManager.readerAvailable()
    }

    private val rfidEventListener: EventListener = object : EventListener {
        override fun onDeviceConnected(device: Any?) {
            macAddress = device as? String
            updateReaderConnectionState()
        }

        override fun onDeviceDisconnected(device: Any?) {
            mRfidReader = null
            updateReaderConnectionState()
        }

        override fun onUsbDeviceAttached(device: Any?) = Unit

        override fun onUsbDeviceDetached(device: Any?) = Unit

        override fun onReaderCreated(success: Boolean, reader: RfidReader?) {
            mRfidReader = reader
            updateReaderConnectionState()
        }

        override fun onRfidTriggered(triggered: Boolean) = Unit

        override fun onTriggerModeSwitched(triggerMode: TriggerMode?) = Unit

        override fun onReceivedFindingTag(count: Int) = Unit
    }

    companion object {
        private var applicationInstance: MyApplication? = null

        fun getInstance(): MyApplication =
            applicationInstance
                ?: throw IllegalStateException("Application instance is not initialized")

    }
}
