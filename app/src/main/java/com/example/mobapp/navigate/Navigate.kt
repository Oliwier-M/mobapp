package com.example.mobapp.navigate

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.mobapp.assessmentpage.AddPhotoActivity
import com.example.mobapp.assessmentpage.FolderSelectActivity

object Navigate {
    fun navigateAssessment(context: Context) {
        Log.d("Navigation", "Navigating to AssessmentActivity")
        val intent = Intent(context, AddPhotoActivity::class.java)
        if (context !is Activity) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun navigateFolderSelect(context: Context) {
        Log.d("Navigation", "Navigating to FolderSelectActivity")
        val intent = Intent(context, FolderSelectActivity::class.java)
        if (context !is Activity) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

}