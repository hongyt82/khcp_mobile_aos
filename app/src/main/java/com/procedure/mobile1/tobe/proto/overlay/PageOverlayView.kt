package com.procedure.mobile1.tobe.proto.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

/**
 * 페이지 1개당 올라가는 오버레이. 터치한 점을 임시로 그려 시각확인.
 * 실제 앱에서는 서명/도형/선택 영역 등을 여기에 확장.
 */
class PageOverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    data class Dot(val x: Float, val y: Float)

    private val dots = mutableListOf<Dot>()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        strokeWidth = 6f
        color = Color.RED
    }

    var onPoint: ((x: Float, y: Float) -> Unit)? = null

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                dots += Dot(event.x, event.y)
                onPoint?.invoke(event.x, event.y)
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        dots.forEach { canvas.drawCircle(it.x, it.y, 6f, p) }
    }

    fun clear() {
        dots.clear()
        invalidate()
    }
}
