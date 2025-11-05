package com.example.photoeditor.data.model

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// models/TextOverlay.kt
data class TextOverlay(
    val text: String,
    val x: Float,
    val y: Float,
    val size: Float,
    val color: Int,
    val font: Typeface = Typeface.DEFAULT
)

// Extension function in ImageRepository
suspend fun addTextToImage(
    bitmap: Bitmap,
    textOverlay: TextOverlay
): Bitmap = withContext(Dispatchers.Default) {
    val config = bitmap.config ?: Bitmap.Config.ARGB_8888

    val result = bitmap.copy(config, true)
    val canvas = Canvas(result)
    val paint = Paint().apply {
        color = textOverlay.color
        textSize = textOverlay.size
        typeface = textOverlay.font
        isAntiAlias = true
    }
    canvas.drawText(textOverlay.text, textOverlay.x, textOverlay.y, paint)
    result
}
