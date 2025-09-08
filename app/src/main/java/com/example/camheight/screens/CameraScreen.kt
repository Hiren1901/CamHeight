package com.example.camheight.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.graphics.RectF
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.camheight.camUtils.CameraPermissionWrapper
import com.example.camheight.camUtils.ObjectBoxOverlay
import com.example.camheight.camUtils.ObjectDetectionAnalyzer
import kotlinx.coroutines.delay
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Scalar
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import com.example.camheight.R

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

@Composable
fun PaperDetectionScreen() {
    val context = LocalContext.current

    // Load input bitmap from drawable
    val inputBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.sample_7)

    // Process with your function
    val outputBitmap = remember {
        detectA4PaperRealLife(inputBitmap)
    }

    // Display result
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            bitmap = outputBitmap.asImageBitmap(),
            contentDescription = "Detected A4 Paper",
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.Fit
        )
    }
}

fun detectA4PaperRealLife(inputBitmap: Bitmap): Bitmap {
    val src = Mat()
    Utils.bitmapToMat(inputBitmap, src)

    // Convert to grayscale
    val gray = Mat()
    Imgproc.cvtColor(src, gray, Imgproc.COLOR_BGR2GRAY)

    // Blur to remove noise
    Imgproc.GaussianBlur(gray, gray, Size(5.0, 5.0), 0.0)

    // Edge detection
    val edges = Mat()
    Imgproc.Canny(gray, edges, 50.0, 150.0)

    // Strengthen edges
    val kernel = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(3.0, 3.0))
    Imgproc.dilate(edges, edges, kernel)

    // Find contours
    val contours = ArrayList<MatOfPoint>()
    val hierarchy = Mat()
    Imgproc.findContours(edges, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)

    var paperContour: MatOfPoint2f? = null
    var maxArea = 0.0

    for (contour in contours) {
        val contour2f = MatOfPoint2f(*contour.toArray())
        val peri = Imgproc.arcLength(contour2f, true)
        val approx = MatOfPoint2f()
        Imgproc.approxPolyDP(contour2f, approx, 0.02 * peri, true)

        if (approx.total() == 4L) {
            val area = Imgproc.contourArea(contour2f)
            if (area > maxArea && area > 10000) {
                val rect = Imgproc.boundingRect(MatOfPoint(*approx.toArray()))
                val aspect = rect.width.toDouble() / rect.height.toDouble()
                if (aspect in 0.65..0.75 || aspect in 1.33..1.45) {
                    maxArea = area
                    paperContour = approx
                }
            }
        }
    }

    // Draw result
    val result = src.clone()
    if (paperContour != null) {
        val points = paperContour!!.toArray()
        for (i in points.indices) {
            Imgproc.line(
                result,
                points[i],
                points[(i + 1) % points.size],
                Scalar(0.0, 255.0, 0.0), 20
            )
        }
    }

    val outputBitmap = Bitmap.createBitmap(result.cols(), result.rows(), Bitmap.Config.ARGB_8888)
    Utils.matToBitmap(result, outputBitmap)
    return outputBitmap
}
