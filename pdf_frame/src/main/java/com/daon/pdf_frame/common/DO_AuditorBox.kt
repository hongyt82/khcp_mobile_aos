package com.daon.pdf_frame.common

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.translation.ViewTranslationRequest
import android.widget.FrameLayout
import androidx.databinding.DataBindingUtil
import com.daon.pdf_frame.R
import com.daon.pdf_frame.databinding.ViewAuditorBoxBinding
import com.daon.pdf_frame.interface_class.OverlayControl
import java.util.function.Consumer

class DO_AuditorBox  @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs), OverlayControl {
    override lateinit var controlId: String
    override var isReadOnly: Boolean = false
    private var value:String = ""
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
        binding.tvWPHP.setOnClickListener {

        }

        binding.tvDateTime.setOnClickListener {

        }

        binding.tvName.setOnClickListener {

        }

        binding.tvConformance.setOnClickListener {

        }
    }
}