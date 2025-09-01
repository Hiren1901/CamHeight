package com.example.camheight.screens

import android.graphics.Rect
import android.graphics.RectF
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.camheight.camUtils.CameraPermissionWrapper
import com.example.camheight.camUtils.ObjectBoxOverlay
import com.example.camheight.camUtils.ObjectDetectionAnalyzer
import kotlinx.coroutines.delay


@Composable
fun CameraWithGridScreen() {
    val objectDetected =   remember { mutableStateOf<RectF?>(null) }
    CameraPermissionWrapper {
        Box(modifier = Modifier.fillMaxSize()) {
            CameraPreviewView(
                modifier = Modifier.fillMaxSize(),objectDetected
            )
            objectDetected.value?.let { rect ->
                ObjectBoxOverlay(
                    rect = rect,
                    color = Color.LightGray
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp)
                ) {
                    val widthPx = rect.width().toInt()
                    val heightPx = rect.height().toInt()

                    Text(
                        text = "Bounding Box Size: ${widthPx}px x ${heightPx}px",
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun CameraPreviewView(
    modifier: Modifier = Modifier,
    detectedBoxState: MutableState<RectF?>
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }

            val executor = ContextCompat.getMainExecutor(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                // 🔹 Image Analysis Use Case
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(executor, ObjectDetectionAnalyzer(previewView) { rectF ->
                    detectedBoxState.value = rectF
                })

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        analysis
                    )
                } catch (exc: Exception) {
                    exc.printStackTrace()
                }
            }, executor)

            previewView
        },
        modifier = modifier
    )
}


