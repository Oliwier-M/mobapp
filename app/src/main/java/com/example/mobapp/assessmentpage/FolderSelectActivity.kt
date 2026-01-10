package com.example.mobapp.assessmentpage

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.mobapp.ui.theme.MoBTheme


class FolderSelectActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MoBTheme {
                var selectedBodyPart by remember { mutableStateOf<String?>(null) }
                var selectedSide by remember { mutableStateOf<String?>(null) }
                var showDialog by remember { mutableStateOf(false) }
                var entryName by remember { mutableStateOf("") }

                FolderSelectForm(
                    onBodyPartClick = { file, folder ->
                        selectedBodyPart = formatBodyPartName(file)
                        selectedSide = folder
//                        entryName = ""
                        showDialog = true


                    }
                )

                if (showDialog && selectedBodyPart != null && selectedSide != null){
                    CreateMoleField(
                        side = selectedSide.toString(),
                        bodyPart = selectedBodyPart.toString(),
                        entryName = entryName,
                        onEntryNameChange = { newName ->
                            entryName = newName // this entryName will be ised to save to firebase
                            Log.d("DEBUG", "entryName now: $entryName")
                        },
                        onConfirm = {
                            Log.i("FolderSelection", "Selected Folder: $selectedSide, Body part:  $selectedBodyPart, Enty Name: $entryName")
                            //TODO:
                            showDialog = false
                            navigateAssessment(this, selectedSide.toString(), selectedBodyPart.toString())
                        },
                        onDismiss = {
                            selectedBodyPart = null
                            selectedSide = null
                            entryName = ""
                            showDialog = false
                        },
                    )
                }

            }
        }


    }
}

private fun navigateAssessment(context: Context, side: String, body: String) {
    Log.d("Navigation", "Navigating to AssessmentActivity")
    val intent = Intent(context, AssessmentActivity::class.java)
    intent.putExtra("side", side)
    intent.putExtra("body_part", body)
    if (context !is Activity) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

private fun formatBodyPartName(fileName: String): String {
    return fileName
        .removeSuffix(".png")
        .replace(Regex("([a-z])([A-Z])"), "$1 $2")
        .trim()
}