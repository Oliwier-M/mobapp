package com.example.mobapp.results

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle


@Composable
fun ResultCard(
    data: ResultCardData,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val clickModifier =
        if (data.clickable && onClick != null)
            Modifier.clickable { onClick() }
        else Modifier

    Card(
        modifier = modifier
            .then(clickModifier)
            .fillMaxWidth(0.9f),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                            fontWeight = FontWeight.SemiBold
                        )
                    ) {
                        append(data.title.first().uppercase())
                    }

                    withStyle(
                        style = SpanStyle(
                            fontSize = MaterialTheme.typography.titleMedium.fontSize
                        )
                    ) {
                        append(data.title.drop(1))
                    }
                }
            )


            Text(
                text = data.location,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            when (val content = data.content) {

                is ResultContent.Progress -> {
                    ResultProgressBar(
                        value = content.value,
                        min = content.min,
                        max = content.max,
                        threshold = content.threshold,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is ResultContent.Image -> {
                    Image(
                        painter = rememberAsyncImagePainter(content.imageUri),
                        contentDescription = "${data.title} image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Fit
                    )

                    Text(
                        text = "Value: ${content.value}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}
