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
import com.example.camheight.camUtils.ObjectDetectionAnalyzer
import com.example.camheight.camUtils.ObjectGridOverlay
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
                ObjectGridOverlay(
                    rect = rect,
                    rows = 8,
                    cols = 6,
                    color = Color.LightGray
                )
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


@Composable
fun DynamicGridOverlay(
    rows: Int,
    cols: Int,
    color: Color = Color.Green,
    speed: Int = 500 // ms per animation step
) {
    var offset by remember { mutableStateOf(0f) }

    // Animate offset back and forth
    LaunchedEffect(Unit) {
        while (true) {
            offset += 10f
            if (offset > 50f) offset = 0f
            delay(speed.toLong())
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val cellWidth = size.width / cols
        val cellHeight = size.height / rows

        // Vertical lines
        for (i in 0..cols) {
            val x = i * cellWidth + offset % cellWidth
            drawLine(
                color = color.copy(alpha = 0.7f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 2f
            )
        }

        // Horizontal lines
        for (j in 0..rows) {
            val y = j * cellHeight + offset % cellHeight
            drawLine(
                color = color.copy(alpha = 0.7f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 2f
            )
        }
    }
}
