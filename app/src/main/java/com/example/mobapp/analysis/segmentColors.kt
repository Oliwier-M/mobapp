package com.example.mobapp.analysis

import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc
import android.graphics.Bitmap

fun segmentColors(src: Mat, contour: MatOfPoint): Bitmap {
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
    Imgproc.GaussianBlur(srcBGR, blurred, Size(5.0, 5.0), 0.0)

    // 2️⃣ Mean-shift filtering (edge-preserving segmentation)
    val meanShifted = Mat()
    Imgproc.pyrMeanShiftFiltering(blurred, meanShifted, 60.0, 80.0)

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
                pixel[i] = (pixel[i] / 32.0).toInt() * 32.0
            }
            maskedResult.put(row, col, *pixel)
        }
    }

    // 6️⃣ Convert to Bitmap
    val outputBitmap = Bitmap.createBitmap(maskedResult.cols(), maskedResult.rows(), Bitmap.Config.ARGB_8888)
    Imgproc.cvtColor(maskedResult, maskedResult, Imgproc.COLOR_BGR2RGB)
    Utils.matToBitmap(maskedResult, outputBitmap)

    return outputBitmap
}
