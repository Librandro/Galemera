package com.sosauce.cinnamon.features.camera.presentation

import android.Manifest
import android.content.ContentValues
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.ui.components.ScreenSelection

@Composable
fun CameraScreen(onNavigate: (Screen) -> Unit = {}) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasPermission by remember { mutableStateOf(
        ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED
    ) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> hasPermission = granted }
    LaunchedEffect(Unit) { if (!hasPermission) launcher.launch(android.Manifest.permission.CAMERA) }

    if (!hasPermission) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Permission caméra requise")
        }
        return
    }

    var lensFacing by remember { mutableStateOf(CameraSelector.LENS_FACING_BACK) }
    var mode by remember { mutableStateOf("Photo") }
    var selected by remember { mutableStateOf("Photo") }
    var captureScale by remember { mutableStateOf(1f) }
    var flashAlpha by remember { mutableStateOf(0f) }
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember { ImageCapture.Builder().build() }

    LaunchedEffect(captureScale) {
        if (captureScale < 1f) {
            kotlinx.coroutines.delay(120)
            captureScale = 1f
        }
    }
    LaunchedEffect(flashAlpha) {
        if (flashAlpha > 0f) {
            kotlinx.coroutines.delay(150)
            flashAlpha = 0f
        }
    }

    LaunchedEffect(lensFacing) {
        val cameraProvider = ProcessCameraProvider.getInstance(context).get()
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        val selector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
        } catch (_: Exception) { }
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )
        if (flashAlpha > 0f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = flashAlpha)))
        }
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            shadowElevation = 8.dp,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).fillMaxWidth(0.9f).navigationBarsPadding()
        ) {
            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                var selected by remember { mutableStateOf("Photo") }
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest).padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Vidéo" to R.drawable.videocam, "Photo" to R.drawable.add_photo, "Égoportrait" to R.drawable.eye).forEach { (label, icon) ->
                        val isSelected = selected == label
                        val weight by animateFloatAsState(
                            targetValue = if (isSelected) 2.2f else 1f,
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                        )
                        Button(
                            onClick = {
                                if (isSelected) {
                                    captureScale = 0.85f
                                    flashAlpha = 1f
                                    if (label == "Vidéo") {
                                        // placeholder
                                    } else {
                                        val values = ContentValues().apply {
                                            put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_${System.currentTimeMillis()}.jpg")
                                            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                                        }
                                        val output = ImageCapture.OutputFileOptions.Builder(
                                            context.contentResolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
                                        ).build()
                                        imageCapture.takePicture(output, ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
                                            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {}
                                            override fun onError(exception: ImageCaptureException) {}
                                        })
                                    }
                                } else {
                                    selected = label
                                    mode = label
                                    lensFacing = if (label == "Égoportrait") CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
                                }
                            },
                            modifier = Modifier.weight(1f).scale(captureScale),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isSelected) Text(label) else androidx.compose.material3.Icon(
                                painter = painterResource(icon),
                                contentDescription = label,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
                SharedTransitionLayout(modifier = Modifier.fillMaxWidth()) {
                    ScreenSelection(
                        onNavigate = onNavigate,
                        dismiss = {}
                    )
                }
            }
        }
    }
}
