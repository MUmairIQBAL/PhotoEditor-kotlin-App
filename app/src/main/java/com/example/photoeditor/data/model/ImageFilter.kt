package com.example.photoeditor.data.model

enum class FilterType {
    NONE, GRAYSCALE, SEPIA, BRIGHTNESS, CONTRAST, SATURATION,
    BLUR, SHARPEN, VINTAGE, COOL, WARM, NOIR, VIVID
}

data class ImageFilter(
    val type: FilterType,
    val name: String,
    val intensity: Float = 1.0f
)
