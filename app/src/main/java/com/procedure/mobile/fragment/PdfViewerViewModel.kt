package com.procedure.mobile.fragment

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.procedure.mobile.common.DO_EditableCameraBox
import com.procedure.mobile.data.SearchLineInfo
import com.procedure.mobile.data.PdfTextExtractor
import com.procedure.mobile.data.OverlayManager
import java.io.File
import kotlin.text.replace

class PdfViewerViewModel : ViewModel() {
    var pdfFile: File? = null
    var pdfPassword: String? = null
    var controlsJsonPath: String? = null
    var constraintsJsonPath: String? = null

    var overlayManager: OverlayManager? = null

    val isLoadingListPdfLineInfo: MutableLiveData<Boolean> = MutableLiveData(true)

    val eventChangeEditPageMode: MutableLiveData<Boolean> = MutableLiveData(false)
    val eventRequestCameraOpen: MutableLiveData<DO_EditableCameraBox> = MutableLiveData()
    var tempCameraBox:DO_EditableCameraBox? = null

    fun loadPdfFile(pdfFilePath:String, pdfPassword:String?=null, controlsJsonPath:String?=null, constraintsJsonPath:String?=null){
        this.pdfFile = File(pdfFilePath)
        this.pdfPassword = pdfPassword
        this.controlsJsonPath = controlsJsonPath
        this.constraintsJsonPath = constraintsJsonPath
    }

    fun loadPdfFile(pdfFile:File, pdfPassword:String?=null, controlsJsonPath:String?=null, constraintsJsonPath:String?=null){
        this.pdfFile = pdfFile
        this.pdfPassword = pdfPassword
        this.controlsJsonPath = controlsJsonPath
        this.constraintsJsonPath = constraintsJsonPath
    }

    fun loadPdfFileFromAssets(pdfFile: File, pdfPassword:String?=null, controlsJsonPath:String?=null, constraintsJsonPath:String?=null) {
        this.pdfFile = pdfFile
        this.pdfPassword = pdfPassword
        this.controlsJsonPath = controlsJsonPath
        this.constraintsJsonPath = constraintsJsonPath
    }
}