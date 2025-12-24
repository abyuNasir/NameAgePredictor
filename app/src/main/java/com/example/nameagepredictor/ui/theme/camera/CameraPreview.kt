package com.example.nameagepredictor.ui.camera

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.io.File
import java.util.concurrent.Executor

@Composable
fun CameraPreview(modifier: Modifier = Modifier, imageCapture: ImageCapture) {
    val ctx = LocalContext.current
    AndroidView(modifier = modifier, factory = { context ->
        val view = PreviewView(context)
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(view.surfaceProvider)
            }
            try {
                provider.unbindAll()
                provider.bindToLifecycle(
                    (context as androidx.activity.ComponentActivity),
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                Log.e("CameraPreview", "Kunde inte binda kameran", e)
            }
        }, ContextCompat.getMainExecutor(context))
        view
    })
}

/**
 * Tar ett foto och sparar det till cachemappen (så appen inte kraschar).
 */
fun takePhotoToCache(
    context: Context,
    imageCapture: ImageCapture,
    executor: Executor,
    onSaved: (Uri) -> Unit,
    onError: (ImageCaptureException) -> Unit
) {
    try {
        // 📸 Skapa en temporär fil i cache-mappen
        val photoFile = File(
            context.cacheDir,
            "photo_${System.currentTimeMillis()}.jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            executor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = Uri.fromFile(photoFile)
                    onSaved(savedUri)
                }

                override fun onError(exception: ImageCaptureException) {
                    exception.printStackTrace()
                    onError(exception)
                }
            }
        )
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
