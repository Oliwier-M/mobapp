package com.example.mobapp.imageaccept

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun DiameterField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.isEmpty()) {
                onValueChange(input)
                return@OutlinedTextField
            }

            val regex = Regex("^\\d*(\\.\\d{0,2})?$")
            if (!regex.matches(input)) return@OutlinedTextField

            val number = input.toFloatOrNull()
            if (number != null && number > 30f) return@OutlinedTextField

            onValueChange(input)
        },
        label = { Text("Lesion size") },
        suffix = { Text("mm") },
        singleLine = true,
        modifier = modifier,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        )
    )
}