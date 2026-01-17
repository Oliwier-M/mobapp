package com.example.mobapp.results

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

@Composable
fun DiameterProgressBar(
    value: Float,
    threshold: Float = 6f,
    modifier: Modifier = Modifier
) {
    // Determine the max for the progress bar
    val maxValue = max(value, threshold)

    // Progress ratio
    val progressRatio = (value / maxValue).coerceIn(0f, 1f)

    // Threshold ratio (where 6 marker is)
    val thresholdRatio = (threshold / maxValue).coerceIn(0f, 1f)

    // Bar color based on value
    val barColor = when {
        value < threshold * 0.7f -> Color(0xFF4CAF50)
        value < threshold -> Color(0xFFFFC107)
        else -> Color(0xFFF44336)
    }

    Column(modifier = modifier.padding(vertical = 8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
        ) {
            // Background bar
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.LightGray, RoundedCornerShape(12.dp))
            )

            // Filled progress
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progressRatio)
                    .background(barColor, RoundedCornerShape(12.dp))
            )

            // Threshold marker at 6
            Canvas(modifier = Modifier.fillMaxSize()) {
                val x = size.width * thresholdRatio
                drawLine(
                    color = Color.Black,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 3f
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Numbers below the bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("1", fontSize = 12.sp)
            Text(threshold.toInt().toString(), fontSize = 12.sp)
            if (value > threshold) {
                Text(value.toInt().toString(), fontSize = 12.sp)
            }
        }
    }
}
