package com.ikea.rfid.feature.validate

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
import com.ikea.rfid.feature.validate.contract.ValidateTagEvent
import com.ikea.rfid.view.components.ScreenHeader

@Composable
fun ValidateTagRoute(onBackToHome: () -> Unit, modifier: Modifier = Modifier) {
    val validateTagViewModel: ValidateTagViewModel = viewModel()
    CollectBackToHomeEffect(validateTagViewModel.effects, onBackToHome)
    ValidateTagScreen(validateTagViewModel, modifier = modifier)
}

@Composable
fun ValidateTagScreen(viewModel: ValidateTagViewModel, modifier: Modifier = Modifier) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.ikeaBackground))
    ) {
        ScreenHeader(
            titleRes = state.titleRes,
            onBack = { viewModel.onEvent(ValidateTagEvent.BackClicked) }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ValidateTagScreenPreview() {
    ValidateTagScreen(viewModel = ValidateTagViewModel())
}
