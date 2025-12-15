package com.example.kidslearning.ui.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs

/**
 * Enhanced Canvas View for kids with finger-friendly drawing
 * Features:
 * - Smooth stroke rendering
 * - Adjustable stroke width for kids
 * - Guide letter overlay
 * - Undo/redo support
 * - Color customization
 */
class DrawingCanvasView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paths = mutableListOf<DrawPath>()
    private var currentPath = Path()

    // Drawing paint with kid-friendly settings
    private val drawPaint = Paint().apply {
        isAntiAlias = true
        isDither = true
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        strokeWidth = dpToPx(12f) // Thick for kids
    }

    // Guide letter paint (transparent overlay)
    private val guidePaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
        textSize = dpToPx(200f)
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        alpha = 25 // Very subtle guide
    }

    // Touch properties
    private var lastX = 0f
    private var lastY = 0f
    private val touchTolerance = 4f

    // Customizable properties
    var drawColor: Int = Color.parseColor("#4A90E2")
        set(value) {
            field = value
            drawPaint.color = value
            invalidate()
        }

    var strokeWidth: Float = 12f
        set(value) {
            field = value
            drawPaint.strokeWidth = dpToPx(value)
            invalidate()
        }

    var guideLetter: String = ""
        set(value) {
            field = value
            invalidate()
        }

    var showGuide: Boolean = true
        set(value) {
            field = value
            invalidate()
        }

    // Callback for drawing events
    var onDrawingStarted: (() -> Unit)? = null
    var onDrawingEnded: (() -> Unit)? = null
    var onStrokeAdded: (() -> Unit)? = null

    data class DrawPath(
        val path: Path,
        val color: Int,
        val width: Float
    )

    init {
        setBackgroundColor(Color.WHITE)
        drawPaint.color = drawColor
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw guide letter (transparent)
        if (showGuide && guideLetter.isNotEmpty()) {
            drawGuideLetter(canvas)
        }

        // Draw all completed paths
        paths.forEach { drawPath ->
            drawPaint.color = drawPath.color
            drawPaint.strokeWidth = drawPath.width
            canvas.drawPath(drawPath.path, drawPaint)
        }

        // Draw current path being drawn
        drawPaint.color = drawColor
        drawPaint.strokeWidth = dpToPx(strokeWidth)
        canvas.drawPath(currentPath, drawPaint)
    }

    private fun drawGuideLetter(canvas: Canvas) {
        guidePaint.color = Color.GRAY
        guidePaint.alpha = 25

        val textBounds = Rect()
        guidePaint.getTextBounds(guideLetter, 0, guideLetter.length, textBounds)

        // Center the guide letter
        val x = (width - textBounds.width()) / 2f - textBounds.left
        val y = (height + textBounds.height()) / 2f - textBounds.bottom

        canvas.drawText(guideLetter, x, y, guidePaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                touchStart(x, y)
                onDrawingStarted?.invoke()
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                touchMove(x, y)
            }

            MotionEvent.ACTION_UP -> {
                touchUp()
                onDrawingEnded?.invoke()
                onStrokeAdded?.invoke()
            }
        }

        invalidate()
        return true
    }

    private fun touchStart(x: Float, y: Float) {
        currentPath.reset()
        currentPath.moveTo(x, y)
        lastX = x
        lastY = y
    }

    private fun touchMove(x: Float, y: Float) {
        val dx = abs(x - lastX)
        val dy = abs(y - lastY)

        if (dx >= touchTolerance || dy >= touchTolerance) {
            // Use quadratic bezier for smooth curves
            currentPath.quadTo(lastX, lastY, (x + lastX) / 2, (y + lastY) / 2)
            lastX = x
            lastY = y
        }
    }

    private fun touchUp() {
        currentPath.lineTo(lastX, lastY)

        // Save the current path
        paths.add(
            DrawPath(
                path = Path(currentPath),
                color = drawColor,
                width = dpToPx(strokeWidth)
            )
        )

        currentPath.reset()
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

    /**
     * Get number of strokes drawn
     */
    fun getStrokeCount(): Int {
        return paths.size
    }

    /**
     * Set guide letter size
     */
    fun setGuideLetterSize(sizeSp: Float) {
        guidePaint.textSize = dpToPx(sizeSp)
        invalidate()
    }

    /**
     * Get bitmap of current drawing
     */
    fun getDrawingBitmap(): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        draw(canvas)
        return bitmap
    }

    private fun dpToPx(dp: Float): Float {
        return dp * resources.displayMetrics.density
    }
}
