package com.example.mobapp.analysis

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.example.mobapp.results.ResultActivity
import com.example.mobapp.ui.theme.MoBTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Scalar
import org.opencv.imgproc.Imgproc
import org.opencv.core.Size
import org.opencv.core.TermCriteria
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class AnalysisActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MoBTheme {
                LoadingScreen()
            }
        }

        if (!OpenCVLoader.initDebug()) {
            Log.e("OpenCV", "Unable to load OpenCV!");
        } else {
            Log.d("OpenCV", "OpenCV loaded successfully!");
        }

        val side = intent.getStringExtra("side") ?: run {
            finish()
            return
        }
        val bodyPart = intent.getStringExtra("body_part") ?: run {
            finish()
            return
        }
        val moleName = intent.getStringExtra("mole_name") ?: run {
            finish()
            return
        }

        val imageUri: Uri = intent.getParcelableExtra("image_uri") ?: run {
            finish()
            return
        }

        val diameter: Float = intent.getFloatExtra("diameter", 0f)

        Log.d("AnalysisActivity", "Intent extras: side=$side, bodyPart=$bodyPart, moleName=$moleName, imageUri=$imageUri, diameter=$diameter")

        var circularity = 0.0
        var vertexCount = 0
        var avgGradient = 0.0
        var colorCount = 0

        lifecycleScope.launch(Dispatchers.Default) {
            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, imageUri)
            val mat = Mat()
            Utils.bitmapToMat(bitmap, mat)

            val (contour, gray)  = preprocess(mat)

            // contour visualisation
            val overlayMat = mat.clone()
            Imgproc.drawContours(overlayMat, listOf(contour), -1, Scalar(255.0, 0.0, 0.0), 2)
            saveMatToGallery(this@AnalysisActivity, overlayMat, "contour")

            val mask = Mat.zeros(mat.size(), CvType.CV_8UC1)
            Imgproc.drawContours(mask, listOf(contour), -1, Scalar(255.0), -1)

            val maskedMat = Mat()
            mat.copyTo(maskedMat, mask)

            // mask visualisation
            saveMatToGallery(this@AnalysisActivity, maskedMat, "maskedMat")


            // ASYMMETRY
            val area = Imgproc.contourArea(contour)

            // MatOfPoint to MatOfPoint2f for arcLength
            val contour2f = MatOfPoint2f(*contour?.toArray())
            val perimeter = Imgproc.arcLength(contour2f, true)

            val circularity = 4 * Math.PI * area / (perimeter * perimeter)

            // asymmetry is the opposite of circularity so the value is swapped, the higher it is the less symmetrical
            val asymmetry = 1.0 - circularity


            // BORDER
            // vertex count
            val epsilon = 0.008 * perimeter
            val approxContour = MatOfPoint2f()
            Imgproc.approxPolyDP(contour2f, approxContour, epsilon, true)

            val vertexCount = approxContour.toArray().size // lower the better


            //visualisation
            val overlay = mat.clone()
            // original
            Imgproc.drawContours(overlay, listOf(contour), -1, Scalar(255.0, 0.0, 0.0), 2)
            // simplified
            Imgproc.drawContours(overlay, listOf(MatOfPoint(*approxContour.toArray())), -1, Scalar(0.0, 255.0, 0.0), 2)

            saveMatToGallery(this@AnalysisActivity, overlay, "simplifiedContour")


            // definition
            val gradX = Mat()
            val gradY = Mat()
            Imgproc.Sobel(gray, gradX, CvType.CV_64F, 1, 0)
            Imgproc.Sobel(gray, gradY, CvType.CV_64F, 0, 1)

            var gradientSum = 0.0
            for (pt in contour?.toArray()!!) {
                val x = pt.x.toInt().coerceIn(0, gradX.cols() - 1)
                val y = pt.y.toInt().coerceIn(0, gradX.rows() - 1)
                val gx = gradX.get(y, x)[0]
                val gy = gradY.get(y, x)[0]
                gradientSum += Math.sqrt(gx * gx + gy * gy)
            }

            val avgGradient = gradientSum / contour.toArray().size // higher the better


            // COLOR
            val segmentedMat = segmentColors(mat, contour)
