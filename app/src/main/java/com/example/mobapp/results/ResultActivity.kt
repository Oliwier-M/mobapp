package com.example.mobapp.results

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.mobapp.ui.theme.MoBTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ResultActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.i("ResultActivity", "Starting ResultActivity...")

        val side = requireNotNull(intent.getStringExtra("side")) {
            "ResultActivity requires 'side' extra"
        }

        val bodyPart = requireNotNull(intent.getStringExtra("body_part")) {
            "ResultActivity requires 'body_part' extra"
        }

        val moleName = requireNotNull(intent.getStringExtra("mole_name")) {
            "ResultActivity requires 'mole_name' extra"
        }

        val imageUri = requireNotNull(intent.getParcelableExtra<Uri>("image_uri")) {
            "ResultActivity requires 'image_uri' extra"
        }

        val diameter = requireNotNull(intent.getFloatExtra("diameter", 0f)) {
            "ResultActivity requires 'diameter' extra"
        }

        val asymmetry = requireNotNull(intent.getFloatExtra("asymmetry", 0f)) {
            "ResultActivity requires 'asymmetry' extra"
        }

        val vertexCount = requireNotNull(intent.getIntExtra("vertex_count", 0)) {
            "ResultActivity requires 'vertex_count' extra"
        }

        val avgGradient = requireNotNull(intent.getFloatExtra("avg_gradient", 0f)) {
            "ResultActivity requires 'avg_gradient' extra"
        }

        val colorCount = requireNotNull(intent.getIntExtra("color_count", 0)) {
            "ResultActivity requires 'color_count' extra"
        }

        val segmentedUri = requireNotNull(intent.getParcelableExtra<Uri>("segmented_image_uri")) {
            "ResultActivity requires 'segmented_image_uri' extra"
        }

        val imageUtils = ImageUtils()

        val imageBase64 = imageUtils.convertImageUriToBase64(this, imageUri)
        val colorAnalysisBase64 = imageUtils.convertImageUriToBase64(this, segmentedUri)

        val dateFormat = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())
        val dateStr = dateFormat.format(Date())

        val user = FirebaseAuth.getInstance().currentUser
        val isLoggedIn = user != null

        val db = FirebaseFirestore.getInstance()

        CoroutineScope(Dispatchers.IO).launch {
            val score = calculateScore(
                asymmetry.toDouble(),
                vertexCount,
                avgGradient.toDouble(),
                colorCount,
                diameter,
                evolutionDiff = 0f
            )

            val (risk, recommendation) = riskLevel(score)


            val resultCards = generateResultCards(
                asymmetry.toDouble(),
                vertexCount,
                avgGradient.toDouble(),
                colorCount,
                colorAnalysisBase64 ?: "",
                diameter,
                lastScore = 0f,
                currentScore = score.toFloat()
            )

            if(isLoggedIn){
                // userId - side - bodypart - mole - date - image, score, results, coloranalysisimage
                val uid = FirebaseAuth.getInstance().currentUser!!.uid
                val resultDocRef  = db.collection("users").document(uid)
                    .collection("sides").document(side)
                    .collection("body_parts").document(bodyPart)
                    .collection("moles").document(moleName)
                    .collection("dates").document(dateStr)
                    .collection("results").document()

                val resultData = mapOf(
                    "imageUri" to imageBase64,
                    "score" to score,
                    "asymmetry" to asymmetry,
                    "borderVertexCount" to vertexCount,
                    "borderAvgGradient" to avgGradient,
                    "colorCount" to colorCount,
                    "colorImage" to colorAnalysisBase64,
                    "diameter" to diameter,
                )

                resultDocRef.set(resultData)
                    .addOnSuccessListener { Log.d("Firestore", "Result saved successfully") }
                    .addOnFailureListener { e -> Log.e("Firestore", "Error saving result", e) }

            }

            launch(Dispatchers.Main) {
                setContent {
                    MoBTheme {
                        ResultsPage(score.toFloat(), risk, recommendation, resultCards)
                    }
                }
            }
        }

    }

    fun calculateScore(
        circularity: Double,
        vertexCount: Int,
        avgGradient: Double,
        colorCount: Int,
        diameter: Float,
        evolutionDiff: Float
    ): Int {
        var score = 0

        // circularity threshold 0.9 is low risk, lower means more asymmetrical
        if (circularity < 0.9) {
            score += ((0.9 - circularity) / 0.9 * 2).toInt()  // scale 0-2
        }

        // Border: thresholds
        if (vertexCount > 12) score += 1       // too many vertices - irregular
        if (avgGradient < 50) score += 1       // gradient low - fuzzy border

        // More than 1 color increases score
        if (colorCount > 1) score += colorCount - 1

        // >=6 mm adds 1, scale up for bigger
        if (diameter >= 6f) score += ((diameter - 5f) / 2f).toInt().coerceAtMost(3)

        // Evolution
        if (evolutionDiff > 0.1f) score += 5  // evolving

        return score
    }

    fun riskLevel(score: Int): Pair<String, String> {
        return when {
            score <= 2 -> "Low" to "Monitor your mole"
            score <= 5 -> "Medium" to "Visit a dermatologist if unsure"
            else -> "High" to "Visit a dermatologist ASAP"
        }
    }


    fun generateResultCards(
        circularity: Double,
        vertexCount: Int,
        avgGradient: Double,
        colorCount: Int,
        colorImageBase64: String,
        diameter: Float,
        lastScore: Float,
        currentScore: Float
    ): List<ResultCardData> {

        return listOf(
            ResultCardData(
                title = "Asymmetry",
                resultType = ResultType.Asymmetry(circularity.toFloat()),
                riskThreshold = 0.9f
            ),
            ResultCardData(
                title = "Border",
                resultType = ResultType.Border(vertexCount.toFloat() / 20f, avgGradient.toFloat() / 100f),
                riskThreshold = 0.5f
            ),
            ResultCardData(
                title = "Color Variation",
                resultType = ResultType.Color(colorImageBase64, colorCount)
            ),
            ResultCardData(
                title = "Diameter",
                resultType = ResultType.Diameter(diameter)
            ),
            ResultCardData(
                title = "Evolution",
                resultType = ResultType.Evolution(lastScore, currentScore)
            )
        )
    }

}


