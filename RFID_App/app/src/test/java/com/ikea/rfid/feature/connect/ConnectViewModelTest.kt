package com.ikea.rfid.feature.connect

import com.ikea.rfid.R
import com.ikea.rfid.feature.connect.contract.ConnectEffect
import com.ikea.rfid.feature.connect.contract.ConnectEvent
import com.ikea.rfid.feature.connect.contract.ConnectStatus
import com.ikea.rfid.rfid.domain.model.RfidConnectionException
import com.ikea.rfid.rfid.domain.model.RfidConnectionFailure
import com.ikea.rfid.rfid.domain.model.RfidDevice
import com.ikea.rfid.rfid.domain.model.RfidDeviceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ConnectViewModelTest {
    @Test
    fun permissionAndBluetoothStatesGateDiscovery() = runTest {
        val repository = FakeRepository()
        val viewModel = newViewModel(repository, backgroundScope)

        viewModel.onEvent(
            ConnectEvent.ScreenOpened(
                hasPermissions = false,
                isBluetoothSupported = true,
                isBluetoothEnabled = true
            )
        )
        assertEquals(
            ConnectEffect.RequestBluetoothPermissions,
            viewModel.effects.first()
        )
        assertFalse(viewModel.state.value.isScanning)

        viewModel.onEvent(
            ConnectEvent.PermissionsResult(granted = false, permanentlyDenied = false)
        )
        assertTrue(viewModel.state.value.isPermissionDenied)
        assertEquals(R.string.bluetooth_permission_required, viewModel.state.value.errorMessageRes)

        viewModel.onEvent(
            ConnectEvent.ScreenOpened(
                hasPermissions = true,
                isBluetoothSupported = true,
                isBluetoothEnabled = false
            )
        )
        assertTrue(viewModel.state.value.showBluetoothEnableDialog)
        assertFalse(viewModel.state.value.isScanning)
    }

    @Test
    fun discoveredDevicesAreDeduplicatedAndPairedDevicesStaySeparate() = runTest {
        val viewModel = newViewModel(FakeRepository(), backgroundScope)
        val paired = RfidDevice("IH45 paired", "00:11", isPaired = true)
        val nearby = RfidDevice("IH45 nearby", "AA:BB", isPaired = false)

        viewModel.onEvent(ConnectEvent.DeviceDiscovered(paired))
        viewModel.onEvent(ConnectEvent.DeviceDiscovered(nearby))
        viewModel.onEvent(ConnectEvent.DeviceDiscovered(nearby.copy(name = "IH45 updated")))

        assertEquals(listOf(paired), viewModel.state.value.pairedDevices)
        assertEquals(listOf(nearby.copy(name = "IH45 updated")), viewModel.state.value.discoveredDevices)
    }

    @Test
    fun permissionGrantedDiscoversCompatibleDevicesAndDeduplicatesResults() = runTest {
        val repository = FakeRepository()
        val firstDevice = RfidDevice("IH45", "00:11", isPaired = false)
        val duplicate = firstDevice.copy(name = "IH45 updated")
        repository.scanFlow = flowOf(firstDevice, duplicate)
        val viewModel = newViewModel(repository, backgroundScope)

        openScreenWithBluetooth(viewModel)
        repository.scanFinished.await()
        runCurrent()

        assertTrue(viewModel.state.value.hasBluetoothPermissions)
        assertTrue(viewModel.state.value.scanCompleted)
        assertEquals(listOf(duplicate), viewModel.state.value.discoveredDevices)
    }

    @Test
    fun completedScanWithNoResultsShowsEmptyState() = runTest {
        val repository = FakeRepository()
        val viewModel = newViewModel(repository, backgroundScope)

        openScreenWithBluetooth(viewModel)
        repository.scanFinished.await()
        runCurrent()

        assertTrue(viewModel.state.value.scanCompleted)
        assertTrue(viewModel.state.value.pairedDevices.isEmpty())
        assertTrue(viewModel.state.value.discoveredDevices.isEmpty())
    }

    @Test
    fun scanStopsAfterConfiguredTimeout() = runTest {
        val repository = FakeRepository().apply {
            scanFlow = flow { awaitCancellation() }
        }
        val viewModel = newViewModel(repository, backgroundScope)

        openScreenWithBluetooth(viewModel)
        repository.scanStarted.await()
        advanceTimeBy(ConnectViewModel.SCAN_TIMEOUT_MILLIS)
        runCurrent()

        assertFalse(viewModel.state.value.isScanning)
        assertTrue(viewModel.state.value.scanCompleted)
    }

    @Test
    fun connectionFailureRetrySuccessDisconnectAndUnexpectedDisconnectUpdateState() = runTest {
        val repository = FakeRepository().apply {
            connectionFailure = RfidConnectionFailure.TIMEOUT
        }
        val viewModel = newViewModel(repository, backgroundScope)
        val device = RfidDevice("IH45", "00:11", isPaired = true)
        viewModel.onEvent(
            ConnectEvent.ScreenOpened(
                hasPermissions = true,
                isBluetoothSupported = true,
                isBluetoothEnabled = true
            )
        )
        viewModel.onEvent(ConnectEvent.ConnectDeviceClicked(device))
        runCurrent()
        assertEquals(ConnectStatus.CONNECTION_FAILED, viewModel.state.value.connectionStatus)
        assertEquals(R.string.rfid_connection_timeout, viewModel.state.value.errorMessageRes)

        repository.connectionFailure = null
        viewModel.onEvent(ConnectEvent.RetryClicked)
        runCurrent()
        assertEquals(ConnectStatus.CONNECTED, viewModel.state.value.connectionStatus)
        assertEquals(device, viewModel.state.value.connectedDevice)

        viewModel.onEvent(ConnectEvent.DisconnectClicked)
        runCurrent()
        assertEquals(ConnectStatus.DISCONNECTED, viewModel.state.value.connectionStatus)
        assertNull(viewModel.state.value.connectedDevice)

        repository.connectedDevice.value = device
        runCurrent()
        assertEquals(ConnectStatus.CONNECTED, viewModel.state.value.connectionStatus)
        repository.connectedDevice.value = null
        runCurrent()
        assertEquals(ConnectStatus.DISCONNECTED, viewModel.state.value.connectionStatus)
    }

    @Test
    fun repeatedSearchDoesNotStartAnotherActiveScan() = runTest {
        val repository = FakeRepository().apply {
            scanFlow = flow {
                awaitCancellation()
            }
        }
        val viewModel = newViewModel(repository, backgroundScope)
        viewModel.onEvent(
            ConnectEvent.ScreenOpened(
                hasPermissions = true,
                isBluetoothSupported = true,
                isBluetoothEnabled = true
            )
        )
        repository.scanStarted.await()
        viewModel.onEvent(ConnectEvent.SearchClicked)
        assertTrue(viewModel.state.value.isScanning)
        assertEquals(1, repository.scanCount)
    }

    private fun newViewModel(
        repository: FakeRepository,
        scope: CoroutineScope
    ) = ConnectViewModel(repository, scope)

    private fun openScreenWithBluetooth(viewModel: ConnectViewModel) {
        viewModel.onEvent(
            ConnectEvent.ScreenOpened(
                hasPermissions = true,
                isBluetoothSupported = true,
                isBluetoothEnabled = true
            )
        )
    }

    private class FakeRepository : RfidDeviceRepository {
        override val connectedDevice = MutableStateFlow<RfidDevice?>(null)
        var connectionFailure: RfidConnectionFailure? = null
        var scanCount = 0
        val scanStarted = kotlinx.coroutines.CompletableDeferred<Unit>()
        val scanFinished = kotlinx.coroutines.CompletableDeferred<Unit>()
        var scanFlow: Flow<RfidDevice> = emptyFlow()

        override fun isBluetoothSupported() = true
        override fun isBluetoothEnabled() = true
        override suspend fun initialize() = Unit
        override fun pairedDevices() = emptyList<RfidDevice>()
        override fun scanDevices(): Flow<RfidDevice> = flow {
            scanCount++
            scanStarted.complete(Unit)
            try {
                scanFlow.collect { emit(it) }
            } finally {
                scanFinished.complete(Unit)
            }
        }

        override suspend fun connect(device: RfidDevice) {
            connectionFailure?.let { throw RfidConnectionException(it) }
            connectedDevice.value = device
        }

        override suspend fun cancelConnection() = Unit
        override suspend fun disconnect() {
            connectedDevice.value = null
        }
    }
}