//            val colorCount = countColors(segmentedMat, approxContour) // 1 ideal
//
//            val segmentedBitmap = Bitmap.createBitmap(segmentedMat.cols(), segmentedMat.rows(), Bitmap.Config.ARGB_8888)
//            Imgproc.cvtColor(segmentedMat, segmentedMat, Imgproc.COLOR_BGR2RGB)
//            Utils.matToBitmap(segmentedMat, segmentedBitmap)

            val (colorCount, segmentedbitmap) = countAndCleanColors(segmentedMat, approxContour)
            val segmentedUri = saveColorBitmapTemporarily(this@AnalysisActivity, segmentedbitmap)

//            saveMatToGallery(this@AnalysisActivity, segmentedMat, "segmentedColors")

            withContext(Dispatchers.Main) {
                startActivity(
                    Intent(this@AnalysisActivity, ResultActivity::class.java).apply {
                        putExtra("side", side)
                        putExtra("body_part", bodyPart)
                        putExtra("mole_name", moleName)
                        putExtra("image_uri", imageUri)
                        putExtra("asymmetry", asymmetry.toFloat())
                        putExtra("vertex_count", vertexCount)
                        putExtra("avg_gradient", avgGradient.toFloat())
                        putExtra("color_count", colorCount)
                        putExtra("diameter", diameter)
                        putExtra("segmented_image_uri", segmentedUri)
                    }
                )
                finish()
            }
        }

    }

    fun saveColorBitmapTemporarily(context: Context, bitmap: Bitmap): Uri {
        val file = File(context.cacheDir, "color_analysis.png")
        FileOutputStream(file).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        return file.toUri()
    }

    fun saveMatToGallery(context: Context, mat: Mat, namePrefix: String = "masked_mole"): Uri? {
        val bitmap = Bitmap.createBitmap(mat.cols(), mat.rows(), Bitmap.Config.ARGB_8888)
        Imgproc.cvtColor(mat, mat, if (mat.channels() == 4) Imgproc.COLOR_BGRA2RGBA else Imgproc.COLOR_BGR2RGB)
        Utils.matToBitmap(mat, bitmap)
        val path = MediaStore.Images.Media.insertImage(
            context.contentResolver, bitmap,
            "${namePrefix}_${System.currentTimeMillis()}", null
        )
        return path?.let { Uri.parse(it) }
    }


