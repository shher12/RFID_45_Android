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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ikea.rfid.R

@Composable
fun WriteTagScreen(draft: String, onDraftChanged: (String) -> Unit, onBack: () -> Unit) {
    FeatureScreenContent(
        titleRes = R.string.encode_rfid,
        fieldLabelRes = R.string.encode_epc_label,
        draft = draft,
        onDraftChanged = onDraftChanged,
        onBack = onBack
    )
}

@Composable
fun ValidateTagScreen(draft: String, onDraftChanged: (String) -> Unit, onBack: () -> Unit) {
    FeatureScreenContent(
        titleRes = R.string.validate_rfid,
        fieldLabelRes = R.string.check_epc_label,
        draft = draft,
        onDraftChanged = onDraftChanged,
        onBack = onBack
    )
}

@Composable
fun SearchPaletteScreen(draft: String, onDraftChanged: (String) -> Unit, onBack: () -> Unit) {
    FeatureScreenContent(
        titleRes = R.string.inventory,
        fieldLabelRes = R.string.search_query_label,
        draft = draft,
        onDraftChanged = onDraftChanged,
        onBack = onBack
    )
}

@Composable
fun LocateTagScreen(onBack: () -> Unit) {
    FeatureScreenContent(titleRes = R.string.locate_tag, onBack = onBack)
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
        ScreenHeader(titleRes = R.string.settings, onBack = onBack)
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
    FeatureScreenContent(titleRes = R.string.connect_rfid_reader, onBack = onBack)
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
private fun ScreenHeader(titleRes: Int, onBack: () -> Unit) {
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
    WriteTagScreen(draft = "", onDraftChanged = {}, onBack = {})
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
