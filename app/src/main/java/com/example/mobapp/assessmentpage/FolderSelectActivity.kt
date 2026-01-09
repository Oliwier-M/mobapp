package com.example.mobapp.assessmentpage

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.mobapp.navigate.Navigate
import com.example.mobapp.ui.theme.MoBTheme


class FolderSelectActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MoBTheme {
                var selectedBodyPart by remember { mutableStateOf<String?>(null) }
                var selectedFolder by remember { mutableStateOf<String?>(null) }
                var showDialog by remember { mutableStateOf(false) }
                var entryName by remember { mutableStateOf("") }

                FolderSelectForm(
                    onBodyPartClick = { file, folder ->
                        selectedBodyPart = formatBodyPartName(file)
                        selectedFolder = folder
//                        entryName = ""
                        showDialog = true


                    }
                )

                if (showDialog && selectedBodyPart != null && selectedFolder != null){
                    CreateMoleField(
                        folder = selectedFolder.toString(),
                        bodyPart = selectedBodyPart.toString(),
                        entryName = entryName,
                        onEntryNameChange = { newName ->
                            entryName = newName // this entryName will be ised to save to firebase
                            Log.d("DEBUG", "entryName now: $entryName")
                        },
                        onConfirm = {
                            Log.i("FolderSelection", "Selected Folder: $selectedFolder, Body part:  $selectedBodyPart, Enty Name: $entryName")
                            //TODO: save entry to firebase, open assesmentactivity
                            showDialog = false
                            Navigate.navigateAssessment(this)
                        },
                        onDismiss = {
                            selectedBodyPart = null
                            selectedFolder = null
                            entryName = ""
                            showDialog = false
                        },
                    )
                }

            }
        }


    }
}


private fun formatBodyPartName(fileName: String): String {
    return fileName
        .removeSuffix(".png")
        .replace(Regex("([a-z])([A-Z])"), "$1 $2")
        .trim()
}