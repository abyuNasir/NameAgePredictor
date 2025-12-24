package com.example.nameagepredictor.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.nameagepredictor.ui.camera.CameraPreview
import java.io.File
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartScreen(onGoResult: (String, String) -> Unit) {
    val context = LocalContext.current
    var hasCamPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCamPermission = granted
    }

    // 🔹 Kolla kameratillstånd
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!granted) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
            hasCamPermission = true
        }
    }

    var name by remember { mutableStateOf("") }
    val imageCapture = remember { ImageCapture.Builder().build() }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    val executor = remember { Executors.newSingleThreadExecutor() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Name & Age Predictor") }) }
    ) { paddingValues ->
        Column(
            Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (hasCamPermission) {

                // 🔸 Om ingen bild är tagen – visa kameran
                if (photoUri == null) {
                    Box(Modifier.weight(1f)) {
                        CameraPreview(Modifier.fillMaxSize(), imageCapture)
                    }

                    Button(onClick = {
                        val photoFile = File(
                            context.cacheDir,
                            "photo_${System.currentTimeMillis()}.jpg"
                        )
                        val output = ImageCapture.OutputFileOptions.Builder(photoFile).build()

                        imageCapture.takePicture(
                            output,
                            executor,
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                    photoUri = Uri.fromFile(photoFile)
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    exception.printStackTrace()
                                }
                            }
                        )
                    }) {
                        Text("Ta bild")
                    }
                } else {
                    // 🔹 Visa bilden + knapp för att ta om
                    Column(
                        Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(onClick = { photoUri = null }) {
                            Text("Ta om bild")
                        }
                    }
                }

                // 🔹 Namnfält
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Skriv ditt namn") },
                    modifier = Modifier.fillMaxWidth()
                )

                // 🔹 Visa resultat-knapp
                Button(
                    enabled = photoUri != null && name.isNotBlank(),
                    onClick = { onGoResult(name, photoUri.toString()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Visa resultat")
                }

            } else {
                Text("Kameratillstånd krävs.")
            }
        }
    }
}
