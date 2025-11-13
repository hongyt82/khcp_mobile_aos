package com.procedure.mobile.common

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import com.procedure.mobile.data.DRAW_MODE
import com.procedure.mobile.databinding.FloatingDrawingToolbaxBinding

class FloatingDrawingToolbox @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private val binding = FloatingDrawingToolbaxBinding.inflate(LayoutInflater.from(context), this, true)
    lateinit var viewModel: FloatingDrawingToolboxViewModel

    private var thinknessModePen = 5
    private var thinknessModeHighlighter = 5
    private var colorModePen = Color.BLACK
    private var colorModeHighlighter = Color.YELLOW

    fun bindViewModel(owner: ViewModelStoreOwner, lifecycleOwner: LifecycleOwner) {
        viewModel = ViewModelProvider(owner)[FloatingDrawingToolboxViewModel::class.java]
        binding.viewModel = viewModel
        binding.lifecycleOwner = lifecycleOwner

        viewModel.penThickness.observe(lifecycleOwner) { thickness ->
            if(viewModel.drawMode.value == DRAW_MODE.pen){
                thinknessModePen = thickness
            } else if(viewModel.drawMode.value == DRAW_MODE.highlighter){
                thinknessModeHighlighter = thickness
            }
        }

        viewModel.penColor.observe(lifecycleOwner) { color ->
            if (viewModel.drawMode.value == DRAW_MODE.pen) {
                colorModePen = color
            }else if(viewModel.drawMode.value == DRAW_MODE.highlighter){
                colorModeHighlighter = color
            }
        }

        viewModel.drawMode.observe(lifecycleOwner) { mode ->
            if(mode == DRAW_MODE.pen){
                viewModel.penThickness.value = thinknessModePen
                viewModel.penColor.value = colorModePen
            } else if(mode == DRAW_MODE.highlighter){
                viewModel.penThickness.value = thinknessModeHighlighter
                viewModel.penColor.value = colorModeHighlighter
            }
        }
    }
}