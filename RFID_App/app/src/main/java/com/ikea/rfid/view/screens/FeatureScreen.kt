package com.ikea.rfid.view.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.ikea.rfid.R

@Composable
fun WriteTagScreen(onBack: () -> Unit) {
    FeatureScreenContent(titleRes = R.string.encode_rfid, onBack = onBack)
}

@Composable
fun ValidateTagScreen(onBack: () -> Unit) {
    FeatureScreenContent(titleRes = R.string.validate_rfid, onBack = onBack)
}

@Composable
fun SearchPaletteScreen(onBack: () -> Unit) {
    FeatureScreenContent(titleRes = R.string.inventory, onBack = onBack)
}

@Composable
fun LocateTagScreen(onBack: () -> Unit) {
    FeatureScreenContent(titleRes = R.string.locate_tag, onBack = onBack)
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    FeatureScreenContent(titleRes = R.string.settings, onBack = onBack)
}

@Composable
fun ConnectScreen(onBack: () -> Unit) {
    FeatureScreenContent(titleRes = R.string.connect_rfid_reader, onBack = onBack)
}

@Composable
private fun FeatureScreenContent(titleRes: Int, onBack: () -> Unit) {
    Scaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(titleRes))
            Button(onClick = onBack) {
                Text(stringResource(R.string.back_to_home))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WriteTagScreenPreview() {
    WriteTagScreen(onBack = {})
}

@Preview(showBackground = true)
@Composable
private fun ValidateTagScreenPreview() {
    ValidateTagScreen(onBack = {})
}

@Preview(showBackground = true)
@Composable
private fun SearchPaletteScreenPreview() {
    SearchPaletteScreen(onBack = {})
}

@Preview(showBackground = true)
@Composable
private fun LocateTagScreenPreview() {
    LocateTagScreen(onBack = {})
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    SettingsScreen(onBack = {})
}

@Preview(showBackground = true)
@Composable
private fun ConnectScreenPreview() {
    ConnectScreen(onBack = {})
}
