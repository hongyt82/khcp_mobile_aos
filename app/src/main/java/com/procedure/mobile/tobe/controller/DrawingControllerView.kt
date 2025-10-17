package com.procedure.mobile.tobe.controller

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class DrawingControllerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var currentPath = Path()
    private var currentPaint = Paint()
    val paths = mutableListOf<Pair<Path, Paint>>()
    val redoPaths = mutableListOf<Pair<Path, Paint>>()

    private var transformMatrix: Matrix? = null // 외부 Matrix 적용용

    var doEditing:Boolean = false
        private set(value) {
            field = value
        }

    init {
        setupPaint()
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    private fun setupPaint() {
        currentPaint = Paint().apply {
            color = Color.BLACK
            strokeWidth = 5f
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }
    }

    fun setColor(color: Int) {
        currentPaint.color = color
        currentPaint.xfermode = null
    }

    fun setThickness(thickness: Float) {
        currentPaint.strokeWidth = thickness
    }

    fun useEraser() {
        currentPaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }

    fun usePen() {
        currentPaint.xfermode = null
    }

    fun clearCanvas():Boolean {
        if (paths.isNotEmpty() || redoPaths.isNotEmpty()) {
            doEditing = true
            paths.clear()
            redoPaths.clear()
            invalidate()
            return true
        }
        return false
    }

    fun undo():Boolean {
        if (paths.isNotEmpty()) {
            doEditing = true
            redoPaths.add(paths.removeLast())
            invalidate()
            return  true
        }
        return false
    }

    fun redo():Boolean {
        if (redoPaths.isNotEmpty()) {
            doEditing = true
            paths.add(redoPaths.removeLast())
            invalidate()
            return  true
        }
        return false
    }

    fun setPathsAndRedoPaths(paths: List<Pair<Path, Paint>>?, redoPaths: List<Pair<Path, Paint>>?){
        this.paths.clear()
        if (paths!=null) {
            this.paths.addAll(paths)
        }
        if (redoPaths!=null) {
            this.redoPaths.addAll(redoPaths)
        }

        if (paths != null || redoPaths != null) invalidate()
    }

    /** 외부에서 Matrix 적용 */
    fun setMatrix(matrix: Matrix) {
        transformMatrix = Matrix(matrix)
        invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false

        doEditing = true

        val invMatrix = Matrix()
        transformMatrix?.invert(invMatrix)
        val touchPoint = floatArrayOf(event.x, event.y)
        invMatrix.mapPoints(touchPoint)

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                redoPaths.clear()
                currentPath = Path().apply { moveTo(touchPoint[0], touchPoint[1]) }
                paths.add(Pair(currentPath, Paint(currentPaint)))
            }
            MotionEvent.ACTION_MOVE -> {
                currentPath.lineTo(touchPoint[0], touchPoint[1])
            }
        }
        invalidate()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        transformMatrix?.let { canvas.concat(it) }
        paths.forEach { (path, paint) ->
            canvas.drawPath(path, paint)
        }
    }
}
