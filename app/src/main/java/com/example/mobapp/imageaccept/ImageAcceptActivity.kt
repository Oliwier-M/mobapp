package com.example.mobapp.imageaccept

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.mobapp.assessmentpage.AssessmentActivity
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
                    onProceedClick = {

                    }
                )
            }
        }
    }

}

