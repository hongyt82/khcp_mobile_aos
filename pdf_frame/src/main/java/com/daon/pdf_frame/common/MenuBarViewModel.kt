package com.daon.pdf_frame.common

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.daon.pdf_frame.R
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

class MenuBarViewModel : ViewModel() {
    var context: Context? = null

    val networkStatusResId = MutableLiveData(R.drawable.ic_disconnect)
    val sendQueueStatusResId = MutableLiveData(R.drawable.ic_send_complated)
    val cbSyncScrolled = MutableLiveData(true)
    val drawingMode = MutableLiveData(false)
    val networkSyncMode = MutableLiveData(false)
    val showBtnQRCode = MutableLiveData(false)
    val showBtnShowGroupBox = MutableLiveData(false)
    val eventBtnSearch = MutableLiveData<Unit>()
    val eventBtnEditPage = MutableLiveData<Unit>()
    val eventBtnShowGroupBox = MutableLiveData<Unit>()
    val eventBtnQrCode = MutableLiveData<String>()
    val eventClickSyncIndicator = MutableLiveData<Unit>()
    val eventBtnSyncMember = MutableLiveData<Unit>()

    val eventBtnLeftMenu = MutableLiveData<Unit>()
    val eventBtnRightMenu = MutableLiveData<Unit>()



    fun onClickedBtnQRCode(){
        context?.let{
            GmsBarcodeScanning.getClient(it).startScan()
                .addOnSuccessListener { barcode ->
                    eventBtnQrCode.postValue(barcode.rawValue)
                }
        }
    }

    fun onClickedBtnShowGroupBox(){
        eventBtnShowGroupBox.postValue(Unit)
    }

    fun onClickedBtnSyncMember(){
        eventBtnSyncMember.postValue(Unit)
    }

    fun onClickedBtnDrawingMode(){
        drawingMode.postValue(true)
    }

    fun onClickedBtnEditingMode(){
        drawingMode.postValue(false)
    }

    fun onClickedBtnSearch(){
        eventBtnSearch.postValue(Unit)
    }

    fun onClickedBtnEditPage(){
        eventBtnEditPage.postValue(Unit)
    }

    fun onClickedSyncIndicator(){
        eventClickSyncIndicator.postValue(Unit)
    }

    fun onClickedBtnLeftMenu(){
        eventBtnLeftMenu.postValue(Unit)
    }

    fun onClickedBtnRightMenu(){
        eventBtnRightMenu.postValue(Unit)
    }
}