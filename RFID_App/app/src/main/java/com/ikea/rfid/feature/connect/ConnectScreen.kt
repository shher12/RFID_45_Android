package com.ikea.rfid.feature.connect

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ikea.rfid.MyApplication
import com.ikea.rfid.R
import com.ikea.rfid.feature.connect.contract.ConnectEffect
import com.ikea.rfid.feature.connect.contract.ConnectEvent
import com.ikea.rfid.feature.connect.contract.ConnectState
import com.ikea.rfid.feature.connect.contract.ConnectStatus
import com.ikea.rfid.rfid.domain.model.RfidDevice
import com.ikea.rfid.view.components.ScreenHeader

@Composable
fun ConnectRoute(onBackToHome: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context as? Activity
    val myApplication = context.applicationContext as MyApplication
    val bluetoothAdapter = remember {
        context.getSystemService(BluetoothManager::class.java)?.adapter
    }
    val factory = remember(myApplication) {
        viewModelFactory {
            initializer { ConnectViewModel(myApplication.rfidDeviceRepository) }
        }
    }
    val connectViewModel: ConnectViewModel = viewModel(factory = factory)
    val connectState = connectViewModel.state.collectAsStateWithLifecycle().value
    val lifecycleOwner = LocalLifecycleOwner.current

    var permissionRequestAttempted by rememberSaveable { mutableStateOf(false) }
    var permissionRequestWasRepeated by remember { mutableStateOf(false) }
    val requiredPermissions = remember { requiredBluetoothPermissions() }
    fun hasRequiredPermissions(): Boolean = requiredPermissions.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        permissionRequestAttempted = true
        val granted = hasRequiredPermissions()
        val permanentlyDenied = !granted &&
                permissionRequestWasRepeated &&
                activity != null &&
                requiredPermissions.any { permission ->
                    ContextCompat.checkSelfPermission(context, permission) !=
                            PackageManager.PERMISSION_GRANTED &&
                            !ActivityCompat.shouldShowRequestPermissionRationale(
                                activity,
                                permission
                            )
                }
        connectViewModel.onEvent(
            ConnectEvent.PermissionsResult(
                granted = granted,
                permanentlyDenied = permanentlyDenied
            )
        )
    }
    val bluetoothEnableLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        connectViewModel.onEvent(
            ConnectEvent.BluetoothStateChanged(isBluetoothEnabled(bluetoothAdapter))
        )
    }

    LaunchedEffect(connectViewModel) {
        connectViewModel.onEvent(
            ConnectEvent.ScreenOpened(
                hasPermissions = hasRequiredPermissions(),
                isBluetoothSupported = bluetoothAdapter != null,
                isBluetoothEnabled = isBluetoothEnabled(bluetoothAdapter)
            )
        )
    }

    DisposableEffect(lifecycleOwner, connectViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = hasRequiredPermissions()
                if (granted != connectViewModel.state.value.hasBluetoothPermissions) {
                    connectViewModel.onEvent(
                        ConnectEvent.PermissionsResult(
                            granted = granted,
                            permanentlyDenied = false
                        )
                    )
                }
                connectViewModel.onEvent(
                    ConnectEvent.BluetoothStateChanged(isBluetoothEnabled(bluetoothAdapter))
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(connectViewModel, context, onBackToHome) {
        connectViewModel.effects.collect { effect ->
            when (effect) {
                ConnectEffect.NavigateBackToHome -> onBackToHome()
                ConnectEffect.RequestBluetoothPermissions -> {
                    permissionRequestWasRepeated = permissionRequestAttempted
                    permissionRequestAttempted = true
                    val missingPermissions = requiredPermissions.filterNot { permission ->
                        ContextCompat.checkSelfPermission(context, permission) ==
                                PackageManager.PERMISSION_GRANTED
                    }.toTypedArray()
                    if (missingPermissions.isNotEmpty()) {
                        permissionLauncher.launch(missingPermissions)
                    }
                }

                ConnectEffect.RequestBluetoothEnable -> {
                    bluetoothEnableLauncher.launch(
                        Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                    )
                }

                ConnectEffect.OpenApplicationSettings -> {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                    )
                }
            }
        }
    }

    ConnectContent(connectState = connectState, onEvent = connectViewModel::onEvent)

}

private fun isBluetoothEnabled(adapter: BluetoothAdapter?): Boolean = try {
    adapter?.isEnabled == true
} catch (_: SecurityException) {
    false
}

@Composable
fun ConnectScreen(viewModel: ConnectViewModel, modifier: Modifier = Modifier) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    ConnectContent(connectState = state, onEvent = viewModel::onEvent, modifier = modifier)
}

