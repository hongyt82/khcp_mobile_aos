package com.procedure.mobile.tobe.controller

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class DrawingControllerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var currentPath = Path()
    private var currentPaint = Paint()
    private val paths = mutableListOf<Pair<Path, Paint>>()      // 현재까지의 선들
    private val redoPaths = mutableListOf<Pair<Path, Paint>>()  // 되돌린 선들 (redo용)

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

    /** 색상 변경 */
    fun setColor(color: Int) {
        currentPaint.color = color
        currentPaint.xfermode = null
    }

    /** 선 굵기 변경 */
    fun setThickness(thickness: Float) {
        currentPaint.strokeWidth = thickness
    }

    /** 지우개 모드 */
    fun useEraser() {
        currentPaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }

    /** 펜 모드 */
    fun usePen() {
        currentPaint.xfermode = null
    }

    /** 전체 지우기 */
    fun clearCanvas() {
        paths.clear()
        redoPaths.clear()
        invalidate()
    }

    fun setPathsAndRedo(inPaths: List<Pair<Path, Paint>>, inRedoPaths: List<Pair<Path, Paint>>) {
        paths.clear()
        redoPaths.clear()
        paths.addAll(inPaths)
        redoPaths.addAll(inRedoPaths)
        invalidate()
    }

    fun getPaths() : List<Pair<Path, Paint>> {
        return paths
    }

    fun getRedoPaths(): List<Pair<Path, Paint>> {
        return redoPaths
    }

    /** Undo (마지막 선 되돌리기) */
    fun undo() {
        if (paths.isNotEmpty()) {
            redoPaths.add(paths.removeLast())
            invalidate()
        }
    }

    /** Redo (되돌린 선 다시 복원) */
    fun redo() {
        if (redoPaths.isNotEmpty()) {
            paths.add(redoPaths.removeLast())
            invalidate()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                // 새로 그리기 시작하면 redo 히스토리 삭제
                redoPaths.clear()

                currentPath = Path().apply {
                    moveTo(event.x, event.y)
                }
                paths.add(Pair(currentPath, Paint(currentPaint)))
            }

            MotionEvent.ACTION_MOVE -> {
                currentPath.lineTo(event.x, event.y)
            }
        }

        invalidate()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paths.forEach { (path, paint) ->
            canvas.drawPath(path, paint)
        }
    }
}