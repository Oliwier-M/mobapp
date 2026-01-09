package com.example.mobapp.assessmentpage

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun CreateMoleField(
    folder: String, // front/back
    bodyPart: String,
    entryName: String,
    onEntryNameChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add entry for $folder, $bodyPart") },
        text = {
            OutlinedTextField(
                value = entryName,
                onValueChange = onEntryNameChange,
                label = { Text("Entry name") },
                placeholder = { Text("Mole 1") }
            )
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
