package com.daon.pdf_frame.common

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import com.daon.pdf_frame.databinding.ViewMenubarRightBinding

class RightMenuBarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {
    private val binding = ViewMenubarRightBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        initCtrl()
    }

    private fun initCtrl() {

    }
}