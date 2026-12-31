package com.ikea.rfid.view.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ikea.rfid.R

@Composable
fun ScreenHeader(titleRes: Int, onBack: () -> Unit) {
    val backDescription = stringResource(R.string.back_to_home)
    val iconColor = colorResource(R.color.ikeaWhite)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(R.color.ikeaBlue))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.semantics { contentDescription = backDescription }
        ) {
            Canvas(modifier = Modifier.size(24.dp)) {
                val stroke = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                val tip = Offset(size.width * 0.2f, size.height * 0.5f)
                drawLine(
                    color = iconColor,
                    start = tip,
                    end = Offset(size.width * 0.8f, size.height * 0.5f),
                    strokeWidth = stroke.width,
                    cap = stroke.cap
                )
                drawLine(
                    color = iconColor,
                    start = tip,
                    end = Offset(size.width * 0.48f, size.height * 0.2f),
                    strokeWidth = stroke.width,
                    cap = stroke.cap
                )
                drawLine(
                    color = iconColor,
                    start = tip,
                    end = Offset(size.width * 0.48f, size.height * 0.8f),
                    strokeWidth = stroke.width,
                    cap = stroke.cap
                )
            }
        }

        Text(
            text = stringResource(titleRes),
            color = colorResource(R.color.ikeaWhite),
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ScreenHeaderPreview() {
    ScreenHeader(titleRes = R.string.settings, onBack = {})
}
