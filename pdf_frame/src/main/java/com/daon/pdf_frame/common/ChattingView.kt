package com.daon.pdf_frame.common

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.daon.pdf_frame.databinding.ViewChattingBinding


class ChattingView@JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    private val binding = ViewChattingBinding.inflate(LayoutInflater.from(context), this, true)
    private val viewModel = ChattingViewModel()

    init {
        binding.viewModel = viewModel

    }
}