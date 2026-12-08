package com.ikea.rfid.view.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ikea.rfid.navigation.AppDestination

@Composable
fun HomeScreen(
    destinations: List<AppDestination>,
    onDestinationSelected: (AppDestination) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        destinations.forEachIndexed { index, destination ->
            Button(
                modifier = Modifier.width(240.dp),
                onClick = { onDestinationSelected(destination) }
            ) {
                Text(destination.title)
            }
            if (index < destinations.lastIndex) {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
