//package com.example.mobapp.analysis
//
//import android.graphics.Bitmap
//import org.opencv.android.Utils
//import org.opencv.core.*
//import org.opencv.imgproc.Imgproc
//import kotlin.math.roundToInt
//
//fun segmentColorsLabKMeans(mat: Mat, mask: Mat? = null, k: Int = 3): Pair<Bitmap, Int> {
//    // 1. Copy ROI if mask is provided
//    val roi = Mat()
//    if (mask != null) {
//        mat.copyTo(roi, mask)
//    } else {
//        mat.copyTo(roi)
//    }
//
//    // 2. Convert ROI to Lab color space
//    val labMat = Mat()
//    Imgproc.cvtColor(roi, labMat, Imgproc.COLOR_RGB2Lab)
//
//    // 3. Prepare data for k-means
//    val samples = labMat.reshape(1, labMat.rows() * labMat.cols())
//    samples.convertTo(samples, CvType.CV_32F) // k-means requires float
//
//    val labels = Mat()
//    val centers = Mat()
//
//    // 4. Run k-means clustering
//    Core.kmeans(
//        samples,
//        k,
//        labels,
//        TermCriteria(TermCriteria.EPS + TermCriteria.MAX_ITER, 10, 1.0),
//        3,
//        Core.KMEANS_PP_CENTERS,
//        centers
//    )
//
//    // 5. Create output Mat
//    val output = Mat(roi.size(), roi.type())
//
//    // Map each pixel to its cluster center
//    var index = 0
//    for (y in 0 until roi.rows()) {
//        for (x in 0 until roi.cols()) {
//            if (mask != null && mask.get(y, x)[0] == 0.0) {
//                output.put(y, x, byteArrayOf(0, 0, 0, 0)) // transparent outside mask
//                index++
//                continue
//            }
//
//            val label = labels.get(index, 0)[0].toInt()
//            val center = centers.get(label, 0)
//            val labColor = doubleArrayOf(center[0], center[1], center[2])
//            val labPixel = Mat(1, 1, CvType.CV_32FC3)
//            labPixel.put(0, 0, labColor)
//
//            // Convert Lab back to RGB
//            val rgbPixel = Mat()
//            Imgproc.cvtColor(labPixel, rgbPixel, Imgproc.COLOR_Lab2RGB)
//
//            val rgb = rgbPixel.get(0, 0)
//            output.put(y, x, byteArrayOf(
//                rgb[0].roundToInt().coerceIn(0, 255).toByte(),
//                rgb[1].roundToInt().coerceIn(0, 255).toByte(),
//                rgb[2].roundToInt().coerceIn(0, 255).toByte(),
//                255.toByte() // full alpha
//            ))
//
//            index++
//        }
//    }
//
//    // 6. Count unique colors
//    val uniqueColors = mutableSetOf<String>()
//    for (y in 0 until output.rows()) {
//        for (x in 0 until output.cols()) {
//            if (mask != null && mask.get(y, x)[0] == 0.0) continue
//            val px = output.get(y, x)
//            val colorStr = "${px[0].toInt()},${px[1].toInt()},${px[2].toInt()}"
//            uniqueColors.add(colorStr)
//        }
//    }
//
//    // 7. Convert to Bitmap
//    val outputBitmap = Bitmap.createBitmap(output.cols(), output.rows(), Bitmap.Config.ARGB_8888)
//    Utils.matToBitmap(output, outputBitmap)
//
//    return Pair(outputBitmap, uniqueColors.size)
//}
