package com.ikea.rfid.feature.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikea.rfid.R

@Composable
fun SettingsScreen(
    isBottomNavigationScrollable: Boolean,
    onBottomNavigationScrollableChanged: (Boolean) -> Unit,
    onAntennaStrengthClick: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ikeaWhite))
    ) {
        SettingsHeader(onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            SettingsSection(titleRes = R.string.settings_general) {
                SettingsRow(
                    iconRes = R.drawable.ic_settings_language,
                    titleRes = R.string.settings_language,
                    valueRes = R.string.settings_language_value
                )
                SettingsRow(
                    iconRes = R.drawable.ic_settings_antenna,
                    titleRes = R.string.antenna_strength,
                    onClick = onAntennaStrengthClick
                )
            }
            SettingsSection(titleRes = R.string.settings_region_time) {
                SettingsRow(
                    iconRes = R.drawable.ic_settings_region,
                    titleRes = R.string.settings_country_region,
                    valueRes = R.string.settings_country_region_value
                )
                SettingsRow(
                    iconRes = R.drawable.ic_settings_date,
                    titleRes = R.string.settings_date_time,
                    valueRes = R.string.settings_date_time_value
                )
            }
            SettingsSection(titleRes = R.string.settings_application) {
                SettingsRow(
                    iconRes = R.drawable.ic_settings_configuration,
                    titleRes = R.string.settings_app_configuration
                )
                SettingsRow(
                    iconRes = R.drawable.ic_settings_about,
                    titleRes = R.string.about
                )
            }
        }
    }
}

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(colorResource(R.color.ikeaBlue))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = onBack,
            modifier = Modifier.size(44.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_settings_back),
                contentDescription = stringResource(R.string.back_to_settings),
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = stringResource(R.string.settings),
            modifier = Modifier.padding(start = 8.dp),
            color = colorResource(R.color.ikeaWhite),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(width = 62.dp, height = 30.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(colorResource(R.color.ikeaYellow)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.ikea_brand),
                color = colorResource(R.color.ikeaBlue),
                fontSize = 14.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun SettingsSection(titleRes: Int, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(titleRes),
            modifier = Modifier.padding(start = 18.dp, top = 16.dp, bottom = 4.dp),
            color = colorResource(R.color.ikeaNavy),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        content()
    }
}

@Composable
private fun SettingsRow(
    iconRes: Int,
    titleRes: Int,
    valueRes: Int? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .padding(horizontal = 18.dp)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(34.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 10.dp)
        ) {
            Text(
                text = stringResource(titleRes),
                color = colorResource(R.color.ikeaNavy),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            if (valueRes != null) {
                Text(
                    text = stringResource(valueRes),
                    modifier = Modifier.padding(top = 1.dp),
                    color = colorResource(R.color.ikeaText),
                    fontSize = 14.sp
                )
            }
        }
        Image(
            painter = painterResource(R.drawable.ic_settings_chevron),
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
    }
}


@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    SettingsScreen(
        isBottomNavigationScrollable = false,
        onBottomNavigationScrollableChanged = {},
        onAntennaStrengthClick = {},
        onBack = {}
    )
}