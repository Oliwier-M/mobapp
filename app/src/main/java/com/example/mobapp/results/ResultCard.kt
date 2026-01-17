package com.example.mobapp.results

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun ResultCard(data: ResultCardData) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(enabled = data.onClick != null) { data.onClick?.invoke() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = data.title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (val type = data.resultType) {

                is ResultType.Asymmetry -> {
                    Text(text = "${(type.value * 100).toInt()}%")
                    ResultProgressBar(
                        value = type.value,
                        min = type.min,
                        max = type.max,
                        threshold = data.riskThreshold ?: 0.7f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is ResultType.Border -> {
                    Text(text = "Regularity: ${(type.value1 * 100).toInt()}%")
                    ResultProgressBar(
                        value = type.value1,
                        min = type.min,
                        max = type.max,
                        threshold = data.riskThreshold ?: 0.7f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Definition: ${(type.value2 * 100).toInt()}%")
                    ResultProgressBar(
                        value = type.value2,
                        min = type.min,
                        max = type.max,
                        threshold = data.riskThreshold ?: 0.7f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is ResultType.Color -> {
                    Text(text = "Colors found: ${type.colorCount}")
                    Spacer(modifier = Modifier.height(8.dp))

                    val bitmap: ImageBitmap? = remember(type.base64Image) {
                        try {
                            val decodedBytes = android.util.Base64.decode(type.base64Image, android.util.Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)?.asImageBitmap()
                        } catch (e: Exception) {
                            null
                        }
                    }

                    bitmap?.let {
                        Image(
                            bitmap = it,
                            contentDescription = "Processed mole",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                is ResultType.Diameter -> {
                    Text(text = "Diameter: ${type.value} mm")
                    DiameterProgressBar(
                        value = type.value,
                        threshold = 6f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }



                is ResultType.Evolution -> {
                    Text(text = "Previous Score: ${(type.lastScore).toInt()}")
                    ResultProgressBar(
                        value = type.lastScore.coerceIn(0f, 1f),
                        min = 0f,
                        max = 1f,
                        threshold = 0.7f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Current Score: ${(type.currentScore).toInt()}")
                    ResultProgressBar(
                        value = type.currentScore.coerceIn(0f, 1f),
                        min = 0f,
                        max = 1f,
                        threshold = 0.7f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val evolutionText =
                        if (kotlin.math.abs(type.currentScore - type.lastScore) < 0.1f) "Not Evolving" else "Evolving"
                    Text(text = evolutionText, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
