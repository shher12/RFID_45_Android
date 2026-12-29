package com.ikea.rfid.feature.about

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ikea.rfid.BuildConfig
import com.ikea.rfid.R
import com.ikea.rfid.feature.about.contract.AboutEffect
import com.ikea.rfid.feature.about.contract.AboutEvent
import com.ikea.rfid.feature.about.contract.AboutState
import kotlinx.coroutines.flow.collect

@Composable
fun AboutRoute(onBack: () -> Unit) {
    val context = LocalContext.current
    val initialState = remember(context) {
        AboutState(
            appName = context.getString(R.string.app_name),
            version = BuildConfig.VERSION_NAME,
            disclaimer = context.getString(R.string.about_usage_disclaimer),
            usageHelp = context.resources.getStringArray(R.array.about_usage_help).toList(),
            supportEmail = context.getString(R.string.about_support_email_value),
            supportPhone = context.getString(R.string.about_support_phone_value)
        )
    }
    val factory = remember(initialState) {
        viewModelFactory {
            initializer { AboutViewModel(initialState) }
        }
    }
    val aboutViewModel: AboutViewModel = viewModel(factory = factory)
    AboutScreen(viewModel = aboutViewModel, onBack = onBack)
}

@Composable
fun AboutScreen(viewModel: AboutViewModel, onBack: () -> Unit) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner, context) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                val intent = when (effect) {
                    is AboutEffect.OpenSupportEmail -> Intent(
                        Intent.ACTION_SENDTO,
                        Uri.fromParts("mailto", effect.email, null)
                    )
                    is AboutEffect.OpenSupportPhone -> Intent(
                        Intent.ACTION_DIAL,
                        Uri.fromParts("tel", effect.phone, null)
                    )
                }
                try {
                    context.startActivity(intent)
                } catch (_: ActivityNotFoundException) {
                    val message = when (effect) {
                        is AboutEffect.OpenSupportEmail -> R.string.no_email_app_found
                        is AboutEffect.OpenSupportPhone -> R.string.no_phone_app_found
                    }
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    AboutContent(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack
    )
}

@Composable
private fun AboutContent(
    state: AboutState,
    onEvent: (AboutEvent) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ikeaBackground))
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
                text = stringResource(R.string.about),
                color = colorResource(R.color.ikeaWhite),
                style = MaterialTheme.typography.titleLarge
            )
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.home), color = colorResource(R.color.ikeaYellow))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AboutSection(title = stringResource(R.string.about_app_section)) {
                Text(
                    text = state.appName,
                    color = colorResource(R.color.ikeaNavy),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.about_version, state.version),
                    modifier = Modifier.padding(top = 4.dp),
                    color = colorResource(R.color.ikeaSecondaryText),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            AboutSection(title = stringResource(R.string.about_usage_rules_section)) {
                Text(
                    text = state.disclaimer,
                    color = colorResource(R.color.ikeaText),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            AboutSection(title = stringResource(R.string.about_help_section)) {
                state.usageHelp.forEachIndexed { index, instruction ->
                    Text(
                        text = stringResource(R.string.about_help_step, index + 1, instruction),
                        color = colorResource(R.color.ikeaText),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (index != state.usageHelp.lastIndex) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            AboutSection(title = stringResource(R.string.about_support_section)) {
                Text(
                    text = stringResource(R.string.about_support_email, state.supportEmail),
                    color = colorResource(R.color.ikeaText),
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = { onEvent(AboutEvent.SupportEmailClicked) },
                    enabled = state.isSupportEmailValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(stringResource(R.string.email_support))
                }
                Text(
                    text = stringResource(R.string.about_support_phone, state.supportPhone),
                    modifier = Modifier.padding(top = 12.dp),
                    color = colorResource(R.color.ikeaText),
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = { onEvent(AboutEvent.SupportPhoneClicked) },
                    enabled = state.isSupportPhoneValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(stringResource(R.string.call_support))
                }
                if (!state.isSupportEmailValid || !state.isSupportPhoneValid) {
                    Text(
                        text = stringResource(R.string.about_contacts_configuration_note),
                        modifier = Modifier.padding(top = 8.dp),
                        color = colorResource(R.color.ikeaSecondaryText),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutSection(title: String, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colorResource(R.color.ikeaWhite),
        shape = MaterialTheme.shapes.medium,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = colorResource(R.color.ikeaBlue),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AboutScreenPreview() {
    AboutContent(
        state = AboutState(
            appName = "IKEA RFID Scan",
            version = "1.0",
            disclaimer = "Use only as authorized and follow local store procedures.",
            usageHelp = listOf("Connect the approved reader.", "Choose the required operation."),
            supportEmail = "Not configured",
            supportPhone = "Not configured"
        ),
        onEvent = {},
        onBack = {}
    )
}
