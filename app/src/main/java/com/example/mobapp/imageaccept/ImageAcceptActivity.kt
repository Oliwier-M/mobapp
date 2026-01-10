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

        val imageUri: Uri? = intent.getParcelableExtra("image_uri")


        setContent {
            MoBTheme {
                ImageAcceptForm(
                    tutorialEnabled = true,
                    imageUri = imageUri,
                    onRetryClick = { Navigate.navigateAssessment(this) },
                    onProceedClick = {diameterValue: Float ->
                        if (imageUri != null) {
                            val intent = Intent(this, AnalysisActivity::class.java).apply {
                                putExtra("imageUri", imageUri)
                                putExtra("diameter", diameterValue)
                            }
                            startActivity(intent)
                        }
                    }
                )
            }
        }
    }

}

