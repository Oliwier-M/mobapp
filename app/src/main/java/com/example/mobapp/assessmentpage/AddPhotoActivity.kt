package com.example.mobapp.assessmentpage

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.mobapp.imageaccept.ImageAcceptActivity
import com.example.mobapp.ui.theme.MoBTheme
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddPhotoActivity: ComponentActivity() {
    private lateinit var cameraResultLauncher: ActivityResultLauncher<Intent>
    private lateinit var galleryResultLauncher: ActivityResultLauncher<Intent>
    private val currentDate = Date()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    private val imageDate = dateFormat.format(currentDate)
//    private val imageManager = ImageUtils()


    private lateinit var side: String
    private lateinit var bodyPart: String
    private lateinit var moleName: String
    private val imageUri = mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        side = intent.getStringExtra("side") ?: run {
            Log.e("AddPhotoActivity", "side missing!")
            finish()
            return
        }

        bodyPart = intent.getStringExtra("body_part") ?: run {
            Log.e("AddPhotoActivity", "body_part missing!")
            finish()
            return
        }

        moleName = intent.getStringExtra("mole_name") ?: run {
            Log.e("AddPhotoActivity", "mole_name missing!")
            finish()
            return
        }

        cameraResultLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    Log.e("CAMRESLAUNCH", "URI: ${imageUri.value}")
                    imageUri.value?.let {
                        saveImageToGallery(it)
                        Log.e("URIstatus", "URI 1: ${imageUri}")
                        navigateToImageAcceptance(it)
                    }
                }
            }

        galleryResultLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    imageUri.value = result.data?.data
                    imageUri.value?.let {
                        Log.e("URIstatus", "Gallery URI: $it")
                        navigateToImageAcceptance(it)
                    }
                }
            }

        setContent {
            MoBTheme() {
                AddPhotoForm(
                    onCameraClick = {
                        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                            != PackageManager.PERMISSION_GRANTED
                        ) {
                            ActivityCompat.requestPermissions(
                                this,
                                arrayOf(Manifest.permission.CAMERA), 1
                            )
                        } else {
                            openCamera()
                        }

                    },
                    onGalleryClick = {
                        Log.e("onGalleryClick", "detected")
                        if (ContextCompat.checkSelfPermission(
                                this,
                                Manifest.permission.READ_EXTERNAL_STORAGE
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            Log.e("OnChooseFromGalleryClick", "permissions checked")
                            ActivityCompat.requestPermissions(
                                this,
                                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                                1
                            )
                            Log.e("OnChooseFromGalleryClick", "asked for permission")
                            Log.e(
                                "OnChooseFromGalleryClick",
                                "permissions: ${
                                    ContextCompat.checkSelfPermission(
                                        this,
                                        Manifest.permission.READ_EXTERNAL_STORAGE
                                    )
                                }"
                            )
                        } else {
                            Log.e("OnChooseFromGalleryClick", "works")
                            chooseFromGallery()
                        }


                    }
                )
            }
        }
    }

    private fun openCamera() {
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

        val photoFile: File? = try {
            createImageFile()
        } catch (e: IOException) {
            null
        }

        photoFile?.also {
            val photoURI: Uri = FileProvider.getUriForFile(
                this,
                "com.example.mobapp.provider",
                it
            )
            imageUri.value = photoURI
            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            cameraResultLauncher.launch(cameraIntent)
        }

    }

    private fun chooseFromGallery() {
        Log.e("OnChooseFromGalleryClick", "FUNCTION")
        val intent = Intent()
        intent.type = "image/*"
        intent.action = Intent.ACTION_GET_CONTENT
        galleryResultLauncher.launch(Intent.createChooser(intent, "Select Picture"))
    }

    private fun saveImageToGallery(uri: Uri): String {
        val contentResolver = contentResolver
        val imageStream = contentResolver.openInputStream(uri)

        var savedPath = ""

        imageStream?.use { inputStream ->
            val values = ContentValues().apply {
                put(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    "CapturedImage_${System.currentTimeMillis()}.jpg"
                )
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/MoB"
                )
            }

            val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            val itemUri = contentResolver.insert(collection, values)

            itemUri?.let { outputUri ->
                val outputStream = contentResolver.openOutputStream(outputUri)
                outputStream?.use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
                Log.e("Gallery", "Image saved to: $outputUri")

                val projection = arrayOf(MediaStore.Images.Media.DATA)
                contentResolver.query(outputUri, projection, null, null, null)?.use { cursor ->
                    val columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                    if (cursor.moveToFirst()) {
                        savedPath = cursor.getString(columnIndex)
                    }
                }

                if (savedPath.isEmpty()) {
                    savedPath = outputUri.toString()
                }
            }
        }
        return savedPath
    }

    private fun navigateToImageAcceptance(uri: Uri){
        val intent = Intent(this, ImageAcceptActivity::class.java).apply{
            putExtra("side", side)
            putExtra("body_part", bodyPart)
            putExtra("mole_name", moleName)
            putExtra("image_uri", uri)
        }
        startActivity(intent)
    }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File = getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: filesDir
        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )
    }
}

