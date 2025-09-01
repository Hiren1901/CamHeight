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
fun ObjectBoxOverlay(
    rect: RectF,
    color: Color = Color.Green,
    minCellSize: Float = 50f // px per box
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val boxWidth = rect.width()
        val boxHeight = rect.height()

        // Dynamic rows/cols
        val cols = (boxWidth / minCellSize).toInt().coerceAtLeast(1)
        val rows = (boxHeight / minCellSize).toInt().coerceAtLeast(1)

        val cellWidth = boxWidth / cols
        val cellHeight = boxHeight / rows

        // Loop through rows & cols and draw filled rectangles
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val left = rect.left + col * cellWidth
                val top = rect.top + row * cellHeight

                drawRect(
                    color = color.copy(alpha = 0.25f), // semi-transparent fill
                    topLeft = Offset(left, top),
                    size = Size(cellWidth, cellHeight),
                    style = Stroke(width = 2f) // use Stroke for box borders only
                )
            }
        }

        // Outer bounding box (stronger border)
        drawRect(
            color = color,
            topLeft = Offset(rect.left, rect.top),
            size = Size(boxWidth, boxHeight),
            style = Stroke(width = 4f)
        )
    }
}
