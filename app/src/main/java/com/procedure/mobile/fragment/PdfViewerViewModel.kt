package com.procedure.mobile.fragment

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.procedure.mobile.apiTest.api.data.DOPdfInfo
import com.procedure.mobile.apiTest.api.data.DOTemplateData
import com.procedure.mobile.apiTest.api.data.loadDOTemplateFile
import com.procedure.mobile.apiTest.api.repository.DOApiRepository
import com.procedure.mobile.common.DO_EditableCameraBox
import com.procedure.mobile.data.OverlayManager
import kotlinx.coroutines.launch
import oz.main.OZStorage.applicationContext
import java.io.File

class PdfViewerViewModel (
    application: Application,
    private val repo: DOApiRepository
) : AndroidViewModel(application) {
    var pdfFile: File? = null
    var pdfPassword: String? = null
    var overlayJsonPath: String? = null
    var constraintsJsonPath: String? = null
    private var pdfInfo:DOPdfInfo? = null

    var overlayManager: OverlayManager? = null

    val isLoadingListPdfLineInfo: MutableLiveData<Boolean> = MutableLiveData(true)

    val eventChangeEditPageMode: MutableLiveData<Boolean> = MutableLiveData(false)
    val eventRequestCameraOpen: MutableLiveData<DO_EditableCameraBox> = MutableLiveData()
    val eventRequestGalleryOpen: MutableLiveData<DO_EditableCameraBox> = MutableLiveData()
    var tempCameraBox:DO_EditableCameraBox? = null

    val downloadedOverlayJson = MutableLiveData<DOTemplateData>()
    val eventUploadedOverlayJson = MutableLiveData<Boolean>()
    val eventErrorMessage = MutableLiveData<String>()


    fun loadPdfFile(pdfFilePath:String, pdfPassword:String?=null, overlayJsonPath:String?=null, constraintsJsonPath:String?=null){
        this.pdfFile = File(pdfFilePath)
        this.pdfPassword = pdfPassword
        this.overlayJsonPath = overlayJsonPath
        this.constraintsJsonPath = constraintsJsonPath
    }

    fun loadPdfFile(pdfFile:File, pdfPassword:String?=null, overlayJsonPath:String?=null, constraintsJsonPath:String?=null){
        this.pdfFile = pdfFile
        this.pdfPassword = pdfPassword
        this.overlayJsonPath = overlayJsonPath
        this.constraintsJsonPath = constraintsJsonPath
    }

    fun loadPdfFileFromAssets(pdfFile: File, pdfPassword:String?=null, overlayJsonPath:String?=null, constraintsJsonPath:String?=null) {
        this.pdfFile = pdfFile
        this.pdfPassword = pdfPassword
        this.overlayJsonPath = overlayJsonPath
        this.constraintsJsonPath = constraintsJsonPath
    }

    // ======================
    // Overlay 다운로드
    // ======================
    fun downloadOverlay(pdfInfo: DOPdfInfo) {
        this.pdfInfo = pdfInfo
        viewModelScope.launch {
            try {
                val response = repo.getTemplate(pdfInfo.id)
                if (!response.isSuccessful) {
                    throw IllegalStateException("서버 오류 ${response.code()}")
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
                eventErrorMessage.value = "문서를 불러오는데 실패했습니다."
            } finally {
                //showLoading.value = false
            }
        }
    }

    // ======================
    // Overlay 업로드
    // ======================
    fun uploadOverlay(){
        val overlayInfo = overlayManager?.getOrNull()
        if(pdfInfo == null || overlayInfo == null) return
        viewModelScope.launch {
            val pdfid = pdfInfo?.id ?: 0
            try {
                val doTemplatedata = loadDOTemplateFile(application.applicationContext, "${overlayInfo.doc.id}_${overlayInfo.doc.publishId}_template.json")
                if (doTemplatedata == null) return@launch
                doTemplatedata.template.pages = overlayInfo.pages
                val response = repo.uploadTemplate(pdfid, doTemplatedata)
                val gson = Gson()
                Log.d("test", gson.toJson(doTemplatedata))
                if (!response.isSuccessful) {
                    throw IllegalStateException("${response.code()}")
                    return@launch
                }

                response.body()?.let { it ->
                    if(it.success){
                        eventUploadedOverlayJson.postValue(true)
                    }else{
                        eventUploadedOverlayJson.postValue(false)
                        eventErrorMessage.value = "문서를 업로드하는데 실패했습니다. \n ${it.message}"
                    }
                }
            } catch (e: Exception) {
                eventUploadedOverlayJson.postValue(false)
                eventErrorMessage.value = "문서를 업로드하는데 실패했습니다.\n ${e.message}"
            } finally {

                //showLoading.value = false
            }
        }
    }
}