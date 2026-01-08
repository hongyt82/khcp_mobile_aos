package com.procedure.mobile.fragment

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.procedure.mobile.apiTest.api.data.DOPdfInfo
import com.procedure.mobile.apiTest.api.data.DOTemplateData
import com.procedure.mobile.apiTest.api.repository.DOApiRepository
import com.procedure.mobile.common.DO_EditableCameraBox
import com.procedure.mobile.data.SearchLineInfo
import com.procedure.mobile.data.PdfTextExtractor
import com.procedure.mobile.data.OverlayManager
import kotlinx.coroutines.launch
import java.io.File
import kotlin.text.replace

class PdfViewerViewModel (
    application: Application,
    private val repo: DOApiRepository
) : AndroidViewModel(application) {
    var pdfFile: File? = null
    var pdfPassword: String? = null
    var controlsJsonPath: String? = null
    var constraintsJsonPath: String? = null

    var overlayManager: OverlayManager? = null

    val isLoadingListPdfLineInfo: MutableLiveData<Boolean> = MutableLiveData(true)

    val eventChangeEditPageMode: MutableLiveData<Boolean> = MutableLiveData(false)
    val eventRequestCameraOpen: MutableLiveData<DO_EditableCameraBox> = MutableLiveData()
    var tempCameraBox:DO_EditableCameraBox? = null

    val downloadedOverlayJson = MutableLiveData<DOTemplateData>()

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

    // ======================
    // Overlay 다운로드
    // ======================
    fun downloadOverlay(pdfInfo: DOPdfInfo) {
        viewModelScope.launch {
            try {
                val response = repo.getTemplate(pdfInfo.id)
                if (!response.isSuccessful) {
                    //throw IllegalStateException("서버 오류 ${response.code()}")
                    return@launch
                }

                response.body()?.let {
                    if (!it.success){
                        //_errorMessage.value = "데이터를 불러오는데 실패했습니다."
                    }else{
                        downloadedOverlayJson.value = it.data
                    }
                }
            } catch (e: Exception) {
                //_errorMessage.value = "데이터를 불러오는데 실패했습니다."
            } finally {
                //showLoading.value = false
            }
        }
    }
}