package com.daon.pdf_frame.common

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import com.daon.pdf_frame.R
import com.daon.pdf_frame.data.LOG_NETWORK_STATUS
import com.daon.pdf_frame.data.NETWORK_STATUS
import com.daon.pdf_frame.databinding.ViewMenubarBinding


class MenuBarView  @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {
    private val binding = ViewMenubarBinding.inflate(LayoutInflater.from(context), this, true)
    lateinit var viewModel: MenuBarViewModel

    private var popupWindow: PopupWindow? = null

    fun bindViewModel(owner: ViewModelStoreOwner, lifecycleOwner: LifecycleOwner) {
        viewModel = ViewModelProvider(owner)[MenuBarViewModel::class.java]
        viewModel.context = context
        binding.viewModel = viewModel
        binding.lifecycleOwner = lifecycleOwner
        initControllers(lifecycleOwner)
    }

    fun initControllers(lifecycleOwner: LifecycleOwner){
        binding.ivNetworkStatus.visibility = GONE
        binding.etCurrentPage.addTextChangedListener(object : TextWatcher {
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
        viewModel.showBtnShowGroupBox.observe(lifecycleOwner){ show ->
            binding.btnShowGroupBox.visibility = if (show) VISIBLE else GONE
        }

        viewModel.networkSyncMode.observe(lifecycleOwner){ show ->
            binding.layoutNetworkSyncMode.visibility = if (show) VISIBLE else GONE
        }

        viewModel.drawingMode.observe(lifecycleOwner) { show ->
            binding.btnDrawingMode.visibility = if (show) GONE else VISIBLE
            binding.btnEditingMode.visibility = if (show) VISIBLE else GONE
        }

        viewModel.showBtnQRCode.observe(lifecycleOwner){ show ->
            binding.btnQRCode.visibility = if (show) VISIBLE else GONE
        }

        viewModel.sendQueueStatusResId.observe(lifecycleOwner){ resId ->
            binding.ivSendQueueStatus.setImageResource(resId)
        }
    }

    fun setNetworkStatus(status: NETWORK_STATUS){
        when (status) {
            NETWORK_STATUS.connected -> {
                //viewModel.networkStatusResId.value = 0
                binding.ivNetworkStatus.visibility = GONE
            }
            NETWORK_STATUS.disconnected -> {
                binding.ivNetworkStatus.visibility = VISIBLE
                //viewModel.networkStatusResId.value = R.drawable.ic_disconnect
            }
        }
    }

    fun setLogNetWorkStatus(status: LOG_NETWORK_STATUS){
        when (status) {
            LOG_NETWORK_STATUS.complated -> {
                viewModel.sendQueueStatusResId.value = R.drawable.ic_send_complated
            }
            LOG_NETWORK_STATUS.sending -> {
                viewModel.sendQueueStatusResId.value = R.drawable.ic_sending
            }
            LOG_NETWORK_STATUS.faileSend -> {
                viewModel.sendQueueStatusResId.value = R.drawable.ic_notsend
            }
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

    fun setBadgeSyncMamber(count:Int){
        binding.tvMemberBadge.visibility = if (count>0) VISIBLE else GONE
        binding.tvMemberBadge.text = "${count}"
    }

    fun showNetworkSyncMode(show:Boolean){
        viewModel.networkSyncMode.postValue(show)
    }

    fun showMemberPopup(userList: List<String>) {
        val anchor = binding.btnSyncMember

        // 이미 열려있으면 닫기
        if (popupWindow?.isShowing == true) {
            popupWindow?.dismiss()
            return
        }

        val view = LayoutInflater.from(context)
            .inflate(R.layout.view_sync_member_popup, null)

        val layoutUserList = view.findViewById<LinearLayout>(R.id.layoutUserList)

        userList.forEach { name ->
            val tv = TextView(context).apply {
                text = name
                textSize = 13f
                setPadding(0, 6, 0, 6)
            }
            layoutUserList.addView(tv)
        }

        popupWindow = PopupWindow(
            view,
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT,
            true // focusable
        ).apply {
            isOutsideTouchable = true
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }

        popupWindow?.showAsDropDown(anchor, -150, 10)
    }

    fun isSyncScroll(): Boolean {
        return binding.cbSyncScroll.isChecked
    }
}