package com.ikea.rfid.view.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikea.rfid.navigation.AppDestination

private val Navy = Color(0xFF09245A)
private val Blue = Color(0xFF0067B1)
private val Yellow = Color(0xFFFFD817)
private val Green = Color(0xFF008000)
private val Red = Color(0xFFC62828)

@Composable
fun HomeScreen(
    destinations: List<AppDestination>,
    isReaderConnected: Boolean,
    onDestinationSelected: (AppDestination) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Brush.horizontalGradient(listOf(Color(0xFF0879C7), Color(0xFF00549A))))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 62.dp, height = 30.dp)
                    .clip(CircleShape)
                    .background(Yellow),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "IKEA",
                    color = Blue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Text(
                text = "IKEA RFID Scan",
                modifier = Modifier.padding(start = 12.dp),
                color = Color.White,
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
            val statusColor = if (isReaderConnected) Green else Red
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isReaderConnected) Color(0xFFE4F4E9) else Color(0xFFFCE8E8))
                    .padding(horizontal = 12.dp),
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
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (isReaderConnected) "Reader connected" else "Reader disconnected",
                    modifier = Modifier.padding(start = 10.dp),
                    color = statusColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "Choose an action",
                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
                color = Navy,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            destinations.forEachIndexed { index, destination ->
                val isWriteTag = destination == AppDestination.WriteTag
                Surface(
                    onClick = { onDestinationSelected(destination) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .then(
                            if (isWriteTag) Modifier
                            else Modifier.border(1.5.dp, Blue, RoundedCornerShape(9.dp))
                        ),
                    shape = RoundedCornerShape(9.dp),
                    color = if (isWriteTag) Yellow else Color.White
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ActionIcon(
                            destination = destination,
                            modifier = Modifier.size(34.dp),
                            color = Blue
                        )
                        Text(
                            text = destination.title,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 20.dp),
                            color = Navy,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val path = Path().apply {
                                moveTo(size.width * 0.35f, size.height * 0.2f)
                                lineTo(size.width * 0.7f, size.height * 0.5f)
                                lineTo(size.width * 0.35f, size.height * 0.8f)
                            }
                            drawPath(
                                path = path,
                                color = Blue,
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }
                if (index < destinations.lastIndex) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Store operations • v1.0",
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 14.dp),
                color = Color(0xFF52617A),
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
                drawRoundRect(
                    color = color,
                    topLeft = Offset(width * 0.18f, height * 0.08f),
                    size = Size(width * 0.53f, height * 0.82f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(width * 0.04f),
                    style = stroke
                )
                val foldedCorner = Path().apply {
                    moveTo(width * 0.54f, height * 0.08f)
                    lineTo(width * 0.54f, height * 0.3f)
                    lineTo(width * 0.71f, height * 0.3f)
                }
                drawPath(foldedCorner, color, style = stroke)
                val check = Path().apply {
                    moveTo(width * 0.35f, height * 0.61f)
                    lineTo(width * 0.47f, height * 0.73f)
                    lineTo(width * 0.83f, height * 0.42f)
                }
                drawPath(check, color, style = stroke)
            }
            AppDestination.SearchPalette -> {
                drawCircle(
                    color = color,
                    radius = width * 0.32f,
                    center = Offset(width * 0.42f, height * 0.42f),
                    style = stroke
                )
                drawLine(
                    color,
                    Offset(width * 0.65f, height * 0.65f),
                    Offset(width * 0.91f, height * 0.91f),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round
                )
            }
            AppDestination.Settings -> {
                drawCircle(
                    color = color,
                    radius = width * 0.37f,
                    center = Offset(width * 0.5f, height * 0.5f),
                    style = stroke
                )
                drawCircle(color, radius = width * 0.13f, center = Offset(width * 0.5f, height * 0.5f), style = stroke)
                repeat(8) { index ->
                    val angle = Math.toRadians(index * 45.0)
                    val innerX = width * 0.5f + kotlin.math.cos(angle).toFloat() * width * 0.37f
                    val innerY = height * 0.5f + kotlin.math.sin(angle).toFloat() * height * 0.37f
                    val outerX = width * 0.5f + kotlin.math.cos(angle).toFloat() * width * 0.48f
                    val outerY = height * 0.5f + kotlin.math.sin(angle).toFloat() * height * 0.48f
                    drawLine(color, Offset(innerX, innerY), Offset(outerX, outerY), strokeWidth = stroke.width, cap = StrokeCap.Round)
                }
            }
            AppDestination.Home -> Unit
        }
    }
}

@Preview(showBackground = true, widthDp = 240, heightDp = 500)
@Composable
private fun HomeScreenConnectedPreview() {
    HomeScreen(
        destinations = listOf(
            AppDestination.WriteTag,
            AppDestination.ValidateTag,
            AppDestination.SearchPalette,
            AppDestination.Settings
        ),
        isReaderConnected = true,
        onDestinationSelected = {}
    )
}

@Preview(showBackground = true, widthDp = 240, heightDp = 500)
@Composable
private fun HomeScreenDisconnectedPreview() {
    HomeScreen(
        destinations = listOf(
            AppDestination.WriteTag,
            AppDestination.ValidateTag,
            AppDestination.SearchPalette,
            AppDestination.Settings
        ),
        isReaderConnected = false,
        onDestinationSelected = {}
    )
}
