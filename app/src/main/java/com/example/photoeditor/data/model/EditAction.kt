package com.example.photoeditor.data.model

import android.graphics.Bitmap

data class EditAction(
    val bitmap: Bitmap?,
    val filter: ImageFilter?,
    val rotation: Float = 0f,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false
)