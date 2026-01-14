package com.procedure.mobile.common

import android.content.Context
import android.text.Editable
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import com.procedure.mobile.R
import com.procedure.mobile.data.GlobalData
import com.procedure.mobile.data.NetworkMonitor
import com.procedure.mobile.databinding.ViewMenubarBinding
import com.procedure.mobile.network.SendQueueManager

class MenuBarView  @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {
    private val binding = ViewMenubarBinding.inflate(LayoutInflater.from(context), this, true)
    lateinit var viewModel: MenuBarViewModel

    fun bindViewModel(owner: ViewModelStoreOwner, lifecycleOwner: LifecycleOwner) {
        viewModel = ViewModelProvider(owner)[MenuBarViewModel::class.java]
        viewModel.context = context
        binding.viewModel = viewModel
        binding.lifecycleOwner = lifecycleOwner
        initControllers(lifecycleOwner)
    }

    fun initControllers(lifecycleOwner: LifecycleOwner){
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

        NetworkMonitor.changeNetworkStatus.observe(lifecycleOwner) { status ->
            when (status) {
                NetworkMonitor.NETWORK_STATUS.connected -> {
                    //viewModel.networkStatusResId.value = 0
                    binding.ivNetworkStatus.visibility = GONE
                }
                NetworkMonitor.NETWORK_STATUS.disconnected -> {
                    binding.ivNetworkStatus.visibility = VISIBLE
                    //viewModel.networkStatusResId.value = R.drawable.ic_disconnect
                }
            }
        }

        SendQueueManager.chageSendQueueStatus.observe(lifecycleOwner) { status ->
            when (status) {
                SendQueueManager.SEND_QUEUE_STATUS.done ->{
                    viewModel.sendQueueStatusResId.value = R.drawable.ic_send_complated
                }
                SendQueueManager.SEND_QUEUE_STATUS.sending -> {
                    viewModel.sendQueueStatusResId.value = R.drawable.ic_sending
                }
                else -> {
                    viewModel.sendQueueStatusResId.value = R.drawable.ic_notsend
                }
            }
        }

        GlobalData.networkStatusResource.observe(lifecycleOwner) { res ->
            viewModel.networkStatusResId.postValue(res)
        }
    }

    fun setPageTotalCount(totalCount:Int){
        viewModel.setPageTotalCount(totalCount)
    }

    fun setCurrentPageNumber(pageNumber:String, showBtnShowGroupBox: Boolean = false, showBtnQRCode: Boolean = false){
        viewModel.setCurrentPageNumber(pageNumber)
        viewModel.showBtnShowGroupBox.postValue(showBtnShowGroupBox)
        viewModel.showBtnQRCode.postValue(showBtnQRCode)
    }

    fun showEditPageButton(visiable: Boolean) {
        if (visiable) {
            binding.btnEditPage.visibility = VISIBLE
        } else {
            binding.btnEditPage.visibility = GONE
        }
    }
}