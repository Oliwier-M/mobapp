package com.example.mobapp.imageaccept

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.mobapp.analysis.AnalysisActivity
import com.example.mobapp.assessmentpage.AddPhotoActivity
import com.example.mobapp.navigate.Navigate
import com.example.mobapp.ui.theme.MoBTheme

class ImageAcceptActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        val side = requireNotNull(intent.getStringExtra("side")) {
            "ImageAcceptActivity requires 'side' extra"
        }

        val bodyPart = requireNotNull(intent.getStringExtra("body_part")) {
            "ImageAcceptActivity requires 'body_part' extra"
        }

        val moleName = requireNotNull(intent.getStringExtra("mole_name")) {
            "ImageAcceptActivity requires 'mole_name' extra"
        }

        val imageUri = requireNotNull(intent.getParcelableExtra<Uri>("image_uri")) {
            "ImageAcceptActivity requires 'image_uri' extra"
        }

        setContent {
            MoBTheme {
                ImageAcceptForm(
                    tutorialEnabled = true,
                    imageUri = imageUri,
                    onRetryClick = { Navigate.navigateAddPhoto(this, side, bodyPart, moleName) },
                    onProceedClick = {diameterValue: Float ->
                        val intent = Intent(this, AnalysisActivity::class.java).apply {
                            putExtra("side", side)
                            putExtra("body_part", bodyPart)
                            putExtra("mole_name", moleName)
                            putExtra("image_uri", imageUri)
                            putExtra("diameter", diameterValue)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        startActivity(intent)
                    }
                )
            }
        }
    }

}
