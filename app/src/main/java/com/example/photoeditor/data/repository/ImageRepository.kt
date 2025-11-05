package com.example.photoeditor.data.repository


import android.content.ContentValues
import android.content.Context
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import com.example.photoeditor.data.model.FilterType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

class ImageRepository(private val context: Context) {

    suspend fun loadImage(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        try {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun applyFilter(bitmap: Bitmap, filter: FilterType, intensity: Float): Bitmap =
        withContext(Dispatchers.Default) {
            when (filter) {
                FilterType.NONE -> bitmap
                FilterType.GRAYSCALE -> applyGrayscale(bitmap, intensity)
                FilterType.SEPIA -> applySepia(bitmap, intensity)
                FilterType.BRIGHTNESS -> adjustBrightness(bitmap, intensity)
                FilterType.CONTRAST -> adjustContrast(bitmap, intensity)
                FilterType.SATURATION -> adjustSaturation(bitmap, intensity)
                FilterType.BLUR -> applyBlur(bitmap, intensity)
                FilterType.SHARPEN -> applySharpen(bitmap, intensity)
                FilterType.VINTAGE -> applyVintage(bitmap, intensity)
                FilterType.COOL -> applyCoolFilter(bitmap, intensity)
                FilterType.WARM -> applyWarmFilter(bitmap, intensity)
                FilterType.NOIR -> applyNoir(bitmap, intensity)
                FilterType.VIVID -> applyVivid(bitmap, intensity)            }
        }

    private fun applyNoir(bitmap: Bitmap, intensity: Float): Bitmap {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888
        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
        val canvas = Canvas(result)
        val paint = Paint()
        val matrix = ColorMatrix().apply {
            setSaturation(0f)
            val scale = 1f + intensity
            val contrastMatrix = ColorMatrix(
                floatArrayOf(
                    scale, 0f, 0f, 0f, 0f,
                    0f, scale, 0f, 0f, 0f,
                    0f, 0f, scale, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            postConcat(contrastMatrix)
        }
        paint.colorFilter = ColorMatrixColorFilter(matrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return result
    }

    private fun applyVivid(bitmap: Bitmap, intensity: Float): Bitmap {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888
        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
        val canvas = Canvas(result)
        val paint = Paint()
        val matrix = ColorMatrix().apply {
            setSaturation(1f + intensity)
        }
        paint.colorFilter = ColorMatrixColorFilter(matrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return result
    }

    private fun applyGrayscale(bitmap: Bitmap, intensity: Float): Bitmap {
        val congfig = bitmap.config ?: Bitmap.Config.ARGB_8888
        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, congfig)
        val canvas = Canvas(result)
        val paint = Paint()
        val colorMatrix = ColorMatrix()
        colorMatrix.setSaturation(1 - intensity)
        paint.colorFilter = ColorMatrixColorFilter(colorMatrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return result
    }

    private fun applySepia(bitmap: Bitmap, intensity: Float): Bitmap {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888
        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
        val canvas = Canvas(result)
        val paint = Paint()
        val matrix = ColorMatrix()
        matrix.set(floatArrayOf(
            0.393f * intensity + (1 - intensity), 0.769f * intensity, 0.189f * intensity, 0f, 0f,
            0.349f * intensity, 0.686f * intensity + (1 - intensity), 0.168f * intensity, 0f, 0f,
            0.272f * intensity, 0.534f * intensity, 0.131f * intensity + (1 - intensity), 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        ))
        paint.colorFilter = ColorMatrixColorFilter(matrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return result
    }

    private fun adjustBrightness(bitmap: Bitmap, brightness: Float): Bitmap {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888
        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
        val canvas = Canvas(result)
        val paint = Paint()
        val matrix = ColorMatrix()
        val value = (brightness - 1f) * 255
        matrix.set(floatArrayOf(
            1f, 0f, 0f, 0f, value,
            0f, 1f, 0f, 0f, value,
            0f, 0f, 1f, 0f, value,
            0f, 0f, 0f, 1f, 0f
        ))
        paint.colorFilter = ColorMatrixColorFilter(matrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return result
    }

    private fun adjustContrast(bitmap: Bitmap, contrast: Float): Bitmap {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888
        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
        val canvas = Canvas(result)
        val paint = Paint()
        val matrix = ColorMatrix()
        val scale = contrast
        val translate = (1f - scale) / 2f * 255
        matrix.set(floatArrayOf(
            scale, 0f, 0f, 0f, translate,
            0f, scale, 0f, 0f, translate,
            0f, 0f, scale, 0f, translate,
            0f, 0f, 0f, 1f, 0f
        ))
        paint.colorFilter = ColorMatrixColorFilter(matrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return result
    }

    private fun adjustSaturation(bitmap: Bitmap, saturation: Float): Bitmap {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888
        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
        val canvas = Canvas(result)
        val paint = Paint()
        val matrix = ColorMatrix()
        matrix.setSaturation(saturation)
        paint.colorFilter = ColorMatrixColorFilter(matrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return result
    }

    @Suppress("DEPRECATION")
    private fun applyBlur(bitmap: Bitmap, radius: Float): Bitmap {
        val safeRadius = radius.coerceIn(0f, 25f)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+ uses RenderEffect API
            val render = Bitmap.createBitmap(bitmap.width, bitmap.height, bitmap.config ?: Bitmap.Config.ARGB_8888)
            val canvas = Canvas(render)
            canvas.drawBitmap(bitmap, 0f, 0f, null)

            val blurEffect = android.graphics.RenderEffect.createBlurEffect(
                safeRadius,
                safeRadius,
                android.graphics.Shader.TileMode.CLAMP
            )
            val paint = Paint().apply {
                // This is available only in Android 12+ (API 31+)
//                this.setRenderEffect(blurEffect)
            }

            val output = Bitmap.createBitmap(bitmap.width, bitmap.height, bitmap.config ?: Bitmap.Config.ARGB_8888)
            val outCanvas = Canvas(output)
            outCanvas.drawBitmap(render, 0f, 0f, paint)
            output
        } else {
            // Fallback for Android < 12
            val config = bitmap.config ?: Bitmap.Config.ARGB_8888
            val result = bitmap.copy(config, true)
            val rs = RenderScript.create(context)
            val input = Allocation.createFromBitmap(rs, bitmap)
            val output = Allocation.createFromBitmap(rs, result)
            val script = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs))
            script.setRadius(safeRadius)
            script.setInput(input)
            script.forEach(output)
            output.copyTo(result)
            rs.destroy()
            result
        }
    }

    private fun applySharpen(bitmap: Bitmap, intensity: Float): Bitmap {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888

        val result = bitmap.copy(config, true)
        val kernel = floatArrayOf(
            0f, -intensity, 0f,
            -intensity, 1 + 4 * intensity, -intensity,
            0f, -intensity, 0f
        )
        return applyConvolution(bitmap, kernel)
    }

    private fun applyVintage(bitmap: Bitmap, intensity: Float): Bitmap {
        val sepia = applySepia(bitmap, intensity * 0.5f)
        return adjustContrast(sepia, 1.2f)
    }

    private fun applyCoolFilter(bitmap: Bitmap, intensity: Float): Bitmap {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888

        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
        val canvas = Canvas(result)
        val paint = Paint()
        val matrix = ColorMatrix()
        matrix.set(floatArrayOf(
            1f, 0f, 0f, 0f, -intensity * 20,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, intensity * 20,
            0f, 0f, 0f, 1f, 0f
        ))
        paint.colorFilter = ColorMatrixColorFilter(matrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return result
    }

    private fun applyWarmFilter(bitmap: Bitmap, intensity: Float): Bitmap {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888

        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
        val canvas = Canvas(result)
        val paint = Paint()
        val matrix = ColorMatrix()
        matrix.set(floatArrayOf(
            1f, 0f, 0f, 0f, intensity * 20,
            0f, 1f, 0f, 0f, intensity * 10,
            0f, 0f, 1f, 0f, -intensity * 20,
            0f, 0f, 0f, 1f, 0f
        ))
        paint.colorFilter = ColorMatrixColorFilter(matrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return result
    }

    private fun applyConvolution(bitmap: Bitmap, kernel: FloatArray): Bitmap {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888
        val result = bitmap.copy(config, true)
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                var r = 0f; var g = 0f; var b = 0f
                var kIndex = 0
                for (ky in -1..1) {
                    for (kx in -1..1) {
                        val pixel = pixels[(y + ky) * width + (x + kx)]
                        r += Color.red(pixel) * kernel[kIndex]
                        g += Color.green(pixel) * kernel[kIndex]
                        b += Color.blue(pixel) * kernel[kIndex]
                        kIndex++
                    }
                }
                pixels[y * width + x] = Color.rgb(
                    r.coerceIn(0f, 255f).toInt(),
                    g.coerceIn(0f, 255f).toInt(),
                    b.coerceIn(0f, 255f).toInt()
                )
            }
        }
        result.setPixels(pixels, 0, width, 0, 0, width, height)
        return result
    }

    suspend fun rotateImage(bitmap: Bitmap, degrees: Float): Bitmap =
        withContext(Dispatchers.Default) {
            val matrix = Matrix()
            matrix.postRotate(degrees)
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }

    suspend fun flipImage(bitmap: Bitmap, horizontal: Boolean, vertical: Boolean): Bitmap =
        withContext(Dispatchers.Default) {
            val matrix = Matrix()
            matrix.preScale(
                if (horizontal) -1f else 1f,
                if (vertical) -1f else 1f
            )
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }

    suspend fun cropImage(bitmap: Bitmap, rect: Rect): Bitmap =
        withContext(Dispatchers.Default) {
            Bitmap.createBitmap(bitmap, rect.left, rect.top, rect.width(), rect.height())
        }

    suspend fun saveImageToMediaStore(bitmap: Bitmap, displayName: String): Uri? =
        withContext(Dispatchers.IO) {
            try {
                val filename = "$displayName.jpg"
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "DCIM/PhotoEditor")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val item = resolver.insert(collection, values) ?: return@withContext null
                resolver.openOutputStream(item).use { out ->
                    if (out == null) return@withContext null
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(item, values, null, null)
                item
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

    suspend fun addTextToImage(bitmap: Bitmap, overlay: com.example.photoeditor.data.model.TextOverlay): Bitmap =
        withContext(Dispatchers.Default) {
            val config = bitmap.config ?: Bitmap.Config.ARGB_8888
            val result = bitmap.copy(config, true)
            val canvas = Canvas(result)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = overlay.color
                textSize = overlay.size
                style = Paint.Style.FILL
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(overlay.text, overlay.x, overlay.y, paint)
            result
        }

    suspend fun applyVignette(bitmap: Bitmap, intensity: Float): Bitmap =
        withContext(Dispatchers.Default) {
            val config = bitmap.config ?: Bitmap.Config.ARGB_8888
            val result = bitmap.copy(config, true)
            val canvas = Canvas(result)

            val width = bitmap.width.toFloat()
            val height = bitmap.height.toFloat()
            val radius = (width.coerceAtLeast(height)) / 1.2f

            val gradient = RadialGradient(
                width / 2,
                height / 2,
                radius,
                intArrayOf(0x00000000, 0xFF000000.toInt()),
                floatArrayOf(1 - intensity, 1f),
                Shader.TileMode.CLAMP
            )

            val paint = Paint().apply {
                isAntiAlias = true
                shader = gradient
            }

            canvas.drawRect(0f, 0f, width, height, paint)
            result
        }

    suspend fun adjustTemperature(bitmap: Bitmap, temperature: Float): Bitmap =
        withContext(Dispatchers.Default) {
            val config = bitmap.config ?: Bitmap.Config.ARGB_8888
            val result = Bitmap.createBitmap(bitmap.width, bitmap.height, config)
            val canvas = Canvas(result)
            val paint = Paint()
            val matrix = ColorMatrix()

            // Positive = warm, Negative = cool
            val red = 1f + (temperature * 0.1f)
            val blue = 1f - (temperature * 0.1f)

            matrix.set(floatArrayOf(
                red, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, blue, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ))

            paint.colorFilter = ColorMatrixColorFilter(matrix)
            canvas.drawBitmap(bitmap, 0f, 0f, paint)
            result
        }

    suspend fun resizeImage(bitmap: Bitmap, newWidth: Int, newHeight: Int): Bitmap =
        withContext(Dispatchers.Default) {
            Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
        }

    suspend fun addBorderToImage(bitmap: Bitmap, borderWidth: Int, borderColor: Int): Bitmap =
        withContext(Dispatchers.Default) {
            val newWidth = bitmap.width + borderWidth * 2
            val newHeight = bitmap.height + borderWidth * 2
            val config = bitmap.config ?: Bitmap.Config.ARGB_8888
            val result = Bitmap.createBitmap(newWidth, newHeight, config)
            val canvas = Canvas(result)
            val paint = Paint()

            // Draw border background
            paint.color = borderColor
            canvas.drawRect(0f, 0f, newWidth.toFloat(), newHeight.toFloat(), paint)

            // Draw original image in center
            canvas.drawBitmap(bitmap, borderWidth.toFloat(), borderWidth.toFloat(), null)
            result
        }

}
