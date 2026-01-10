package com.example.mobapp.results

data class ResultCardData(
    val title: String,
    val location: String,
    val content: ResultContent,
    val clickable: Boolean = false
)
