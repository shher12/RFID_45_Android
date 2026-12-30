package com.ikea.rfid.feature.connect.data

import android.Manifest
import android.app.Application
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.honeywell.rfidservice.EventListener
import com.honeywell.rfidservice.RfidManager
import com.honeywell.rfidservice.TriggerMode
import com.honeywell.rfidservice.rfid.RfidReader
import com.ikea.rfid.MyApplication
import com.ikea.rfid.feature.connect.domain.RfidConnectionException
import com.ikea.rfid.feature.connect.domain.RfidConnectionFailure
import com.ikea.rfid.feature.connect.domain.RfidDevice
import com.ikea.rfid.feature.connect.domain.RfidDeviceRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.concurrent.atomic.AtomicBoolean

class HoneywellRfidDeviceRepository(
    private val application: Application,
    private val appState: MyApplication
) : RfidDeviceRepository {
    private val adapter: BluetoothAdapter? =
        application.getSystemService(BluetoothManager::class.java)?.adapter
    private val _connectedDevice = MutableStateFlow<RfidDevice?>(null)
    override val connectedDevice = _connectedDevice

    private val initializeMutex = Mutex()
    private val connectionMutex = Mutex()
    @Volatile private var manager: RfidManager? = null
    @Volatile private var requestedDevice: RfidDevice? = null
    @Volatile private var connectionAttempt: CompletableDeferred<Unit>? = null
    @Volatile private var readerAttempt: CompletableDeferred<Boolean>? = null
    private val listenerRegistered = AtomicBoolean(false)

    override fun isBluetoothSupported(): Boolean = adapter != null

    override fun isBluetoothEnabled(): Boolean = adapter?.isEnabled == true

    override suspend fun initialize() {
        initializeMutex.withLock {
            if (manager != null) return
            val initializedManager = appState.rfidManagerState.first { it != null }
                ?: throw IllegalStateException("RFID manager initialization failed")
            manager = initializedManager
            if (listenerRegistered.compareAndSet(false, true)) {
                initializedManager.addEventListener(rfidEventListener)
            }
            if (initializedManager.isConnected() && initializedManager.readerAvailable()) {
                val address = appState.macAddress
                if (address != null) {
                    _connectedDevice.value = RfidDevice(
                        name = pairedDeviceName(address) ?: "IH45",
                        address = address,
                        isPaired = true
                    )
                }
            }
        }
    }

    override fun pairedDevices(): List<RfidDevice> {
        ensureBluetoothPermissions()
        val bonded = try {
            adapter?.bondedDevices.orEmpty()
        } catch (_: SecurityException) {
            throw RfidConnectionException(RfidConnectionFailure.PERMISSION_DENIED)
        }
        return bonded.mapNotNull(::toCompatibleDevice)
    }

    override fun scanDevices(): Flow<RfidDevice> = callbackFlow {
        ensureBluetoothPermissions()
        val scanner = try {
            adapter?.bluetoothLeScanner
        } catch (_: SecurityException) {
            throw RfidConnectionException(RfidConnectionFailure.PERMISSION_DENIED)
        } ?: run {
            close(RfidConnectionException(RfidConnectionFailure.BLUETOOTH_DISABLED))
            return@callbackFlow
        }
        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                try {
                    toCompatibleDevice(
                        result.device,
                        result.scanRecord?.deviceName
                    )?.let { trySend(it) }
                } catch (_: SecurityException) {
                    close(RfidConnectionException(RfidConnectionFailure.PERMISSION_DENIED))
                }
            }

            override fun onScanFailed(errorCode: Int) {
                close(RfidConnectionException(RfidConnectionFailure.UNKNOWN))
            }
        }
        try {
            scanner.startScan(
                null,
                ScanSettings.Builder()
                    .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                    .build(),
                callback
            )
        } catch (_: SecurityException) {
            close(RfidConnectionException(RfidConnectionFailure.PERMISSION_DENIED))
        } catch (_: IllegalStateException) {
            close(RfidConnectionException(RfidConnectionFailure.BLUETOOTH_DISABLED))
        }
        awaitClose {
            try {
                scanner.stopScan(callback)
            } catch (_: SecurityException) {
                // Permissions can be revoked while the scan is active.
            } catch (_: IllegalStateException) {
                // The adapter can be disabled while the scan is active.
            }
        }
    }

    override suspend fun connect(device: RfidDevice) {
        connectionMutex.withLock {
            connectWithManager(device)
        }
    }

    private suspend fun connectWithManager(device: RfidDevice) {
            ensureBluetoothPermissions()
            if (!isBluetoothEnabled()) {
                throw RfidConnectionException(RfidConnectionFailure.BLUETOOTH_DISABLED)
            }
            val currentManager = manager ?: run {
                initialize()
                manager ?: throw RfidConnectionException(RfidConnectionFailure.UNKNOWN)
            }
            requestedDevice = device
            val deviceConnected = CompletableDeferred<Unit>()
            val readerCreated = CompletableDeferred<Boolean>()
            connectionAttempt = deviceConnected
            readerAttempt = readerCreated

            try {
                withContext(Dispatchers.IO) {
                    if (!currentManager.connect(device.address)) {
                        throw RfidConnectionException(RfidConnectionFailure.CONNECTION_FAILED)
                    }
                }
                withTimeout(CONNECTION_TIMEOUT_MILLIS) { deviceConnected.await() }
                withContext(Dispatchers.IO) {
                    currentManager.createReader()
                }
                val initialized = withTimeout(CONNECTION_TIMEOUT_MILLIS) {
                    readerCreated.await()
                }
                if (!initialized || !currentManager.readerAvailable()) {
                    currentManager.disconnect()
                    throw RfidConnectionException(
                        RfidConnectionFailure.INITIALIZATION_FAILED
                    )
                }
                currentManager.triggerMode = TriggerMode.RFID
                _connectedDevice.value = device
            } catch (timeout: TimeoutCancellationException) {
                withContext(Dispatchers.IO) { disconnectAfterFailure(currentManager) }
                throw RfidConnectionException(RfidConnectionFailure.TIMEOUT)
            } catch (cancelled: CancellationException) {
                withContext(NonCancellable + Dispatchers.IO) {
                    disconnectAfterFailure(currentManager)
                }
                throw cancelled
            } catch (failure: RfidConnectionException) {
                withContext(Dispatchers.IO) { disconnectAfterFailure(currentManager) }
                throw failure
            } finally {
                connectionAttempt = null
                readerAttempt = null
                requestedDevice = null
            }
    }

    override suspend fun cancelConnection() {
        connectionAttempt?.completeExceptionally(
            kotlinx.coroutines.CancellationException("Connection cancelled")
        )
        readerAttempt?.completeExceptionally(
            kotlinx.coroutines.CancellationException("Connection cancelled")
        )
        connectionMutex.withLock {
            val currentManager = manager ?: return
            withContext(Dispatchers.IO) { disconnectAfterFailure(currentManager) }
        }
    }

    override suspend fun disconnect() {
        connectionMutex.withLock {
            val currentManager = manager ?: return
            withContext(Dispatchers.IO) {
                currentManager.releaseReader()
                if (!currentManager.disconnect()) {
                    throw RfidConnectionException(RfidConnectionFailure.UNKNOWN)
                }
            }
            _connectedDevice.value = null
        }
    }

    private fun disconnectAfterFailure(currentManager: RfidManager) {
        try {
            currentManager.releaseReader()
            currentManager.disconnect()
        } finally {
            _connectedDevice.value = null
        }
    }

    private fun toCompatibleDevice(
        device: BluetoothDevice,
        advertisedName: String? = null
    ): RfidDevice? {
        val name = advertisedName ?: try {
            device.name
        } catch (_: SecurityException) {
            throw RfidConnectionException(RfidConnectionFailure.PERMISSION_DENIED)
        } ?: return null
        if (!isCompatibleReaderName(name)) return null
        val address = try {
            device.address
        } catch (_: SecurityException) {
            throw RfidConnectionException(RfidConnectionFailure.PERMISSION_DENIED)
        }
        val paired = try {
            device.bondState == BluetoothDevice.BOND_BONDED
        } catch (_: SecurityException) {
            throw RfidConnectionException(RfidConnectionFailure.PERMISSION_DENIED)
        }
        return RfidDevice(name, address, paired)
    }

    private fun pairedDeviceName(address: String): String? = try {
        adapter?.bondedDevices
            ?.firstOrNull { it.address.equals(address, ignoreCase = true) }
            ?.name
    } catch (_: SecurityException) {
        null
    }

    private fun ensureBluetoothPermissions() {
        val required = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            listOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (required.any {
                ContextCompat.checkSelfPermission(application, it) !=
                    PackageManager.PERMISSION_GRANTED
            }
        ) {
            throw RfidConnectionException(RfidConnectionFailure.PERMISSION_DENIED)
        }
    }

    private val rfidEventListener = object : EventListener {
        override fun onDeviceConnected(device: Any?) {
            connectionAttempt?.complete(Unit)
        }

        override fun onDeviceDisconnected(device: Any?) {
            _connectedDevice.value = null
            val failure = RfidConnectionException(RfidConnectionFailure.DISCONNECTED)
            connectionAttempt?.completeExceptionally(failure)
            readerAttempt?.completeExceptionally(failure)
        }

        override fun onReaderCreated(success: Boolean, reader: RfidReader?) {
            val isReady = success && reader?.available() == true
            readerAttempt?.complete(isReady)
        }
    }

    companion object {
        const val CONNECTION_TIMEOUT_MILLIS = 30_000L

        fun isCompatibleReaderName(name: String): Boolean =
            name.contains("IH45", ignoreCase = true)
    }
}
