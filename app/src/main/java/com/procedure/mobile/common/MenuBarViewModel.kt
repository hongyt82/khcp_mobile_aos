package com.procedure.mobile.common

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MenuBarViewModel : ViewModel() {
    val currentPageNumber = MutableLiveData("1")
    val networkStatusResId = MutableLiveData(android.R.drawable.presence_offline)
    val cbSyncScrolled = MutableLiveData(true)
    val drawingMode = MutableLiveData(false)
    val networkSyncMode = MutableLiveData(false)
    val showBtnQRCode = MutableLiveData(false)
    val showBtnShowGroupBox = MutableLiveData(false)

    fun setCurrentPageNumber(pageNumber: Int) {
        currentPageNumber.postValue(pageNumber.toString())
    }

    fun onClickedBtnPageFirst(){
        //setCurrentPageNumber(1)
    }
    fun onClickedBtnPageLast(){
        //setCurrentPageNumber()
    }
    fun onClickedBtnPagePrev(){
        //setCurrentPageNumber()
    }
    fun onClickedBtnPageNext(){
        //setCurrentPageNumber(1)
    }

    fun onClickedBtnQRCode(){

    }

    fun onClickedBtnShowGroupBox(){

    }

    fun onClickedBtnSyncMember(){

    }

    fun onClickedBtnDrawingMode(){
        drawingMode.postValue(true)
    }

    fun onClickedBtnEditingMode(){
        drawingMode.postValue(false)
    }

}