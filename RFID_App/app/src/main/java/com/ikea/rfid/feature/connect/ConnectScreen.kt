package com.ikea.rfid.feature.connect

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikea.rfid.R
import com.ikea.rfid.feature.common.CollectBackToHomeEffect
import com.ikea.rfid.feature.connect.contract.ConnectEvent
import com.ikea.rfid.view.components.ScreenHeader

@Composable
fun ConnectRoute(onBackToHome: () -> Unit) {
    val connectViewModel: ConnectViewModel = viewModel()
    CollectBackToHomeEffect(connectViewModel.effects, onBackToHome)
    ConnectScreen(connectViewModel)
}

@Composable
fun ConnectScreen(viewModel: ConnectViewModel) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ikeaBackground))
    ) {
        ScreenHeader(
            titleRes = state.titleRes,
            onBack = { viewModel.onEvent(ConnectEvent.BackClicked) }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ConnectScreenPreview() {
    ConnectScreen(viewModel = ConnectViewModel())
}