//    fun segmentColors(src: Mat, contour: MatOfPoint): Mat {
//        val hsv = Mat()
//        Imgproc.cvtColor(src, hsv, Imgproc.COLOR_BGR2HSV)
//
//        // 3️⃣ Create mask from contour (after filtering)
//        val mask = Mat.zeros(src.size(), CvType.CV_8UC1)
//        Imgproc.drawContours(mask, listOf(contour), -1, Scalar(255.0), -1) // filled contour
//
//        // 4️⃣ Apply mask to mean-shifted image
//        val maskedResult = Mat()
//        hsv.copyTo(maskedResult, mask)
//
//
//
//
//
//    }

    fun segmentColors(src: Mat, contour: MatOfPoint): Mat {
        // 1️⃣ Ensure src is 8-bit 3-channel BGR
        val srcBGR = Mat()
        if (src.type() != CvType.CV_8UC3) {
            src.convertTo(srcBGR, CvType.CV_8UC3)
        } else {
            src.copyTo(srcBGR)
        }

        // If src came from a bitmap (ARGB), convert to BGR
        if (srcBGR.channels() == 4) {
            Imgproc.cvtColor(srcBGR, srcBGR, Imgproc.COLOR_RGBA2BGR)
        }

        val blurred = Mat()
        Imgproc.GaussianBlur(srcBGR, blurred, Size(65.0, 65.0), 0.0)

        // 2️⃣ Mean-shift filtering (edge-preserving segmentation)
        val meanShifted = Mat()
        Imgproc.pyrMeanShiftFiltering(srcBGR, meanShifted, 20.0, 20.0)

        // 3️⃣ Create mask from contour (after filtering)
        val mask = Mat.zeros(src.size(), CvType.CV_8UC1)
        Imgproc.drawContours(mask, listOf(contour), -1, Scalar(255.0), -1) // filled contour

        // 4️⃣ Apply mask to mean-shifted image
        val maskedResult = Mat()
        meanShifted.copyTo(maskedResult, mask)

        // 5️⃣ Snap colors to nearest multiple of 32 to flatten
        for (row in 0 until maskedResult.rows()) {
            for (col in 0 until maskedResult.cols()) {
                if (mask.get(row, col)[0] == 0.0) continue // skip outside contour
                val pixel = maskedResult.get(row, col)
                for (i in 0..2) {
                    pixel[i] = (pixel[i] / 64.0).toInt() * 64.0
                }
                maskedResult.put(row, col, *pixel)
            }
        }

        // 6️⃣ Convert to Bitmap
//        val outputBitmap = Bitmap.createBitmap(maskedResult.cols(), maskedResult.rows(), Bitmap.Config.ARGB_8888)
//        Imgproc.cvtColor(maskedResult, maskedResult, Imgproc.COLOR_BGR2RGB)
//        Utils.matToBitmap(maskedResult, outputBitmap)

        return maskedResult
    }

    fun countAndCleanColors(maskedMat: Mat, contour: MatOfPoint2f, minPixelFraction: Double = 0.01): Pair<Int, Bitmap> {
        val cleanedMat = maskedMat.clone() // work on a copy to keep original intact
        val totalContourPixels = contour.toArray().size
        val threshold = (totalContourPixels * minPixelFraction).toInt()

        val rows = cleanedMat.rows()
        val cols = cleanedMat.cols()
        val channels = cleanedMat.channels()

        val matData = ByteArray(rows * cols * channels)
        cleanedMat.get(0, 0, matData)

        // Step 1: Count pixels per color and store positions
        val colorsMap = mutableMapOf<Int, Int>()
        val pixelPositions = mutableMapOf<Int, MutableList<Pair<Int, Int>>>()

        for (y in 0 until rows) {
            for (x in 0 until cols) {
                if (Imgproc.pointPolygonTest(contour, Point(x.toDouble(), y.toDouble()), false) < 0) continue
                val idx = (y * cols + x) * channels
                val b = matData[idx].toInt() and 0xFF
                val g = matData[idx + 1].toInt() and 0xFF
                val r = matData[idx + 2].toInt() and 0xFF
                val colorInt = (r shl 16) or (g shl 8) or b

                colorsMap[colorInt] = colorsMap.getOrDefault(colorInt, 0) + 1
                pixelPositions.getOrPut(colorInt) { mutableListOf() }.add(Pair(x, y))
            }
        }

        // Step 2: Identify valid colors
        val validColors = colorsMap.filter { it.value >= threshold }.keys
        val invalidColors = colorsMap.keys - validColors

        // Step 3: Replace rare colors with a valid neighbor
        val mostCommonColor = validColors.first() // fallback
        for (colorInt in invalidColors) {
            val positions = pixelPositions[colorInt] ?: continue
            for ((x, y) in positions) {
                var replaced = false
                // check 8 neighbors
                for (dy in -1..1) {
                    for (dx in -1..1) {
                        if (dx == 0 && dy == 0) continue
                        val nx = (x + dx).coerceIn(0, cols - 1)
                        val ny = (y + dy).coerceIn(0, rows - 1)
                        val neighborPixel = cleanedMat.get(ny, nx)
                        val nb = neighborPixel[0].toInt() and 0xFF
                        val ng = neighborPixel[1].toInt() and 0xFF
                        val nr = neighborPixel[2].toInt() and 0xFF
                        val neighborColorInt = (nr shl 16) or (ng shl 8) or nb
                        if (neighborColorInt in validColors) {
                            cleanedMat.put(y, x, *doubleArrayOf(nb.toDouble(), ng.toDouble(), nr.toDouble()))
                            replaced = true
                            break
                        }
                    }
                    if (replaced) break
                }
                if (!replaced) {
                    // fallback to most common color
                    val vr = (mostCommonColor shr 16) and 0xFF
                    val vg = (mostCommonColor shr 8) and 0xFF
                    val vb = mostCommonColor and 0xFF
                    cleanedMat.put(y, x, *doubleArrayOf(vb.toDouble(), vg.toDouble(), vr.toDouble()))
                }
            }
        }



        // 6️⃣ Convert to Bitmap
        val outputBitmap = Bitmap.createBitmap(cleanedMat.cols(), cleanedMat.rows(), Bitmap.Config.ARGB_8888)
        Imgproc.cvtColor(cleanedMat, cleanedMat, Imgproc.COLOR_BGR2RGB)
        Utils.matToBitmap(cleanedMat, outputBitmap)

        return Pair(validColors.size, outputBitmap)
    }


