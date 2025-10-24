package com.procedure.mobile.tobe.controller

import android.content.Context
import android.content.res.Configuration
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
    private val pathsBase = mutableListOf<Pair<Path, Paint>>()
    private val redoPathsBase = mutableListOf<Pair<Path, Paint>>()
    private val paths = mutableListOf<Pair<Path, Paint>>()
    private val redoPaths = mutableListOf<Pair<Path, Paint>>()
    private var basePageWidth:Float = 0f  //공통 기준 크기
    private var basePageHeight:Float = 0f //공통 기준 크기

    private var transformMatrix: Matrix? = null // 외부 Matrix 적용용

    var doEditing:Boolean = false
        private set(value) {
            field = value
        }

    init {
        setupPaint()
        setLayerType(LAYER_TYPE_HARDWARE, null)
    }

    fun setBasePageSize(width:Float, height:Float){
        basePageWidth = width
        basePageHeight = height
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
        this.pathsBase.clear()
        this.redoPathsBase.clear()
        this.redoPaths.clear()
        this.paths.clear()
        if (paths!=null) {
            this.pathsBase.addAll(paths)
            this.paths.addAll(paths.toView())
        }

        if (redoPaths!=null) {
            this.redoPaths.addAll(redoPaths)
            this.redoPaths.addAll(redoPaths.toView())
        }

        if (paths != null || redoPaths != null) invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        if (w > 0 && h > 0) {
            if (pathsBase.isNotEmpty() && paths.isEmpty()) {
                paths.addAll(pathsBase.toView())
            }
            if (redoPathsBase.isNotEmpty() && redoPaths.isEmpty()) {
                redoPaths.addAll(redoPathsBase.toView())
            }
        }
    }

    fun getPaths():List<Pair<Path, Paint>>{
        return paths.toModel()
    }

    fun getRedoPaths():List<Pair<Path, Paint>>{
        return redoPaths.toModel()
    }

    private fun List<Pair<Path, Paint>>.toView():List<Pair<Path, Paint>>{
        val currentWidth = this@DrawingControllerView.width
        val currentHeight = this@DrawingControllerView.height

        if (currentWidth == 0 || currentHeight == 0) return emptyList()

        // 비율 계산
        val scaleX = currentWidth / basePageWidth
        val scaleY = currentHeight / basePageHeight
        val avgScale = (scaleX + scaleY) / 2f   // 선 두께용 평균 비율

        // 변환된 리스트 생성
        return this.map { (path, paint) ->
            val newPath = Path(path) // 원본 Path 복사
            val matrix = Matrix().apply {
                setScale(scaleX, scaleY)
            }
            newPath.transform(matrix)

            // Paint 복제 및 선 두께 스케일링
            val newPaint = Paint(paint).apply {
                strokeWidth = paint.strokeWidth * avgScale
            }

            newPath to newPaint
        }
    }

    private fun List<Pair<Path, Paint>>.toModel():List<Pair<Path, Paint>>{
        val currentWidth = this@DrawingControllerView.width
        val currentHeight = this@DrawingControllerView.height

        if (currentWidth == 0 || currentHeight == 0) return emptyList()

        val scaleX = basePageWidth / currentWidth
        val scaleY = basePageHeight / currentHeight
        val avgScale = (scaleX + scaleY) / 2f   // strokeWidth용 평균 스케일

        return this.map { (path, paint) ->
            val newPath = Path(path)
            val matrix = Matrix().apply {
                setScale(scaleX, scaleY)
            }
            newPath.transform(matrix)

            val newPaint = Paint(paint).apply {
                strokeWidth = paint.strokeWidth * avgScale
            }

            newPath to newPaint
        }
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
