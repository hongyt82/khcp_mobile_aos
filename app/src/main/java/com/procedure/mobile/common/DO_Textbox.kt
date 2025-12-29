package com.procedure.mobile.common

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView

class DO_Textbox  @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr){

    init {
        includeFontPadding = false
        textSize = 23f
        setLineSpacing(0f, 1.0f)
    }
}