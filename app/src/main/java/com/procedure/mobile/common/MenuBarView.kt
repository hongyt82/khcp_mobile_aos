package com.procedure.mobile.common

import android.content.Context
import android.text.Editable
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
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
        initControllers()
    }

    fun initControllers(){
        binding.etCurrentPage.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // 현재 값이 비어있지 않으면 그 값을 저장해둠
                if (!s.isNullOrEmpty()) {
                }
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {}
        })
        binding.etCurrentPage.setOnEditorActionListener { v, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_DONE ||
                actionId == EditorInfo.IME_ACTION_GO ||
                (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            ) {
                if (v.text.isEmpty()) {
                    v.text = viewModel.lastCurPageNumber
                } else {
                    viewModel.sendEventPageNumChange(v.text.toString().toInt())
                }

                val imm = binding.etCurrentPage.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(binding.etCurrentPage.windowToken, 0)

                v.clearFocus()

                true // 이벤트 소비
            } else {
                false
            }
        }
    }

    fun setPageTotalCount(totalCount:Int){
        viewModel.setPageTotalCount(totalCount)
    }

    fun setCurrentPageNumber(pageNumber:String){
        viewModel.setCurrentPageNumber(pageNumber)
    }
}