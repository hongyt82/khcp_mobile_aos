package com.daon.pdf_frame.common

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.daon.pdf_frame.databinding.ViewAuditorBoxBinding
import com.daon.pdf_frame.interface_class.ChangeTextSizeFromPageSize
import com.daon.pdf_frame.interface_class.OverlayControl

class DO_EditableAuditorBox  @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : DO_EditableContainerView(context, attrs), OverlayControl, ChangeTextSizeFromPageSize {
    override lateinit var controlId: String
    override var isReadOnly: Boolean = false
    private var value:String = ""
    override val basePageHeight = 690f
    override val baseTextSize = 8f

    private lateinit var binding:ViewAuditorBoxBinding

    init {
        binding = ViewAuditorBoxBinding.inflate(
            LayoutInflater.from(context),
            this,
            true   // ⭐ 중요: attachToParent = true
        )

        initControllers()
    }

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

    private fun initControllers(){
        editableChangeSize = false

        binding.tvName.baseTextSize = baseTextSize
        binding.tvWPHP.baseTextSize = baseTextSize
        binding.tvConformance.baseTextSize = baseTextSize
        binding.tvDateTime.baseTextSize = baseTextSize
        binding.titleName.baseTextSize = baseTextSize
        binding.titleConformance.baseTextSize = baseTextSize
        binding.titleDateTime.baseTextSize = baseTextSize
    }

    override fun chageTextSize(pageHeightPx: Double) {
        binding.tvName.chageTextSize(pageHeightPx)
        binding.tvWPHP.chageTextSize(pageHeightPx)
        binding.tvConformance.chageTextSize(pageHeightPx)
        binding.tvDateTime.chageTextSize(pageHeightPx)
        binding.titleName.chageTextSize(pageHeightPx)
        binding.titleConformance.chageTextSize(pageHeightPx)
        binding.titleDateTime.chageTextSize(pageHeightPx)
    }
}