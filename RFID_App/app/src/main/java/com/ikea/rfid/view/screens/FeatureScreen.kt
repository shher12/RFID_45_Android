package com.ikea.rfid.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ikea.rfid.R
import com.ikea.rfid.feature.scanner.CT37BarcodeManager
import com.ikea.rfid.feature.sscc.SSCCPlusEncoder
import com.ikea.rfid.feature.sscc.SSCCValidator
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.material3.OutlinedButton

@Composable
fun WriteTagScreen(
    draft: String,
    onDraftChanged: (String) -> Unit,
    onBack: () -> Unit
) {
    var generatedEpc by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var scannerMode by remember { mutableStateOf(false) }
    var scannerStatus by remember {
        mutableStateOf("Select Scan Barcode to initialize scanner")
    }

    val context = LocalContext.current
    val currentOnDraftChanged by rememberUpdatedState(onDraftChanged)

    DisposableEffect(context, scannerMode) {
        if (scannerMode) {
            val scannerManager = CT37BarcodeManager(
                context = context,
                onBarcodeScanned = { scannedSSCC ->
                    currentOnDraftChanged(scannedSSCC)
                    generatedEpc = ""
                    errorMessage = null
                },
                onStatusChanged = { status ->
                    scannerStatus = status
                }
            )

            scannerManager.initialize()

            onDispose {
                scannerManager.close()
            }
        } else {
            onDispose { }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ikeaBackground))
    ) {
        ScreenHeader(
            titleRes = R.string.encode_rfid,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colorResource(R.color.ikeaWhite),
                shape = MaterialTheme.shapes.medium,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!scannerMode) {
                            Button(
                                onClick = {
                                    scannerMode = false
                                    scannerStatus = "Manual entry selected"
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Manual Entry")
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    scannerMode = false
                                    scannerStatus = "Manual entry selected"
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Manual Entry")
                            }
                        }

                        if (scannerMode) {
                            Button(
                                onClick = {
                                    scannerMode = true
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Scan Barcode")
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    scannerMode = true
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Scan Barcode")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (scannerMode) {
                            "Mode: Barcode Scanner"
                        } else {
                            "Mode: Manual Entry"
                        },
                        style = MaterialTheme.typography.titleSmall
                    )

                    if (scannerMode) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = scannerStatus,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = draft,
                        onValueChange = {
                            onDraftChanged(it)
                            generatedEpc = ""
                            errorMessage = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("SSCC Number") },
                        singleLine = true,
                        readOnly = scannerMode
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (SSCCValidator.isValid(draft)) {
                                generatedEpc = SSCCPlusEncoder.encode(draft)
                                errorMessage = null
                            } else {
                                generatedEpc = ""
                                errorMessage =
                                    "Invalid SSCC. Please check the 18-digit number."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Validate & Generate EPC")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    errorMessage?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (generatedEpc.isNotEmpty()) {
                        Text(
                            text = "Generated EPC (HEX)",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = generatedEpc,
                            color = colorResource(R.color.ikeaNavy),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ValidateTagScreen(
    draft: String,
    onDraftChanged: (String) -> Unit,
    onBack: () -> Unit
) {
    FeatureScreenContent(
        titleRes = R.string.validate_rfid,
        fieldLabelRes = R.string.check_epc_label,
        draft = draft,
        onDraftChanged = onDraftChanged,
        onBack = onBack
    )
}

@Composable
fun LocateTagScreen(onBack: () -> Unit) {
    FeatureScreenContent(
        titleRes = R.string.locate_tag,
        onBack = onBack
    )
}

@Composable
fun SettingsScreen(
    isBottomNavigationScrollable: Boolean,
    onBottomNavigationScrollableChanged: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ikeaBackground))
    ) {

        ScreenHeader(
            titleRes = R.string.settings,
            onBack = onBack
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            color = colorResource(R.color.ikeaWhite),
            shape = MaterialTheme.shapes.medium,
            shadowElevation = 2.dp
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(modifier = Modifier.weight(1f)) {

                    Text(
                        text = stringResource(R.string.scrollable_navigation_title),
                        color = colorResource(R.color.ikeaNavy),
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = stringResource(R.string.scrollable_navigation_description),
                        modifier = Modifier.padding(top = 4.dp, end = 8.dp),
                        color = colorResource(R.color.ikeaSecondaryText),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Switch(
                    checked = isBottomNavigationScrollable,
                    onCheckedChange = onBottomNavigationScrollableChanged
                )
            }
        }
    }
}

@Composable
fun ConnectScreen(onBack: () -> Unit) {
    FeatureScreenContent(
        titleRes = R.string.connect_rfid_reader,
        onBack = onBack
    )
}

@Composable
private fun FeatureScreenContent(
    titleRes: Int,
    onBack: () -> Unit,
    fieldLabelRes: Int? = null,
    draft: String = "",
    onDraftChanged: ((String) -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ikeaBackground))
    ) {

        ScreenHeader(titleRes = titleRes, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colorResource(R.color.ikeaWhite),
                shape = MaterialTheme.shapes.medium,
                shadowElevation = 2.dp
            ) {

                Column(modifier = Modifier.padding(16.dp)) {

                    if (fieldLabelRes != null && onDraftChanged != null) {

                        OutlinedTextField(
                            value = draft,
                            onValueChange = onDraftChanged,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(fieldLabelRes)) },
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = stringResource(R.string.feature_input_hint),
                            color = colorResource(R.color.ikeaSecondaryText),
                            style = MaterialTheme.typography.bodySmall
                        )

                    } else {

                        Text(
                            text = stringResource(R.string.feature_ready_message),
                            color = colorResource(R.color.ikeaSecondaryText),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenHeader(
    titleRes: Int,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(R.color.ikeaBlue))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = stringResource(titleRes),
            color = colorResource(R.color.ikeaWhite),
            style = MaterialTheme.typography.titleLarge
        )

        TextButton(onClick = onBack) {
            Text(
                text = stringResource(R.string.home),
                color = colorResource(R.color.ikeaYellow)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WriteTagScreenPreview() {
    WriteTagScreen(
        draft = "",
        onDraftChanged = {},
        onBack = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    SettingsScreen(
        isBottomNavigationScrollable = false,
        onBottomNavigationScrollableChanged = {},
        onBack = {}
    )
}