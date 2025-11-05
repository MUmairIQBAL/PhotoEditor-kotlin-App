package com.example.photoeditor.data.model

import android.graphics.Path


data class DrawPath(
    val path: Path,
    val color: Int,
    val strokeWidth: Float
)