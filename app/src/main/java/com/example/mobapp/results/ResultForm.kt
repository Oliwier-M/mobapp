package com.example.mobapp.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import com.example.mobapp.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun ResultsPage(score: Float, risk: String, recommendation: String, resultCards: List<ResultCardData>) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Total Score: ${String.format("%.2f", score)}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Risk Level: $risk", fontSize = 18.sp, color = when(risk) {
                "High" -> Color.Red
                "Medium" -> Color.Yellow
                else -> Color.Green
            })
            Spacer(modifier = Modifier.height(8.dp))
            Text("Recommendation: $recommendation")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(resultCards) { card ->
                ResultCard(data = card)
            }
        }
    }
}

//
//object MockResultData {
//
//    val results = listOf(
//        // A - Asymmetry (single progress)
//        ResultCardData(
//            title = "Asymmetry (A)",
//            resultType = ResultType.SingleProgress(
//                value = 0.7f // mock value between 0 and 1
//            ),
//            riskThreshold = 0.5f,
//            onClick = { /* handle click */ }
//        ),
//
//        // B - Border (double progress: Regularity & Definition)
//        ResultCardData(
//            title = "Border (B)",
//            resultType = ResultType.DoubleProgress(
//                value1 = 0.6f, // Regularity
//                value2 = 0.8f  // Definition
//            ),
//            riskThreshold = 0.5f,
//            onClick = { /* handle click */ }
//        ),
//
//        // C - Color (image analysis)
//        ResultCardData(
//            title = "Color (C)",
//            resultType = ResultType.ColorAnalysis(
//                processedImage = ImageBitmap.imageResource(id = R.drawable.image_placeholder), // your jpg in drawable
//                colorCount = 4 // mock number of dominant colors
//            ),
//            riskThreshold = 0.5f,
//            onClick = { /* handle click */ }
//        ),
//
//        // D - Diameter (single progress)
//        ResultCardData(
//            title = "Diameter (D)",
//            resultType = ResultType.SingleProgress(
//                value = 0.3f
//            ),
//            riskThreshold = 0.5f,
//            onClick = { /* handle click */ }
//        ),
//
//        // E - Evolution (last vs current)
//        ResultCardData(
//            title = "Evolution (E)",
//            resultType = ResultType.Evolution(
//                lastScore = 0.4f,
//                currentScore = 0.6f
//            ),
//            riskThreshold = 0.5f,
//            onClick = { /* handle click */ }
//        )
//    )
//}
//
//
////
////@Composable
////fun ResultForm (cards: List<ResultCardData>) {
////
////    val sortedCards = cards.sortedBy { it.title }
////
////    LazyColumn(
////        modifier = Modifier.fillMaxSize(),
////        verticalArrangement = Arrangement.spacedBy(16.dp),
////        contentPadding = PaddingValues(vertical = 16.dp),
////        horizontalAlignment = Alignment.CenterHorizontally
////    ) {
////        items(sortedCards) { card ->
////            ResultCard(
////                data = card,
////                onClick = if (card.clickable) {
////                    { /* handle click */ }
////                } else null
////            )
////        }
////    }
////}