package com.example.mobapp.analysis

data class AnalysisResult(
    val asymmetry: Float = 0f,
    val border: Float = 0f,
    val color: Int = 0,
    val diameter: Float = 0f,
    val evolving: Boolean = false,
    val riskScore: Float = 0f
)
