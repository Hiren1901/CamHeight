package com.example.camheight.camUtils

import android.graphics.Rect
import android.graphics.RectF
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.view.PreviewView
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions

class ObjectDetectionAnalyzer(
    private val previewView: PreviewView,
    private val onObjectDetected: (RectF?) -> Unit
) : ImageAnalysis.Analyzer {
    private val detector = ObjectDetection.getClient(
        ObjectDetectorOptions.Builder()
            .setDetectorMode(ObjectDetectorOptions.SINGLE_IMAGE_MODE)
            .enableClassification()
            .enableMultipleObjects()
            .build()
    )

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            detector.process(image)
                .addOnSuccessListener { objects ->
                    if (objects.isNotEmpty()) {
                        val box = objects[0].boundingBox
                        val mappedBox = mapRectToPreview(
                            box,
                            mediaImage.width,
                            mediaImage.height,
                            previewView.width,
                            previewView.height,
                            imageProxy.imageInfo.rotationDegrees
                        )
                        onObjectDetected(mappedBox)
                    } else {
                        onObjectDetected(null)
                    }
                }
                .addOnFailureListener {
                    onObjectDetected(null)
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}

