package com.example.kidslearning.ui.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

/**
 * Custom View for letter tracing with touch drawing
 */
class DrawingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paths = mutableListOf<DrawPath>()
    private var currentPath = Path()
    private val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 12f
    }

    private val guidePaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
        textSize = 200f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        alpha = 20 // Very transparent for guide
    }

    var drawColor: Int = Color.parseColor("#F5A623")
        set(value) {
            field = value
            paint.color = value
            invalidate()
        }

    var guideLetter: String = ""
        set(value) {
            field = value
            invalidate()
        }

    private var lastX = 0f
    private var lastY = 0f

    data class DrawPath(
        val path: Path,
        val color: Int
    )

    init {
        setBackgroundColor(Color.WHITE)
        paint.color = drawColor
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw guide letter (transparent)
        if (guideLetter.isNotEmpty()) {
            guidePaint.color = Color.BLACK
            guidePaint.alpha = 20
            val textBounds = Rect()
            guidePaint.getTextBounds(guideLetter, 0, guideLetter.length, textBounds)
            val x = (width - textBounds.width()) / 2f - textBounds.left
            val y = (height + textBounds.height()) / 2f - textBounds.bottom
            canvas.drawText(guideLetter, x, y, guidePaint)
        }

        // Draw all completed paths
        paths.forEach { drawPath ->
            paint.color = drawPath.color
            canvas.drawPath(drawPath.path, paint)
        }

        // Draw current path
        paint.color = drawColor
        canvas.drawPath(currentPath, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                currentPath.moveTo(x, y)
                lastX = x
                lastY = y
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                currentPath.quadTo(lastX, lastY, (x + lastX) / 2, (y + lastY) / 2)
                lastX = x
                lastY = y
                invalidate()
            }

            MotionEvent.ACTION_UP -> {
                currentPath.lineTo(x, y)
                paths.add(DrawPath(Path(currentPath), drawColor))
                currentPath.reset()
                invalidate()
            }
        }
        return true
    }

    /**
     * Clear all drawings
     */
    fun clearCanvas() {
        paths.clear()
        currentPath.reset()
        invalidate()
    }

    /**
     * Undo last stroke
     */
    fun undoLastStroke() {
        if (paths.isNotEmpty()) {
            paths.removeAt(paths.size - 1)
            invalidate()
        }
    }

    /**
     * Check if there are any drawings
     */
    fun hasDrawing(): Boolean {
        return paths.isNotEmpty()
    }
}
