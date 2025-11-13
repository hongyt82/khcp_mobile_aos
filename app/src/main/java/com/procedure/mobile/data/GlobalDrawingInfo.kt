package com.procedure.mobile.data

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.lifecycle.MutableLiveData

class GlobalDrawingInfo {
    val enableDrawing = MutableLiveData<Boolean>(false)
    val drawingMode = MutableLiveData<DRAW_MODE>(DRAW_MODE.pen)
    val color = MutableLiveData<Int>(Color.BLACK)
    val thickness = MutableLiveData<Float>(5f)
}