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
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun WriteTagScreen(onBack: () -> Unit) {
    FeatureScreenContent(title = "Encode RFID", onBack = onBack)
}

@Composable
fun ValidateTagScreen(onBack: () -> Unit) {
    FeatureScreenContent(title = "Validate Tag", onBack = onBack)
}

@Composable
fun SearchPaletteScreen(onBack: () -> Unit) {
    FeatureScreenContent(title = "Inventory", onBack = onBack)
}

@Composable
fun LocateTagScreen(onBack: () -> Unit) {
    FeatureScreenContent(title = "Locate Tag", onBack = onBack)
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    FeatureScreenContent(title = "Settings", onBack = onBack)
}

@Composable
fun ConnectScreen(onBack: () -> Unit) {
    FeatureScreenContent(title = "Connect RFID Reader", onBack = onBack)
}

@Composable
private fun FeatureScreenContent(title: String, onBack: () -> Unit) {
    Scaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title)
            Button(onClick = onBack) {
                Text("Back to Home")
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
