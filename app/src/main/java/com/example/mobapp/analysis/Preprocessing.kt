//package com.example.mobapp.analysis
//
//data class PreprocessedResult(
//    val binary: Mat,
//    val contours: List<MatOfPoint>
//)
//
//fun preprocessAB(src: Mat): PreprocessedResult {
//    // Grayscale
//    val gray = Mat()
//    Imgproc.cvtColor(src, gray, Imgproc.COLOR_BGR2GRAY)
//
//    // Noise reduction
//    val blurred = Mat()
//    Imgproc.GaussianBlur(gray, blurred, org.opencv.core.Size(5.0, 5.0), 0.0)
//
//    // Binarization
//    val binary = Mat()
//    Imgproc.adaptiveThreshold(
//        blurred,
//        binary,
//        255.0,
//        Imgproc.ADAPTIVE_THRESH_GAUSSIAN_C,
//        Imgproc.THRESH_BINARY_INV,
//        11,
//        2.0
//    )
//
//    // Find contours
//    val contours: MutableList<MatOfPoint> = mutableListOf()
//    val hierarchy = Mat()
//    Imgproc.findContours(binary, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)
//
//    return PreprocessedResult(binary, contours)
//}
//
//fun preprocessC(src: Mat, binaryMask: Mat): Mat {
//    val masked = Mat()
//    src.copyTo(masked, binaryMask) // keeps colors where mask=255, background=black
//
//    val blurred = Mat()
//    Imgproc.GaussianBlur(masked, blurred, org.opencv.core.Size(5.0, 5.0), 0.0)
//
//    return blurred
//}
//
//
//private fun uriToBitmap(context: Context, imageUri: Uri): Bitmap {
//    return MediaStore.Images.Media.getBitmap(context.contentResolver, imageUri)
//}
//
//private fun bitmapToMat(bitmap: Bitmap): Mat {
//    val mat = Mat()
//    Utils.bitmapToMat(bitmap, mat)
//    return mat
//}
