package com.daon.pdf_frame.common

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.widget.Button
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import com.daon.pdf_frame.R


class DO_ButtonInDialogGroup(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.checkboxStyle
) : AppCompatButton(context, attrs, defStyleAttr) {
    var ctrlid:String? = null
    var ctrlValue:String? = null

    init {
        gravity = Gravity.CENTER
        setBackgroundResource(R.drawable.dialog_group_button_bg)
        setTextColor(
            ContextCompat.getColorStateList(
                context,
                R.color.dialog_group_button_textcolor
            )
        )
    }

    override fun performClick(): Boolean {
        isSelected = !isSelected
        refreshDrawableState()
        return super.performClick()
    }
}

