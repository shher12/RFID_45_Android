package com.ikea.rfid.feature.scanner

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.honeywell.aidc.AidcManager
import com.honeywell.aidc.BarcodeFailureEvent
import com.honeywell.aidc.BarcodeReadEvent
import com.honeywell.aidc.BarcodeReader
import android.os.Build

class CT37BarcodeManager(
    context: Context,
    private val onBarcodeScanned: (String) -> Unit,
    private val onStatusChanged: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var aidcManager: AidcManager? = null
    private var barcodeReader: BarcodeReader? = null

    private var initializationStarted = false
    private var isClaimed = false

    @Volatile
    private var isClosed = false

    companion object {
        private const val TAG = "CT37Scanner"
    }

    private fun updateStatus(message: String) {
        mainHandler.post {
            if (!isClosed) {
                onStatusChanged(message)
            }
        }
    }

    private val barcodeListener = object : BarcodeReader.BarcodeListener {

        override fun onBarcodeEvent(event: BarcodeReadEvent) {
            val scannedData = event.barcodeData

            mainHandler.post {
                if (!isClosed) {
                    onBarcodeScanned(scannedData)
                    onStatusChanged("Barcode scanned successfully")
                }
            }
        }

        override fun onFailureEvent(event: BarcodeFailureEvent) {
            updateStatus("Barcode scan failed. Please try again.")
        }
    }

    fun initialize() {

        if (initializationStarted || isClosed) return

        // Check if running on Android Emulator
        val isEmulator =
            Build.FINGERPRINT.contains("generic", ignoreCase = true) ||
                    Build.MODEL.contains("Emulator", ignoreCase = true) ||
                    Build.MODEL.contains("sdk_gphone", ignoreCase = true)

        if (isEmulator) {
            updateStatus(
                "CT37 scanner unavailable on emulator. Use Manual Entry."
            )
            return
        }

        initializationStarted = true
        updateStatus("Initializing scanner...")

        // Initialization timeout after 10 seconds
        val timeoutRunnable = Runnable {
            if (!isClosed && barcodeReader == null) {
                updateStatus(
                    "Scanner initialization timed out. Use Manual Entry."
                )
            }
        }

        mainHandler.postDelayed(timeoutRunnable, 10_000)

        try {
            AidcManager.create(
                appContext,
                object : AidcManager.CreatedCallback {

                    override fun onCreated(manager: AidcManager) {

                        mainHandler.removeCallbacks(timeoutRunnable)

                        if (isClosed) {
                            manager.close()
                            return
                        }

                        aidcManager = manager

                        try {
                            val reader = manager.createBarcodeReader()

                            if (reader == null) {
                                updateStatus("Barcode scanner unavailable")
                                return
                            }

                            barcodeReader = reader
                            reader.addBarcodeListener(barcodeListener)

                            reader.claim()
                            isClaimed = true

                            updateStatus(
                                "Scanner ready. Press CT37 scan trigger."
                            )

                        } catch (e: Exception) {
                            Log.e(
                                TAG,
                                "Scanner initialization failed",
                                e
                            )

                            updateStatus(
                                "Scanner unavailable. Use Manual Entry."
                            )
                        }
                    }
                }
            )

        } catch (e: Exception) {

            mainHandler.removeCallbacks(timeoutRunnable)

            Log.e(
                TAG,
                "AIDC service initialization failed",
                e
            )

            updateStatus(
                "Scanner unavailable. Use Manual Entry."
            )
        }
    }

    fun close() {
        if (isClosed) return

        isClosed = true

        barcodeReader?.let { reader ->
            if (isClaimed) {
                try {
                    reader.release()
                } catch (e: Exception) {
                    Log.e(TAG, "Scanner release failed", e)
                }
                isClaimed = false
            }

            try {
                reader.removeBarcodeListener(barcodeListener)
            } catch (e: Exception) {
                Log.e(TAG, "Listener removal failed", e)
            }

            try {
                reader.close()
            } catch (e: Exception) {
                Log.e(TAG, "Reader close failed", e)
            }
        }

        barcodeReader = null

        try {
            aidcManager?.close()
        } catch (e: Exception) {
            Log.e(TAG, "AIDC manager close failed", e)
        }

        aidcManager = null
    }
}