package com.example.photoeditor.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StickerRepository(private val context: Context) {

    suspend fun addStickerToImage(
        bitmap: Bitmap,
        stickerResId: Int,
        x: Float,
        y: Float,
        scale: Float = 1f
    ): Bitmap = withContext(Dispatchers.Default) {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888

        val result = bitmap.copy(config, true)
        val canvas = Canvas(result)

        val sticker = BitmapFactory.decodeResource(context.resources, stickerResId)
        val scaledSticker = Bitmap.createScaledBitmap(
            sticker,
            (sticker.width * scale).toInt(),
            (sticker.height * scale).toInt(),
            true
        )

        canvas.drawBitmap(scaledSticker, x, y, null)
        result
    }

    suspend fun addEmojiToImage(
        bitmap: Bitmap,
        emoji: String,
        x: Float,
        y: Float,
        size: Float
    ): Bitmap = withContext(Dispatchers.Default) {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888

        val result = bitmap.copy(config, true)
        val canvas = Canvas(result)

        val paint = Paint().apply {
            textSize = size
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(emoji, x, y, paint)
        result
    }
}

// Border/Frame Feature
suspend fun addBorderToImage(
    bitmap: Bitmap,
    borderWidth: Int,
    borderColor: Int
): Bitmap = withContext(Dispatchers.Default) {
    val width = bitmap.width + borderWidth * 2
    val height = bitmap.height + borderWidth * 2
    val config = bitmap.config ?: Bitmap.Config.ARGB_8888

    val result = Bitmap.createBitmap(width, height, config)
    val canvas = Canvas(result)

    // Draw border background
    canvas.drawColor(borderColor)

    // Draw original image centered
    canvas.drawBitmap(bitmap, borderWidth.toFloat(), borderWidth.toFloat(), null)

    result
}

// Adjust Image Size/Resolution
suspend fun resizeImage(
    bitmap: Bitmap,
    newWidth: Int,
    newHeight: Int
): Bitmap = withContext(Dispatchers.Default) {
    Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
}

// Vignette Effect
suspend fun applyVignette(
    bitmap: Bitmap,
    intensity: Float = 0.5f
): Bitmap = withContext(Dispatchers.Default) {
    val config = bitmap.config ?: Bitmap.Config.ARGB_8888

    val result = bitmap.copy(config, true)
    val canvas = Canvas(result)

    val centerX = bitmap.width / 2f
    val centerY = bitmap.height / 2f
    val radius = Math.min(centerX, centerY)

    val gradient = RadialGradient(
        centerX, centerY, radius,
        Color.TRANSPARENT,
        Color.argb((intensity * 255).toInt(), 0, 0, 0),
        Shader.TileMode.CLAMP
    )

    val paint = Paint().apply {
        shader = gradient
    }

    canvas.drawRect(0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat(), paint)
    result
}

// Color Temperature Adjustment
suspend fun adjustTemperature(
    bitmap: Bitmap,
    temperature: Float // -1.0 (cool) to 1.0 (warm)
): Bitmap = withContext(Dispatchers.Default) {
    val config = bitmap.config ?: Bitmap.Config.ARGB_8888

    val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
    val canvas = Canvas(result)
    val paint = Paint()

    val matrix = ColorMatrix()
    val temp = temperature * 50

    matrix.set(floatArrayOf(
        1f, 0f, 0f, 0f, temp,
        0f, 1f, 0f, 0f, temp * 0.5f,
        0f, 0f, 1f, 0f, -temp,
        0f, 0f, 0f, 1f, 0f
    ))

    paint.colorFilter = ColorMatrixColorFilter(matrix)
    canvas.drawBitmap(bitmap, 0f, 0f, paint)
    result
}

// Exposure Adjustment
suspend fun adjustExposure(
    bitmap: Bitmap,
    exposure: Float // 0.0 to 2.0
): Bitmap = withContext(Dispatchers.Default) {
    val config = bitmap.config ?: Bitmap.Config.ARGB_8888

    val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
    val canvas = Canvas(result)
    val paint = Paint()

    val matrix = ColorMatrix()
    matrix.setScale(exposure, exposure, exposure, 1f)

    paint.colorFilter = ColorMatrixColorFilter(matrix)
    canvas.drawBitmap(bitmap, 0f, 0f, paint)
    result
}

// Hue Adjustment
suspend fun adjustHue(
    bitmap: Bitmap,
    hue: Float // 0.0 to 360.0
): Bitmap = withContext(Dispatchers.Default) {
    val config = bitmap.config ?: Bitmap.Config.ARGB_8888

    val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
    val canvas = Canvas(result)
    val paint = Paint()

    val matrix = ColorMatrix()
    matrix.setRotate(0, hue) // Red
    matrix.setRotate(1, hue) // Green
    matrix.setRotate(2, hue) // Blue

    paint.colorFilter = ColorMatrixColorFilter(matrix)
    canvas.drawBitmap(bitmap, 0f, 0f, paint)
    result
}

// Pixelate Effect
suspend fun applyPixelate(
    bitmap: Bitmap,
    pixelSize: Int = 20
): Bitmap = withContext(Dispatchers.Default) {
    val width = bitmap.width
    val height = bitmap.height
    val config = bitmap.config ?: Bitmap.Config.ARGB_8888

    val result = Bitmap.createBitmap(width, height, config)

    val scaledBitmap = Bitmap.createScaledBitmap(
        bitmap,
        width / pixelSize,
        height / pixelSize,
        false
    )

    val canvas = Canvas(result)
    canvas.drawBitmap(
        Bitmap.createScaledBitmap(scaledBitmap, width, height, false),
        0f, 0f, null
    )

    result
}

// Mirror Effect (Kaleidoscope)
suspend fun applyMirror(
    bitmap: Bitmap,
    mode: MirrorMode
): Bitmap = withContext(Dispatchers.Default) {
    val width = bitmap.width
    val height = bitmap.height
    val config = bitmap.config ?: Bitmap.Config.ARGB_8888

    val result = Bitmap.createBitmap(width, height, config)
    val canvas = Canvas(result)

    when (mode) {
        MirrorMode.HORIZONTAL -> {
            val matrix = Matrix()
            matrix.preScale(-1f, 1f)
            val flipped = Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true)
            canvas.drawBitmap(bitmap, 0f, 0f, null)
            canvas.drawBitmap(flipped, width / 2f, 0f, null)
        }
        MirrorMode.VERTICAL -> {
            val matrix = Matrix()
            matrix.preScale(1f, -1f)
            val flipped = Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true)
            canvas.drawBitmap(bitmap, 0f, 0f, null)
            canvas.drawBitmap(flipped, 0f, height / 2f, null)
        }
        MirrorMode.QUAD -> {
            val halfBitmap = Bitmap.createBitmap(bitmap, 0, 0, width / 2, height / 2)
            canvas.drawBitmap(halfBitmap, 0f, 0f, null)

            val matrixH = Matrix()
            matrixH.preScale(-1f, 1f)
            canvas.drawBitmap(
                Bitmap.createBitmap(halfBitmap, 0, 0, width / 2, height / 2, matrixH, true),
                width / 2f, 0f, null
            )

            val matrixV = Matrix()
            matrixV.preScale(1f, -1f)
            canvas.drawBitmap(
                Bitmap.createBitmap(halfBitmap, 0, 0, width / 2, height / 2, matrixV, true),
                0f, height / 2f, null
            )

            val matrixHV = Matrix()
            matrixHV.preScale(-1f, -1f)
            canvas.drawBitmap(
                Bitmap.createBitmap(halfBitmap, 0, 0, width / 2, height / 2, matrixHV, true),
                width / 2f, height / 2f, null
            )
        }
    }

    result
}

enum class MirrorMode {
    HORIZONTAL, VERTICAL, QUAD
}