package com.example.photoeditor.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.example.photoeditor.data.model.DrawPath

import kotlin.io.path.moveTo

class DrawingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paths = mutableListOf<DrawPath>()
    private var currentPath = Path()
    private var currentPaint = Paint().apply {
        isAntiAlias = true
        strokeWidth = 10f
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        color = Color.BLACK
    }

    private var drawColor = Color.BLACK
    private var strokeWidth = 10f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        for (drawPath in paths) {
            val paint = Paint().apply {
                isAntiAlias = true
                strokeWidth = drawPath.strokeWidth
                style = Paint.Style.STROKE
                strokeJoin = Paint.Join.ROUND
                strokeCap = Paint.Cap.ROUND
                color = drawPath.color
            }
            canvas.drawPath(drawPath.path, paint)
        }

        canvas.drawPath(currentPath, currentPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                currentPath.moveTo(x, y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                currentPath.lineTo(x, y)
            }
            MotionEvent.ACTION_UP -> {
                paths.add(DrawPath(Path(currentPath), drawColor, strokeWidth))
                currentPath.reset()
            }
        }

        invalidate()
        return true
    }

    fun setDrawColor(color: Int) {
        drawColor = color
        currentPaint.color = color
    }

    fun setStrokeWidth(width: Float) {
        strokeWidth = width
        currentPaint.strokeWidth = width
    }

    fun clearDrawing() {
        paths.clear()
        currentPath.reset()
        invalidate()
    }

    fun undo() {
        if (paths.isNotEmpty()) {
            paths.removeAt(paths.size - 1)
            invalidate()
        }
    }

    fun getBitmap(): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        draw(canvas)
        return bitmap
    }
}