@Composable
private fun ConnectContent(
    connectState: ConnectState,
    onEvent: (ConnectEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val connectedDeviceAddress = connectState.connectedDevice?.address
    val pairedDevices = connectState.pairedDevices.filterNot {
        it.address.equals(connectedDeviceAddress, ignoreCase = true)
    }
    val discoveredDevices = connectState.discoveredDevices.filterNot { device ->
        device.address.equals(connectedDeviceAddress, ignoreCase = true) ||
                pairedDevices.any { it.address.equals(device.address, ignoreCase = true) }
    }
    val shouldShowEmptyList = connectState.hasBluetoothPermissions &&
            connectState.isBluetoothEnabled &&
            !connectState.isScanning &&
            connectState.scanCompleted &&
            connectState.connectedDevice == null &&
            !connectState.hasDevices

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ikeaBackground))
    ) {
        ScreenHeader(
            titleRes = connectState.titleRes,
            onBack = { onEvent(ConnectEvent.BackClicked) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.device_list),
                modifier = Modifier.weight(1f),
                color = colorResource(R.color.ikeaNavy),
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(
                onClick = { onEvent(ConnectEvent.SearchClicked) },
                enabled = !connectState.isScanning &&
                        connectState.connectionStatus != ConnectStatus.CONNECTING &&
                        connectState.hasBluetoothPermissions &&
                        connectState.isBluetoothEnabled
            ) {
                Text(
                    text = stringResource(R.string.search),
                    color = colorResource(R.color.ikeaBlue)
                )
            }
        }

        if (connectState.isScanning) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = colorResource(R.color.ikeaBlue)
                )
                Text(
                    text = stringResource(R.string.scanning_bluetooth_devices),
                    modifier = Modifier.padding(start = 12.dp),
                    color = colorResource(R.color.ikeaSecondaryText),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            connectState.errorMessageRes?.let { errorRes ->
                item(key = "connection_error") {
                    MessageCard(
                        message = stringResource(errorRes),
                        isError = true
                    )
                }
            }

            if (!connectState.isBluetoothSupported) {
                item(key = "bluetooth_unsupported") {
                    MessageCard(
                        message = stringResource(R.string.bluetooth_not_supported),
                        isError = true
                    )
                }
            } else if (!connectState.hasBluetoothPermissions) {
                item(key = "permission_required") {
                    MessageCard(
                        message = stringResource(R.string.bluetooth_permission_explanation),
                        isError = false
                    )
                    Button(
                        onClick = {
                            onEvent(
                                if (connectState.isPermissionPermanentlyDenied) {
                                    ConnectEvent.OpenAppSettingsClicked
                                } else {
                                    ConnectEvent.RequestPermissionsClicked
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(
                            stringResource(
                                if (connectState.isPermissionPermanentlyDenied) {
                                    R.string.open_app_settings
                                } else {
                                    R.string.grant_bluetooth_permission
                                }
                            )
                        )
                    }
                    if (connectState.isPermissionPermanentlyDenied) {
                        Text(
                            text = stringResource(R.string.bluetooth_permission_settings_hint),
                            modifier = Modifier.padding(top = 8.dp),
                            color = colorResource(R.color.ikeaSecondaryText),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            } else if (connectState.isBluetoothSupported && !connectState.isBluetoothEnabled) {
                item(key = "bluetooth_disabled") {
                    MessageCard(
                        message = stringResource(R.string.bluetooth_disabled),
                        isError = false
                    )
                    Button(
                        onClick = { onEvent(ConnectEvent.RetryClicked) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(stringResource(R.string.turn_on_bluetooth))
                    }
                }
            }

            connectState.connectedDevice?.let { device ->
                item(key = "connected_header") {
                    SectionHeader(text = stringResource(R.string.connected_device))
                }
                item(key = "connected_${device.address}") {
                    DeviceCard(
                        device = device,
                        isConnected = true,
                        isConnecting = false,
                        onConnect = {},
                        onDisconnect = { onEvent(ConnectEvent.DisconnectClicked) }
                    )
                }
            }

            if (pairedDevices.isNotEmpty()) {
                item(key = "paired_header") {
                    SectionHeader(text = stringResource(R.string.previously_paired_devices))
                }
                items(pairedDevices, key = { "paired_${it.address}" }) { device ->
                    DeviceCard(
                        device = device,
                        isConnected = false,
                        isConnecting = connectState.connectingDevice == device,
                        onConnect = { onEvent(ConnectEvent.ConnectDeviceClicked(device)) },
                        onDisconnect = { onEvent(ConnectEvent.DisconnectClicked) }
                    )
                }
            }

            if (discoveredDevices.isNotEmpty()) {
                item(key = "nearby_header") {
                    SectionHeader(text = stringResource(R.string.nearby_devices))
                }
                items(discoveredDevices, key = { "nearby_${it.address}" }) { device ->
                    DeviceCard(
                        device = device,
                        isConnected = false,
                        isConnecting = connectState.connectingDevice == device,
                        onConnect = { onEvent(ConnectEvent.ConnectDeviceClicked(device)) },
                        onDisconnect = { onEvent(ConnectEvent.DisconnectClicked) }
                    )
                }
            }

            if (connectState.connectionStatus == ConnectStatus.CONNECTING) {
                item(key = "connecting") {
                    MessageCard(
                        message = stringResource(R.string.connecting_to_reader),
                        isError = false,
                        showProgress = true
                    )
                    OutlinedButton(
                        onClick = { onEvent(ConnectEvent.CancelConnectionClicked) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            }

            if (connectState.connectionStatus == ConnectStatus.CONNECTION_FAILED) {
                item(key = "connection_actions") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onEvent(ConnectEvent.RetryClicked) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.retry))
                        }
                        OutlinedButton(
                            onClick = { onEvent(ConnectEvent.CancelConnectionClicked) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.cancel))
                        }
                    }
                }
            }

            if (shouldShowEmptyList) {
                item(key = "empty_state") {
                    Text(
                        text = stringResource(R.string.no_rfid_devices_found),
                        modifier = Modifier.padding(top = 20.dp),
                        color = colorResource(R.color.ikeaNavy),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.rfid_device_discovery_guidance),
                        modifier = Modifier.padding(top = 8.dp),
                        color = colorResource(R.color.ikeaSecondaryText),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = { onEvent(ConnectEvent.RetryClicked) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    ) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }
            item(key = "bottom_spacing") { Spacer(modifier = Modifier.size(8.dp)) }
        }
    }

    if (connectState.showBluetoothEnableDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(ConnectEvent.BluetoothEnableCancelled) },
            title = { Text(stringResource(R.string.bluetooth_enable_title)) },
            text = { Text(stringResource(R.string.bluetooth_enable_message)) },
            confirmButton = {
                TextButton(onClick = { onEvent(ConnectEvent.BluetoothEnableConfirmed) }) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(ConnectEvent.BluetoothEnableCancelled) }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun DeviceCard(
    device: RfidDevice,
    isConnected: Boolean,
    isConnecting: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (isConnected) {
            colorResource(R.color.ikeaSuccessBackground)
        } else {
            colorResource(R.color.ikeaWhite)
        },
        shape = MaterialTheme.shapes.medium,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = device.name,
                color = colorResource(R.color.ikeaNavy),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = device.address,
                modifier = Modifier.padding(top = 4.dp),
                color = colorResource(R.color.ikeaSecondaryText),
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = stringResource(
                    when {
                        isConnected -> R.string.connected
                        isConnecting -> R.string.connecting
                        device.isPaired -> R.string.paired
                        else -> R.string.available
                    }
                ),
                modifier = Modifier.padding(top = 4.dp),
                color = colorResource(
                    if (isConnected) R.color.ikeaSuccess else R.color.ikeaSecondaryText
                ),
                style = MaterialTheme.typography.labelMedium
            )
            Button(
                onClick = if (isConnected) onDisconnect else onConnect,
                enabled = isConnected || !isConnecting,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                if (isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = colorResource(R.color.ikeaWhite)
                    )
                    Text(
                        text = stringResource(R.string.connecting),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                } else {
                    Text(
                        stringResource(
                            if (isConnected) R.string.disconnect else R.string.connect
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
        color = colorResource(R.color.ikeaNavy),
        style = MaterialTheme.typography.titleSmall
    )
}

@Composable
private fun MessageCard(message: String, isError: Boolean, showProgress: Boolean = false) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (isError) {
            colorResource(R.color.ikeaErrorBackground)
        } else {
            colorResource(R.color.ikeaWhite)
        },
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showProgress) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = colorResource(R.color.ikeaBlue)
                )
                Spacer(modifier = Modifier.size(12.dp))
            }
            Text(
                text = message,
                color = colorResource(
                    if (isError) R.color.ikeaError else R.color.ikeaText
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun requiredBluetoothPermissions(): Array<String> =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT
        )
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

@Preview(showBackground = true)
@Composable
private fun ConnectScreenPreview() {
    ConnectContent(
        connectState = ConnectState(
            isBluetoothEnabled = true,
            hasBluetoothPermissions = true,
            scanCompleted = true,
            pairedDevices = listOf(
                RfidDevice("IH45-1234", "00:11:22:33:44:55", true)
            ),
            discoveredDevices = listOf(
                RfidDevice("IH45-5678", "AA:BB:CC:DD:EE:FF", false)
            )
        ),
        onEvent = {}
    )
}