//
//    fun countColors(maskedMat: Mat, contour: MatOfPoint2f, minPixelFraction: Double = 0.01): Int {
//        // 1️⃣ Count number of pixels inside the contour
//        val totalContourPixels = contour.toArray().size
//        val threshold = (totalContourPixels * minPixelFraction).toInt()
//
//        // 2️⃣ Convert to integer color representation: BGR -> single Int
//        val colorsMap = mutableMapOf<Int, Int>()
//
//        val rows = maskedMat.rows()
//        val cols = maskedMat.cols()
//        val channels = maskedMat.channels()
//
//        val matData = ByteArray(rows * cols * channels)
//        maskedMat.get(0, 0, matData)
//
//        for (y in 0 until rows) {
//            for (x in 0 until cols) {
//                if (Imgproc.pointPolygonTest(contour, Point(x.toDouble(), y.toDouble()), false) < 0) continue
//                val idx = (y * cols + x) * channels
//                val b = matData[idx].toInt() and 0xFF
//                val g = matData[idx + 1].toInt() and 0xFF
//                val r = matData[idx + 2].toInt() and 0xFF
//
//                val colorInt = (r shl 16) or (g shl 8) or b
//                colorsMap[colorInt] = colorsMap.getOrDefault(colorInt, 0) + 1
//            }
//        }
//
//        // 3️⃣ Only keep colors above threshold
//        return colorsMap.count { it.value >= threshold }
//    }




    fun preprocess(mat: Mat): Pair<MatOfPoint?, Mat>{
        //grayscale
        val gray = Mat()
        Imgproc.cvtColor(mat, gray, Imgproc.COLOR_BGR2GRAY)

        //binarization
        val binary = Mat()
        Imgproc.threshold(gray, binary, 0.0, 255.0, Imgproc.THRESH_BINARY_INV + Imgproc.THRESH_OTSU)

        //kernal (might delete, test)
        val kernel = Imgproc.getStructuringElement(Imgproc.MORPH_ELLIPSE, Size(4.0, 4.0))
        Imgproc.morphologyEx(binary, binary, Imgproc.MORPH_OPEN, kernel) // remove tiny noise

        //contour
        val contours = ArrayList<MatOfPoint>()
        val hierarchy = Mat()
        Imgproc.findContours(binary, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)

        //ignoring small areas, focus on the mole. Images are 600x450
        val minArea = 200
        val moleContours = contours.filter { Imgproc.contourArea(it) > minArea }
        val moleContour = moleContours.maxByOrNull { Imgproc.contourArea(it) }

        return Pair(moleContour, gray)
    }


}


