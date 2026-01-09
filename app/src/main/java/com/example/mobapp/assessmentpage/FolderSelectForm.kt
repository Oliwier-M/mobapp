package com.example.mobapp.assessmentpage

import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import android.util.Log
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mobapp.navtopbar.NavTopBar
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration


@Composable
fun FolderSelectForm(
    onBodyPartClick: (name: String, folder: String) -> Unit,
){
    val context = LocalContext.current
    var isFront by remember { mutableStateOf(true) }
    val highlightColor = Color(0xFFFFA500) // hex for orange
    var selectedFile by remember { mutableStateOf<String?>(null) }

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val buttonWidth = screenWidth * 0.4f
    val bodyWidth = screenWidth * 0.5f

    val bodyPartFiles by remember {
        mutableStateOf(context.assets.list("bodyparts")?.filter { it.endsWith(".png") } ?: emptyList())
    }


    val png = "Head.png"
    val firstBitmap = remember(png) {
        context.assets.open("bodyparts/$png").use { stream ->
            BitmapFactory.decodeStream(stream)
        }
    }

    val aspectRatio = firstBitmap.width.toFloat() / firstBitmap.height.toFloat()

    NavTopBar(
        onBackClick = {/* TODO */},
        onProfileClick = {/* TODO */},
        onLoginClick = {/* TODO */}
    ) { innerPadding ->
        Column( modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.tertiary),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(60.dp)
                    .pointerInput(bodyPartFiles) {
                        detectTapGestures { offset ->
                            val clickedFile = bodyPartFiles.reversed().firstOrNull { file ->
                                val bitmap = context.assets.open("bodyparts/$file").use { stream ->
                                    BitmapFactory.decodeStream(stream)
                                }
                                val x = (offset.x * bitmap.width / size.width).toInt()
                                val y = (offset.y * bitmap.height / size.height).toInt()
                                x in 0 until bitmap.width && y in 0 until bitmap.height &&
                                        AndroidColor.alpha(bitmap.getPixel(x, y)) != 0
                            }
                            clickedFile?.let { file ->
                                val folder = if (isFront) "Front" else "Back"
                                selectedFile = file
                                onBodyPartClick(file, folder)
                                Log.i("BODYPART", "Selected $file $folder")
                            }
                        }
                    },
                contentAlignment = Alignment.TopCenter
            ) {
                bodyPartFiles.forEach { file ->
                    val bitmap = remember(file) {
                        context.assets.open("bodyparts/$file").use { stream ->
                            BitmapFactory.decodeStream(stream)
                        }
                    }

                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = file,
                        modifier = Modifier
                            .width(bodyWidth)
                            .aspectRatio(aspectRatio),
                        contentScale = ContentScale.Fit,
                        colorFilter = if (file == selectedFile) {
                            ColorFilter.tint(highlightColor.copy(alpha = 0.4f), BlendMode.SrcAtop)
                        } else null
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Left",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onTertiary
                    )

                    Text(
                        text = "Right",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                }
            }

            Button(
                onClick = { isFront = !isFront},
                modifier = Modifier
                    .width(buttonWidth)
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 30.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                val buttonText = if (isFront) "Front" else "Back"
                Text(
                    text = buttonText,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.tertiary
                    )
            }

        }
    }
}



