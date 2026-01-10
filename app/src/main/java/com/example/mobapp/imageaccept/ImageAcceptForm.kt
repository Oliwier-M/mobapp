package com.example.mobapp.imageaccept

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.rememberImagePainter
import com.example.mobapp.navtopbar.NavTopBar
import com.example.mobapp.R


@Composable
fun ImageAcceptForm(
    tutorialEnabled: Boolean = true,
    imageUri: Uri? = null,
    onRetryClick: () -> Unit,
    onProceedClick: () -> Unit
){
//    var tutorialEnabled by rememberSaveable() { mutableStateOf(true) }
//    var tutorialStep by rememberSaveable { mutableStateOf(0) }
//
//    //TODO: adjust tutorial steps
//    val tutorialText = listOf(
//        "This is the assessment screen.",
//        "Use the camera to take a photo.",
//        "Or select a photo from your gallery."
//    )

    val sizeInput = rememberSaveable { mutableStateOf("") }

    val sizeValue = sizeInput.value.toFloatOrNull()
    val isSizeValid = sizeValue != null && sizeValue in 0.1f..50f


    val placeholderPainter = rememberImagePainter(
        data = imageUri ?: R.drawable.image_placeholder,
        builder = {
            crossfade(true)
        }
    )

    NavTopBar(
        onBackClick = {/* TODO */},
        onProfileClick = {/* TODO */},
        onLoginClick = {/* TODO */}
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.tertiary),
                        start = Offset(1800f, 1800f),
                        end = Offset(1800f, 0f)
                    )

                ),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                imageUri?.let {
                    Image(
                        painter = placeholderPainter,
                        contentDescription = "Selected Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(20.dp))
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Enter lesion diameter (0.1 – 50 mm)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 4.dp)
            )

            DiameterField(
                value = sizeInput.value,
                onValueChange = { sizeInput.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp)
            )


            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Button(
                    onClick = {onRetryClick()},
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(3f/ 1f)
                ) {
                    Text(
                        text = "Retry",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                Button(
                    onClick = {
                        val diameterValue = sizeInput.value.toFloatOrNull()
                        if (diameterValue != null) {
                            onProceedClick(diameterValue)
                        }
                    },
                    enabled = isSizeValid,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(3f/ 1f)
                ) {
                    Text(
                        text = "Proceed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

            }
        }
    }
}
