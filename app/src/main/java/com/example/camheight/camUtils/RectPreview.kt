package com.example.camheight.camUtils

import android.graphics.Rect
import android.graphics.RectF

fun mapRectToPreview(
    boundingBox: Rect,
    imageWidth: Int,
    imageHeight: Int,
    previewWidth: Int,
    previewHeight: Int,
    rotationDegrees: Int
): RectF {
    val scaleX: Float
    val scaleY: Float

    if (rotationDegrees == 0 || rotationDegrees == 180) {
        scaleX = previewWidth.toFloat() / imageWidth.toFloat()
        scaleY = previewHeight.toFloat() / imageHeight.toFloat()
    } else {
        // swap if rotated
        scaleX = previewWidth.toFloat() / imageHeight.toFloat()
        scaleY = previewHeight.toFloat() / imageWidth.toFloat()
    }

    val mapped = RectF(
        boundingBox.left * scaleX,
        boundingBox.top * scaleY,
        boundingBox.right * scaleX,
        boundingBox.bottom * scaleY
    )

    return mapped
}
