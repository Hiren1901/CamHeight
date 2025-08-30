package com.example.camheight.camUtils


import android.graphics.Rect
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun ObjectGridOverlay(
    rect: RectF,
    rows: Int,
    cols: Int,
    color: Color = Color.Green
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cellWidth = rect.width() / cols
        val cellHeight = rect.height() / rows

        // Vertical lines
        for (i in 0..cols) {
            val x = rect.left + i * cellWidth
            drawLine(
                color = color,
                start = Offset(x, rect.top),
                end = Offset(x, rect.bottom),
                strokeWidth = 2f
            )
        }

        // Horizontal lines
        for (j in 0..rows) {
            val y = rect.top + j * cellHeight
            drawLine(
                color = color,
                start = Offset(rect.left, y),
                end = Offset(rect.right, y),
                strokeWidth = 2f
            )
        }

        // Border
        drawRect(
            color = color,
            topLeft = Offset(rect.left, rect.top),
            size = Size(rect.width(), rect.height()),
            style = Stroke(width = 3f)
        )
    }
}