//package com.example.mobapp.analysis
//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import com.example.mobapp.ui.theme.MoBTheme
//import android.content.Intent
//import android.net.Uri
//import androidx.compose.runtime.*
//import androidx.lifecycle.lifecycleScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.withContext
//
//class AnalysisActivity : ComponentActivity() {
//    private var haveResults by mutableStateOf(false)
//    private var analysisResult: AnalysisResult? = null
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        val imageUri = intent.getParcelableExtra<Uri>("imageUri")
//        val diameter = intent.getFloatExtra("diameter", 0f)
//
//        if (imageUri != null) {
//            lifecycleScope.launch(Dispatchers.Default) {
//                val bitmap = uriToBitmap(this@AnalysisActivity, imageUri)
//                saveBitmapToGallery(this@AnalysisActivity, bitmap, "original")
//
//                val mat = bitmapToMat(bitmap)
//
//                val preAB = preprocessAB(mat)
//                saveBitmapToGallery(this@AnalysisActivity, matToBitmap(preAB.processedMat), "preAB")
//
//                val preC = preprocessC(mat, preAB.binary)
//                saveBitmapToGallery(this@AnalysisActivity, matToBitmap(preC.processedMat), "preC")
//
//                val asymmetry = calculateAsymmetry(preAB.contours)
//                val (vertexCount, borderSharpness) = calculateBorder(preAB.contours)
//                val colorVariation = calculateColorVariation(preC.processedMat, preAB.binary)
//
//                analysisResult = AnalysisResult(
//                    asymmetry = asymmetry,
//                    borderVertices = vertexCount,
//                    borderSharpness = borderSharpness,
//                    colorVariation = colorVariation,
//                    diameter = diameter,
//                    evolving = false,
//                    riskScore = listOf(asymmetry, vertexCount.toFloat(), colorVariation.toFloat(), diameter)
//                        .count { it > 0 } / 4f * 100
//                )
//
//                withContext(Dispatchers.Main) {
//                    haveResults = true
//                }
//            }
//        }
//
//        setContent {
//            MoBTheme {
//                if (!haveResults) {
//                    LoadingScreen()
//                } else {
//                    analysisResult?.let { result ->
//                        startActivity(Intent(this, ResultsActivity::class.java).apply {
//                            putExtra("asymmetry", result.asymmetry)
//                            putExtra("borderVertices", result.borderVertices)
//                            putExtra("borderSharpness", result.borderSharpness)
//                            putExtra("colorVariation", result.colorVariation)
//                            putExtra("diameter", result.diameter)
//                            putExtra("evolving", result.evolving)
//                            putExtra("riskScore", result.riskScore)
//                        })
//                        finish()
//                    }
//                }
//            }
//        }
//    }
//}
