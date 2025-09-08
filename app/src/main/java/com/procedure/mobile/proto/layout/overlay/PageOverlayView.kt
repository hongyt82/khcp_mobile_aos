package com.procedure.mobile.proto.layout.overlay

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.widget.FrameLayout

class PageOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    init {
        setBackgroundColor(Color.parseColor("#33FF0000")) // 반투명 빨강 (확인용)
    }
}