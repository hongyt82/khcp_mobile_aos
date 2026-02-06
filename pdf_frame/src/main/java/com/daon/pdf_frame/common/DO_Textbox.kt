package com.daon.pdf_frame.common

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView

class DO_Textbox  @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : BaseTextView(context, attrs, defStyleAttr){
    var ctrlType : DO_TEXTBOX_TYPE = DO_TEXTBOX_TYPE.nomal
        set(value) {
            field = value
            isSingleLine = value != DO_TEXTBOX_TYPE.multiline
            maxLines = if (value == DO_TEXTBOX_TYPE.multiline) Int.MAX_VALUE else 1

            inputType = if (value == DO_TEXTBOX_TYPE.number) {
                android.text.InputType.TYPE_CLASS_NUMBER
            } else {
                android.text.InputType.TYPE_CLASS_TEXT
            }
        }
}

enum class DO_TEXTBOX_TYPE {
    nomal,
    number,
    unsing,
    multiline,
    username,
    verifier
}

