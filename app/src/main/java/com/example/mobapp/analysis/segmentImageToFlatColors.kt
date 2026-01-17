package com.example.mobapp.analysis

import android.graphics.Bitmap
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

fun segmentImageToFlatColors(inputMat: Mat, mask: Mat? = null, sp: Int = 20, sr: Int = 40): Bitmap {
    // 1. Ensure input is 3-channel BGR (required by pyrMeanShiftFiltering)
    val mat3c = Mat()
    when (inputMat.channels()) {
        4 -> Imgproc.cvtColor(inputMat, mat3c, Imgproc.COLOR_RGBA2BGR)
        1 -> Imgproc.cvtColor(inputMat, mat3c, Imgproc.COLOR_GRAY2BGR)
        else -> inputMat.copyTo(mat3c)
    }

    // 2. Apply mask if provided
    var matMasked = Mat()
    if (mask != null) {
        mat3c.copyTo(matMasked, mask) // copy only masked region
    } else {
        matMasked = mat3c
    }

    // 3. Apply pyrMeanShiftFiltering
    val filtered = Mat()
    Imgproc.pyrMeanShiftFiltering(matMasked, filtered, sp.toDouble(), sr.toDouble(), 1)

    // 4. Convert filtered result to Bitmap
    val outputBitmap = Bitmap.createBitmap(filtered.cols(), filtered.rows(), Bitmap.Config.ARGB_8888)
    Utils.matToBitmap(filtered, outputBitmap)

    return outputBitmap
}
