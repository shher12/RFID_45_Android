package com.ikea.rfid.feature.connect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikea.rfid.R
import com.ikea.rfid.feature.connect.contract.ConnectEffect
import com.ikea.rfid.feature.connect.contract.ConnectEvent
import com.ikea.rfid.feature.connect.contract.ConnectState
import com.ikea.rfid.feature.connect.contract.ConnectStatus
import com.ikea.rfid.feature.connect.domain.RfidConnectionException
import com.ikea.rfid.feature.connect.domain.RfidConnectionFailure
import com.ikea.rfid.feature.connect.domain.RfidDevice
import com.ikea.rfid.feature.connect.domain.RfidDeviceRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

class ConnectViewModel(
    private val repository: RfidDeviceRepository,
    scope: CoroutineScope? = null
) : ViewModel() {
    private val coroutineScope = scope ?: viewModelScope
    private val _state = MutableStateFlow(ConnectState())
    val state = _state.asStateFlow()

    private val effectChannel = Channel<ConnectEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    private var scanJob: Job? = null
    private var connectionJob: Job? = null

    init {
        coroutineScope.launch {
            repository.connectedDevice.collect {
                onEvent(ConnectEvent.ConnectionChanged(it))
            }
        }
        coroutineScope.launch {
            try {
                repository.initialize()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                onEvent(ConnectEvent.ScanFailed(R.string.rfid_manager_unavailable))
            }
        }
    }

    fun onEvent(event: ConnectEvent) {
        when (event) {
            ConnectEvent.BackClicked -> publishEffect(ConnectEffect.NavigateBackToHome)
            is ConnectEvent.ScreenOpened -> onScreenOpened(event)
            is ConnectEvent.PermissionsResult -> onPermissionsResult(event)
            ConnectEvent.RequestPermissionsClicked ->
                publishEffect(ConnectEffect.RequestBluetoothPermissions)
            ConnectEvent.OpenAppSettingsClicked ->
                publishEffect(ConnectEffect.OpenApplicationSettings)
            ConnectEvent.BluetoothEnableConfirmed -> {
                _state.value = _state.value.copy(showBluetoothEnableDialog = false)
                publishEffect(ConnectEffect.RequestBluetoothEnable)
            }
            ConnectEvent.BluetoothEnableCancelled ->
                _state.value = _state.value.copy(showBluetoothEnableDialog = false)
            is ConnectEvent.BluetoothStateChanged -> onBluetoothStateChanged(event.isEnabled)
            ConnectEvent.SearchClicked,
            ConnectEvent.RetryClicked -> onRetryOrSearch()
            is ConnectEvent.DeviceDiscovered -> addDevice(event.device)
            ConnectEvent.ScanFinished -> {
                _state.value = _state.value.copy(isScanning = false, scanCompleted = true)
            }
            is ConnectEvent.ScanFailed -> {
                scanJob = null
                _state.value = _state.value.copy(
                    isScanning = false,
                    scanCompleted = true,
                    errorMessageRes = event.messageRes,
                    isPermissionDenied = event.messageRes == R.string.bluetooth_permission_required
                )
            }
            is ConnectEvent.ConnectDeviceClicked -> connectDevice(event.device)
            ConnectEvent.DisconnectClicked -> disconnectDevice()
            ConnectEvent.CancelConnectionClicked -> cancelConnection()
            is ConnectEvent.ConnectionChanged -> {
                _state.value = if (event.device == null) {
                    _state.value.copy(
                        connectedDevice = null,
                        connectingDevice = null,
                        connectionStatus = if (_state.value.connectionStatus ==
                            ConnectStatus.CONNECTED
                        ) {
                            ConnectStatus.DISCONNECTED
                        } else {
                            _state.value.connectionStatus
                        }
                    )
                } else {
                    _state.value.copy(
                        connectedDevice = event.device,
                        connectingDevice = null,
                        connectionStatus = ConnectStatus.CONNECTED,
                        failedDevice = null,
                        errorMessageRes = null
                    )
                }
            }
            is ConnectEvent.ConnectionFailed -> {
                connectionJob = null
                _state.value = _state.value.copy(
                    connectionStatus = ConnectStatus.CONNECTION_FAILED,
                    connectingDevice = null,
                    failedDevice = event.device,
                    errorMessageRes = event.messageRes
                )
            }
        }
    }

    private fun onScreenOpened(event: ConnectEvent.ScreenOpened) {
        _state.value = _state.value.copy(
            isBluetoothSupported = event.isBluetoothSupported,
            isBluetoothEnabled = event.isBluetoothEnabled,
            hasBluetoothPermissions = event.hasPermissions,
            isPermissionDenied = false
        )
        if (!event.isBluetoothSupported) {
            _state.value = _state.value.copy(
                errorMessageRes = R.string.bluetooth_not_supported,
                scanCompleted = true
            )
        } else if (!event.hasPermissions) {
            publishEffect(ConnectEffect.RequestBluetoothPermissions)
        } else if (!event.isBluetoothEnabled) {
            _state.value = _state.value.copy(showBluetoothEnableDialog = true)
        } else {
            startScan()
        }
    }

    private fun onPermissionsResult(event: ConnectEvent.PermissionsResult) {
        _state.value = _state.value.copy(
            hasBluetoothPermissions = event.granted,
            isPermissionDenied = !event.granted,
            isPermissionPermanentlyDenied = !event.granted && event.permanentlyDenied,
            errorMessageRes = if (event.granted) null
            else R.string.bluetooth_permission_required
        )
        if (event.granted) {
            if (_state.value.isBluetoothEnabled) startScan()
            else _state.value = _state.value.copy(showBluetoothEnableDialog = true)
        }
    }

    private fun onBluetoothStateChanged(enabled: Boolean) {
        val previous = _state.value.isBluetoothEnabled
        _state.value = _state.value.copy(isBluetoothEnabled = enabled)
        if (!enabled) {
            scanJob?.cancel()
            scanJob = null
            val connectingDevice = _state.value.connectingDevice
            if (connectingDevice != null) {
                connectionJob?.cancel()
                connectionJob = null
                coroutineScope.launch {
                    try {
                        repository.cancelConnection()
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        _state.value = _state.value.copy(
                            errorMessageRes = R.string.rfid_connection_failed
                        )
                    }
                }
                _state.value = _state.value.copy(
                    isScanning = false,
                    connectionStatus = ConnectStatus.CONNECTION_FAILED,
                    connectingDevice = null,
                    failedDevice = connectingDevice,
                    errorMessageRes = R.string.bluetooth_disabled
                )
            } else {
                _state.value = _state.value.copy(isScanning = false)
            }
        } else if (!previous && _state.value.hasBluetoothPermissions) {
            startScan()
        }
    }

    private fun onRetryOrSearch() {
        val state = _state.value
        when {
            !state.isBluetoothSupported -> _state.value = state.copy(
                errorMessageRes = R.string.bluetooth_not_supported
            )
            !state.hasBluetoothPermissions ->
                publishEffect(ConnectEffect.RequestBluetoothPermissions)
            !state.isBluetoothEnabled ->
                _state.value = state.copy(showBluetoothEnableDialog = true)
            state.isScanning -> Unit
            state.connectionStatus == ConnectStatus.CONNECTION_FAILED &&
                state.failedDevice != null -> connectDevice(state.failedDevice)
            else -> startScan()
        }
    }

    private fun startScan() {
        if (_state.value.isScanning ||
            !_state.value.hasBluetoothPermissions ||
            !_state.value.isBluetoothEnabled ||
            !_state.value.isBluetoothSupported
        ) {
            return
        }
        scanJob?.cancel()
        _state.value = _state.value.copy(
            isScanning = true,
            scanCompleted = false,
            discoveredDevices = emptyList(),
            errorMessageRes = null
        )
        scanJob = coroutineScope.launch {
            try {
                val paired = withContext(Dispatchers.IO) { repository.pairedDevices() }
                _state.value = _state.value.copy(pairedDevices = paired.distinctByAddress())
                withTimeout(SCAN_TIMEOUT_MILLIS) {
                    repository.scanDevices().collect { device ->
                        onEvent(ConnectEvent.DeviceDiscovered(device))
                    }
                }
                onEvent(ConnectEvent.ScanFinished)
            } catch (timeout: TimeoutCancellationException) {
                if (!currentCoroutineContext().isActive) throw timeout
                onEvent(ConnectEvent.ScanFinished)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: RfidConnectionException) {
                onEvent(
                    ConnectEvent.ScanFailed(
                        if (failure.failure == RfidConnectionFailure.PERMISSION_DENIED) {
                            R.string.bluetooth_permission_required
                        } else {
                            R.string.bluetooth_scan_failed
                        }
                    )
                )
            } catch (_: SecurityException) {
                onEvent(ConnectEvent.ScanFailed(R.string.bluetooth_permission_required))
            } catch (_: Exception) {
                onEvent(ConnectEvent.ScanFailed(R.string.bluetooth_scan_failed))
            }
        }
    }

    private fun addDevice(device: RfidDevice) {
        val current = _state.value
        val paired = current.pairedDevices.toMutableList()
        val discovered = current.discoveredDevices.toMutableList()
        val matchingPairedIndex = paired.indexOfFirst {
            it.address.equals(device.address, ignoreCase = true)
        }
        if (device.isPaired || matchingPairedIndex >= 0) {
            if (matchingPairedIndex >= 0) paired.removeAt(matchingPairedIndex)
            paired.add(device.copy(isPaired = true))
            discovered.removeAll { it.address.equals(device.address, ignoreCase = true) }
        } else {
            discovered.removeAll { it.address.equals(device.address, ignoreCase = true) }
            discovered.add(device)
        }
        _state.value = current.copy(
            pairedDevices = paired,
            discoveredDevices = discovered
        )
    }

    private fun connectDevice(device: RfidDevice) {
        val current = _state.value
        if (current.connectionStatus == ConnectStatus.CONNECTING ||
            current.connectedDevice != null ||
            !current.hasBluetoothPermissions
        ) {
            if (!current.hasBluetoothPermissions) {
                publishEffect(ConnectEffect.RequestBluetoothPermissions)
            }
            return
        }
        if (!current.isBluetoothEnabled) {
            _state.value = current.copy(showBluetoothEnableDialog = true)
            return
        }
        scanJob?.cancel()
        scanJob = null
        _state.value = current.copy(
            isScanning = false,
            connectionStatus = ConnectStatus.CONNECTING,
            connectingDevice = device,
            failedDevice = null,
            errorMessageRes = null
        )
        connectionJob = coroutineScope.launch {
            try {
                repository.connect(device)
                onEvent(ConnectEvent.ConnectionChanged(device))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: RfidConnectionException) {
                onEvent(
                    ConnectEvent.ConnectionFailed(
                        device = device,
                        messageRes = failureMessage(failure.failure)
                    )
                )
            } catch (_: Exception) {
                onEvent(
                    ConnectEvent.ConnectionFailed(
                        device = device,
                        messageRes = R.string.rfid_connection_failed
                    )
                )
            }
        }
    }

    private fun disconnectDevice() {
        if (_state.value.connectionStatus == ConnectStatus.CONNECTING) return
        coroutineScope.launch {
            try {
                repository.disconnect()
                _state.value = _state.value.copy(
                    connectedDevice = null,
                    connectionStatus = ConnectStatus.DISCONNECTED,
                    errorMessageRes = null
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.value = _state.value.copy(
                    errorMessageRes = R.string.rfid_disconnect_failed
                )
            }
        }
    }

    private fun cancelConnection() {
        val device = _state.value.connectingDevice
        connectionJob?.cancel()
        connectionJob = null
        coroutineScope.launch {
            try {
                repository.cancelConnection()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.value = _state.value.copy(
                    errorMessageRes = R.string.rfid_connection_failed
                )
            }
            _state.value = _state.value.copy(
                connectionStatus = ConnectStatus.DISCONNECTED,
                connectingDevice = null,
                failedDevice = null,
                errorMessageRes = null
            )
        }
        if (device == null) {
            _state.value = _state.value.copy(connectionStatus = ConnectStatus.DISCONNECTED)
        }
    }

    private fun failureMessage(failure: RfidConnectionFailure): Int = when (failure) {
        RfidConnectionFailure.BLUETOOTH_DISABLED -> R.string.bluetooth_disabled
        RfidConnectionFailure.PERMISSION_DENIED -> R.string.bluetooth_permission_required
        RfidConnectionFailure.CONNECTION_FAILED -> R.string.rfid_connection_failed
        RfidConnectionFailure.INITIALIZATION_FAILED -> R.string.rfid_initialization_failed
        RfidConnectionFailure.TIMEOUT -> R.string.rfid_connection_timeout
        RfidConnectionFailure.DISCONNECTED -> R.string.rfid_connection_lost
        RfidConnectionFailure.UNKNOWN -> R.string.rfid_connection_failed
    }

    private fun List<RfidDevice>.distinctByAddress(): List<RfidDevice> =
        distinctBy { it.address.uppercase() }

    private fun publishEffect(effect: ConnectEffect) {
        check(effectChannel.trySend(effect).isSuccess) {
            "Unable to queue Connect effect: $effect"
        }
    }

    override fun onCleared() {
        scanJob?.cancel()
        super.onCleared()
    }

    companion object {
        const val SCAN_TIMEOUT_MILLIS = 15_000L
    }
}
