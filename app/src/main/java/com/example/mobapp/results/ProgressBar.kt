package com.example.mobapp.results

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ResultProgressBar(
    value: Float,
    min: Float,
    max: Float,
    threshold: Float,
    modifier: Modifier = Modifier
) {
    val progress = ((value - min) / (max - min)).coerceIn(0f, 1f)

    val barColor = when {
        value < threshold * 0.7f -> Color(0xFF4CAF50) // green
        value < threshold -> Color(0xFFFFC107) // amber
        else -> Color(0xFFF44336) // red
    }

    Box(
        modifier = modifier
            .height(20.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.LightGray)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .background(barColor)
        )

        Text(
            text = String.format("%.2f", value),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
        )
    }
}
