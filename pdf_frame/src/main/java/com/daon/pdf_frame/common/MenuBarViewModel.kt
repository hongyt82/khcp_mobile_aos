package com.daon.pdf_frame.common

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.daon.pdf_frame.R
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

class MenuBarViewModel : ViewModel() {
    var context: Context? = null
    private var pageTotalCount: Int = 0
    var lastCurPageNumber: String = "1"
        private set
    val currentPageNumber = MutableLiveData("1")
    val networkStatusResId = MutableLiveData(R.drawable.ic_disconnect)
    val sendQueueStatusResId = MutableLiveData(R.drawable.ic_send_complated)
    val cbSyncScrolled = MutableLiveData(true)
    val drawingMode = MutableLiveData(false)
    val networkSyncMode = MutableLiveData(false)
    val showBtnQRCode = MutableLiveData(false)
    val showBtnShowGroupBox = MutableLiveData(false)
    val eventPageNumChange = MutableLiveData<Int>()
    val eventBtnSearch = MutableLiveData<Unit>()
    val eventBtnEditPage = MutableLiveData<Unit>()
    val eventBtnShowGroupBox = MutableLiveData<Unit>()
    val eventBtnQrCode = MutableLiveData<String>()
    val eventClickSyncIndicator = MutableLiveData<Unit>()
    val eventBtnSyncMember = MutableLiveData<Unit>()

    init {
        eventPageNumChange.value = 1
    }

    fun setCurrentPageNumber(pageNumber: String) {
        if (pageTotalCount < 1) return
        currentPageNumber.value =(pageNumber)
        lastCurPageNumber = pageNumber
    }

    fun setPageTotalCount(pageTotalCount:Int){
        this.pageTotalCount = pageTotalCount
    }

    fun onClickedBtnPageFirst(){
        eventPageNumChange.postValue(1)
    }
    fun onClickedBtnPageLast(){
        eventPageNumChange.postValue(pageTotalCount)
    }
    fun onClickedBtnPagePrev(){
        currentPageNumber.value?.let{
            if(it.isEmpty()) return
            val pageNo = it.toInt() - 1
            if(pageNo < 1) eventPageNumChange.postValue(1)
            else eventPageNumChange.postValue(pageNo)
        }
    }

    fun onClickedBtnPageNext(){
        currentPageNumber.value?.let{
            if(it.isEmpty()) return
            val pageNo = it.toInt() + 1
            if(pageNo > pageTotalCount) eventPageNumChange.postValue(pageTotalCount)
            else eventPageNumChange.postValue(pageNo)
        }
    }

    fun sendEventPageNumChange(pageNumber: Int){
        if(pageNumber < 1) eventPageNumChange.postValue(1)
        else if(pageNumber > pageTotalCount) eventPageNumChange.postValue(pageTotalCount)
        else eventPageNumChange.postValue(pageNumber)
    }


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
}