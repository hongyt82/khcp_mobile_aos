package com.procedure.mobile1.tobe.pdfviewonly.pdf.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class PdfLayoutViewModel : ViewModel() {
    /**
     * default 90%
     */
    private val _pdfRatio = MutableLiveData<Float>(0.9f)

    val pdfRatio: LiveData<Float> get() = _pdfRatio
    /**
     * 이벤트 발생시 동적 적용
     */
    fun setPdfRatio(ratio: Float) {
        _pdfRatio.value = ratio.coerceIn(0.1f, 0.95f)
    }
}