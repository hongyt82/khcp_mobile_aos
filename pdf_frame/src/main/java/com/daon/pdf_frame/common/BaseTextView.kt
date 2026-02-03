package com.daon.pdf_frame.common

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import androidx.appcompat.widget.AppCompatTextView

open class BaseTextView  @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr){
    protected val baseTextSizeSP = 20f

    init {
        includeFontPadding = false
        setTextSize(TypedValue.COMPLEX_UNIT_SP, baseTextSizeSP)
        setLineSpacing(0f, 1.0f)

        //isSingleLine = true // multiline 아닌 경우
        //maxLines = 1
    }

}