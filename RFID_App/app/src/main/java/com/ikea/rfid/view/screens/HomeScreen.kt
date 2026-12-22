package com.ikea.rfid.view.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colorResource(R.color.ikeaBlue),
                            colorResource(R.color.colorPrimaryDark)
                        )
                    )
                )
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 62.dp, height = 30.dp)
                    .clip(CircleShape)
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
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.padding(start = 12.dp),
                color = colorResource(R.color.ikeaWhite),
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            val statusColor = colorResource(
                if (isReaderConnected) R.color.ikeaSuccess else R.color.ikeaError
            )
            Surface(
                onClick = onReaderStatusClicked,
                enabled = !isReaderConnected,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                shape = RoundedCornerShape(9.dp),
                color = colorResource(
                    if (isReaderConnected) R.color.ikeaSuccessBackground
                    else R.color.ikeaErrorBackground
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(19.dp)
                            .clip(CircleShape)
                            .background(statusColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isReaderConnected) "✓" else "×",
                            color = colorResource(R.color.ikeaWhite),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = stringResource(
                            if (isReaderConnected) R.string.reader_connected
                            else R.string.reader_disconnected_tap_to_connect
                        ),
                        modifier = Modifier.padding(start = 10.dp),
                        color = statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = stringResource(R.string.choose_an_action),
                modifier = Modifier.padding(top = 14.dp, bottom = 8.dp),
                color = colorResource(R.color.ikeaNavy),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            destinations.chunked(2).forEach { rowDestinations ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowDestinations.forEach { destination ->
                        Surface(
                            onClick = { onDestinationSelected(destination) },
                            modifier = Modifier
                                .weight(1f)
                                .height(104.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = colorResource(R.color.ikeaWhite),
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                ActionIcon(
                                    destination = destination,
                                    modifier = Modifier.size(36.dp),
                                    color = colorResource(R.color.ikeaBlue)
                                )
                                Text(
                                    text = stringResource(destination.titleRes),
                                    modifier = Modifier.padding(top = 8.dp),
                                    color = colorResource(R.color.ikeaText),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    if (rowDestinations.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.store_operations_version),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 14.dp),
                color = colorResource(R.color.ikeaSecondaryText),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun ActionIcon(
    destination: AppDestination,
    modifier: Modifier = Modifier,
    color: Color
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val width = size.width
        val height = size.height
        when (destination) {
            AppDestination.WriteTag -> {
                val tag = Path().apply {
                    moveTo(width * 0.12f, height * 0.42f)
                    lineTo(width * 0.47f, height * 0.1f)
                    quadraticTo(width * 0.55f, height * 0.04f, width * 0.62f, height * 0.12f)
                    lineTo(width * 0.88f, height * 0.38f)
                    quadraticTo(width * 0.96f, height * 0.45f, width * 0.88f, height * 0.53f)
                    lineTo(width * 0.54f, height * 0.88f)
                    quadraticTo(width * 0.47f, height * 0.95f, width * 0.39f, height * 0.88f)
                    lineTo(width * 0.12f, height * 0.61f)
                    quadraticTo(width * 0.05f, height * 0.53f, width * 0.12f, height * 0.42f)
                    close()
                }
                drawPath(tag, color, style = stroke)
                drawCircle(color, radius = width * 0.045f, center = Offset(width * 0.68f, height * 0.3f))
            }
            AppDestination.ValidateTag -> {
                val shield = Path().apply {
                    moveTo(width * 0.5f, height * 0.08f)
                    lineTo(width * 0.88f, height * 0.22f)
                    lineTo(width * 0.84f, height * 0.58f)
                    quadraticTo(width * 0.78f, height * 0.82f, width * 0.5f, height * 0.94f)
                    quadraticTo(width * 0.22f, height * 0.82f, width * 0.16f, height * 0.58f)
                    lineTo(width * 0.12f, height * 0.22f)
                    close()
                }
                drawPath(shield, color, style = stroke)
                val check = Path().apply {
                    moveTo(width * 0.3f, height * 0.5f)
                    lineTo(width * 0.44f, height * 0.64f)
                    lineTo(width * 0.72f, height * 0.35f)
                }
                drawPath(check, color, style = stroke)
            }
            AppDestination.SearchPalette -> {
                repeat(3) { index ->
                    val top = height * (0.12f + index * 0.25f)
                    val layer = Path().apply {
                        moveTo(width * 0.5f, top)
                        lineTo(width * 0.9f, top + height * 0.18f)
                        lineTo(width * 0.5f, top + height * 0.36f)
                        lineTo(width * 0.1f, top + height * 0.18f)
                        close()
                    }
                    drawPath(layer, color, style = stroke)
                }
            }
            AppDestination.LocateTag -> {
                val pin = Path().apply {
                    moveTo(width * 0.5f, height * 0.92f)
                    quadraticTo(width * 0.14f, height * 0.52f, width * 0.14f, height * 0.38f)
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            width * 0.14f,
                            height * 0.08f,
                            width * 0.86f,
                            height * 0.8f
                        ),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false
                    )
                    quadraticTo(width * 0.86f, height * 0.52f, width * 0.5f, height * 0.92f)
                    close()
                }
                drawPath(pin, color, style = stroke)
                drawCircle(
                    color = color,
                    radius = width * 0.1f,
                    center = Offset(width * 0.5f, height * 0.38f),
                    style = stroke
                )
            }
            AppDestination.Settings -> {
                drawCircle(color, width * 0.34f, Offset(width * 0.5f, height * 0.5f), style = stroke)
                drawCircle(color, width * 0.12f, Offset(width * 0.5f, height * 0.5f), style = stroke)
                repeat(8) { index ->
                    val angle = Math.toRadians(index * 45.0)
                    val innerX = width * 0.5f + kotlin.math.cos(angle).toFloat() * width * 0.36f
                    val innerY = height * 0.5f + kotlin.math.sin(angle).toFloat() * height * 0.36f
                    val outerX = width * 0.5f + kotlin.math.cos(angle).toFloat() * width * 0.48f
                    val outerY = height * 0.5f + kotlin.math.sin(angle).toFloat() * height * 0.48f
                    drawLine(color, Offset(innerX, innerY), Offset(outerX, outerY), strokeWidth = stroke.width, cap = StrokeCap.Round)
                }
            }
            AppDestination.Connect -> {
                val bluetooth = Path().apply {
                    moveTo(width * 0.5f, height * 0.08f)
                    lineTo(width * 0.78f, height * 0.32f)
                    lineTo(width * 0.36f, height * 0.68f)
                    moveTo(width * 0.5f, height * 0.08f)
                    lineTo(width * 0.5f, height * 0.92f)
                    lineTo(width * 0.78f, height * 0.68f)
                    lineTo(width * 0.25f, height * 0.2f)
                    moveTo(width * 0.25f, height * 0.8f)
                    lineTo(width * 0.78f, height * 0.32f)
                }
                drawPath(bluetooth, color, style = stroke)
            }
            AppDestination.Home -> Unit
        }
    }
}

@Preview(showBackground = true, widthDp = 240, heightDp = 500)
@Composable
private fun HomeScreenPreview() {
    HomeScreen(
        destinations = listOf(
            AppDestination.WriteTag,
            AppDestination.ValidateTag,
            AppDestination.SearchPalette,
            AppDestination.LocateTag,
            AppDestination.Settings,
            AppDestination.Connect
        ),
        isReaderConnected = false,
        onDestinationSelected = {},
        onReaderStatusClicked = {}
    )
}
