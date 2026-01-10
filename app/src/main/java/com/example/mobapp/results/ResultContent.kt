package com.example.mobapp.results

import android.net.Uri

sealed class ResultContent {
    data class Progress(
        val value: Float,
        val min: Float,
        val max: Float,
        val threshold: Float
    ) : ResultContent()

    data class Image(
        val value: Int,
        val imageUri: Uri
    ) : ResultContent()
}

