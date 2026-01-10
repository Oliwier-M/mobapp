//package com.example.mobapp.analysis
//
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.setValue
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import kotlinx.coroutines.launch
//
//import android.content.Context
//import android.graphics.Bitmap
//import android.net.Uri
//import android.os.Environment
//import java.io.File
//import java.io.FileOutputStream
//import java.io.IOException
//
//
//class AnalysisViewModel : ViewModel() {
//
//    var isLoading by mutableStateOf(true)
//        private set
//
//    var result by mutableStateOf<AnalysisResult?>(null)
//        private set
//
//
//    private fun runAnalysis(imageUri: Uri) {
//        viewModelScope.launch {
//            isLoading = true
//
//            val bitmap = uriToBitmap(context, imageUri)
//            val mat = bitmapToMat(bitmap)
//
//            val preAB = preprocessAB(mat)
//            val preC = preprocessC(mat, preAB.binary)
//
//            val asymmetry = calculateAsymmetry(preAB.contours)
//            val (vertexCount, borderSharpness) = calculateBorder(preAB.contours)
//            val colorVariation = calculateColorVariation(preC, preAB.binary)
//
//            result = AnalysisResult(
//                asymmetry = asymmetry,
//                borderVertices = vertexCount,
//                borderSharpness = borderSharpness,
//                colorVariation = colorVariation
//            )
//
//            isLoading = false
//        }
//    }
//
//
//
//    fun calculateAsymmetry(contours: List<MatOfPoint>): Double {
//        if (contours.isEmpty()) return 0.0
//
//        // Take largest contour
//        val largestContour = contours.maxByOrNull { Imgproc.contourArea(it) }!!
//
//        val area = Imgproc.contourArea(largestContour)
//        val perimeter = Imgproc.arcLength(largestContour, true)
//
//        if (perimeter == 0.0) return 0.0
//
//        val circularity = 4 * Math.PI * area / (perimeter * perimeter)
//        return circularity
//    }
//
//    fun calculateBorder(contours: List<MatOfPoint>): Pair<Int, Double> {
//        if (contours.isEmpty()) return Pair(0, 0.0)
//
//        val largestContour = contours.maxByOrNull { Imgproc.contourArea(it) }!!
//
//        // Approximate contour (Douglas-Peucker)
//        val epsilon = 0.01 * Imgproc.arcLength(largestContour, true) // 1% deviation
//        val approx = MatOfPoint2f()
//        Imgproc.approxPolyDP(MatOfPoint2f(*largestContour.toArray()), approx, epsilon, true)
//
//        val vertexCount = approx.rows() // number of points in simplified contour
//
//        // Sobel gradient along mask (border sharpness)
//        val mask = Mat.zeros(largestContour.size(), CvType.CV_8UC1)
//        Imgproc.drawContours(mask, listOf(largestContour), -1, Scalar(255.0), 1)
//
//        val gradX = Mat()
//        val gradY = Mat()
//        Imgproc.Sobel(mask, gradX, CvType.CV_32F, 1, 0, 3)
//        Imgproc.Sobel(mask, gradY, CvType.CV_32F, 0, 1, 3)
//
//        val magnitude = Mat()
//        Core.magnitude(gradX, gradY, magnitude)
//        val meanGrad = Core.mean(magnitude).`val`[0]
//
//        return Pair(vertexCount, meanGrad)
//    }
//
//
//    fun calculateColorVariation(src: Mat, binaryMask: Mat): Int {
//        // 1️⃣ Apply mean shift filtering
//        val filtered = Mat()
//        Imgproc.pyrMeanShiftFiltering(src, filtered, 20.0, 40.0) // spatialRad, colorRad
//
//        // 2️⃣ Convert to Lab
//        val lab = Mat()
//        Imgproc.cvtColor(filtered, lab, Imgproc.COLOR_BGR2Lab)
//
//        // 3️⃣ Flatten pixels and apply mask
//        val pixels = mutableListOf<FloatArray>()
//        for (row in 0 until lab.rows()) {
//            for (col in 0 until lab.cols()) {
//                if (binaryMask.get(row, col)[0] > 0) { // only mole pixels
//                    val labVal = lab.get(row, col)
//                    pixels.add(floatArrayOf(labVal[0].toFloat(), labVal[1].toFloat(), labVal[2].toFloat()))
//                }
//            }
//        }
//
//        if (pixels.isEmpty()) return 0
//
//        // 4️⃣ KMeans clustering
//        val samples = Mat(pixels.size, 3, CvType.CV_32F)
//        for (i in pixels.indices) {
//            samples.put(i, 0, pixels[i][0].toDouble())
//            samples.put(i, 1, pixels[i][1].toDouble())
//            samples.put(i, 2, pixels[i][2].toDouble())
//        }
//
//        val labels = Mat()
//        val centers = Mat()
//        val K = 3 // max number of color clusters
//        TermCriteria(TermCriteria.EPS + TermCriteria.MAX_ITER, 10, 1.0).let { criteria ->
//            Core.kmeans(samples, K, labels, criteria, 3, Core.KMEANS_PP_CENTERS, centers)
//        }
//
//        // Count number of distinct clusters present in the mole
//        val uniqueLabels = labels.toList().distinct()
//        return uniqueLabels.size
//    }
//
//    fun matToBitmap(mat: Mat): Bitmap {
//        val bitmap = Bitmap.createBitmap(mat.cols(), mat.rows(), Bitmap.Config.ARGB_8888)
//        Utils.matToBitmap(mat, bitmap)
//        return bitmap
//    }
//    fun saveBitmapToGallery(context: Context, bitmap: Bitmap, displayName: String) {
//        val contentValues = ContentValues().apply {
//            put(MediaStore.MediaColumns.DISPLAY_NAME, "$displayName.png")
//            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//                put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/MobAppDebug")
//            }
//        }
//
//        val resolver = context.contentResolver
//        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
//
//        uri?.let {
//            var outStream: OutputStream? = null
//            try {
//                outStream = resolver.openOutputStream(uri)
//                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outStream)
//            } catch (e: Exception) {
//                e.printStackTrace()
//            } finally {
//                outStream?.close()
//            }
//        }
//    }
//
//
//
//
//}
