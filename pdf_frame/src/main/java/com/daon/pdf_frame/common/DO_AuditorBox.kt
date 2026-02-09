package com.daon.pdf_frame.common

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import com.daon.pdf_frame.interface_class.OverlayControl

class DO_AuditorBox  @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs), OverlayControl {
    override lateinit var controlId: String
    override var isReadOnly: Boolean = false
    private var value:String = ""

    fun bind(controlId: String) {
        this.controlId = controlId
    }

    override fun getValue(): String = value

    override fun setValue(value: String) {
        this.value = value
    }

    override fun reset() {
        value = ""
    }
}