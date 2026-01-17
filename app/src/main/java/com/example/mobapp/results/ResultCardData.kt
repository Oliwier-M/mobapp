package com.example.mobapp.results

sealed class ResultType {
    data class Asymmetry(val value: Float, val min: Float = 0f, val max: Float = 1f) : ResultType()
    data class Border(val value1: Float, val value2: Float, val min: Float = 0f, val max: Float = 1f) : ResultType()
    data class Color(val base64Image: String, val colorCount: Int) : ResultType()
    data class Diameter(val value: Float) : ResultType()
    data class Evolution(val lastScore: Float, val currentScore: Float) : ResultType()
}

data class ResultCardData(
    val title: String,
    val resultType: ResultType,
    val riskThreshold: Float? = null,
    val onClick: (() -> Unit)? = null
)
