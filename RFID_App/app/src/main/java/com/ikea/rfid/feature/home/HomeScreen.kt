package com.ikea.rfid.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ikea.rfid.R
import com.ikea.rfid.navigation.AppDestination

@Composable
fun HomeScreen(
    destinations: List<AppDestination>,
    isReaderConnected: Boolean,
    onDestinationSelected: (AppDestination) -> Unit,
    onReaderStatusClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ikeaBackground))
    ) {
        Text(
            text = stringResource(R.string.app_name),
            modifier = Modifier
                .fillMaxWidth()
                .background(colorResource(R.color.ikeaBlue))
                .padding(horizontal = 16.dp, vertical = 18.dp),
            color = colorResource(R.color.ikeaWhite),
            style = MaterialTheme.typography.titleLarge
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onReaderStatusClicked,
                enabled = !isReaderConnected,
                modifier = Modifier.fillMaxWidth(),
                color = colorResource(
                    if (isReaderConnected) R.color.ikeaSuccessBackground
                    else R.color.ikeaErrorBackground
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = stringResource(
                        if (isReaderConnected) R.string.reader_connected
                        else R.string.reader_disconnected_tap_to_connect
                    ),
                    modifier = Modifier.padding(14.dp),
                    color = colorResource(
                        if (isReaderConnected) R.color.ikeaSuccess
                        else R.color.ikeaError
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = stringResource(R.string.choose_an_action),
                modifier = Modifier.padding(top = 8.dp),
                color = colorResource(R.color.ikeaNavy),
                style = MaterialTheme.typography.titleMedium
            )
            destinations.forEach { destination ->
                Surface(
                    onClick = { onDestinationSelected(destination) },
                    modifier = Modifier.fillMaxWidth(),
                    color = colorResource(R.color.ikeaWhite),
                    shape = MaterialTheme.shapes.medium,
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(destination.titleRes),
                            color = colorResource(R.color.ikeaText),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
            Text(
                text = stringResource(R.string.store_operations_version),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 8.dp),
                color = colorResource(R.color.ikeaSecondaryText),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    HomeScreen(
        destinations = listOf(
            AppDestination.WriteTag,
            AppDestination.ValidateTag,
            AppDestination.About,
            AppDestination.LocateTag,
            AppDestination.Settings,
            AppDestination.Connect
        ),
        isReaderConnected = false,
        onDestinationSelected = {},
        onReaderStatusClicked = {}
    )
}
