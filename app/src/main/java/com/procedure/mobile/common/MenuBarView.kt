package com.procedure.mobile.common

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import com.procedure.mobile.databinding.ViewMenubarBinding

class MenuBarView  @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {
    private val binding = ViewMenubarBinding.inflate(LayoutInflater.from(context), this, true)

    lateinit var viewModel: MenuBarViewModel

    fun bindViewModel(owner: ViewModelStoreOwner, lifecycleOwner: LifecycleOwner) {
        viewModel = ViewModelProvider(owner)[MenuBarViewModel::class.java]
        binding.viewModel = viewModel
        binding.lifecycleOwner = lifecycleOwner
    }
}