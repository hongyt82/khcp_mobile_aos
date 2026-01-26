package com.procedure.mobile.psTest


import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daon.pdf_frame.data.OverlayInfo
import com.daon.pdf_frame.fragment.PdfViewerFragment
import com.google.gson.Gson
import com.procedure.mobile.apiTest.api.data.DOPdfInfo
import com.procedure.mobile.apiTest.api.data.DOTemplateData
import com.procedure.mobile.psTest.api.ExamItem
import kotlinx.coroutines.launch

class PSTabLayoutContainerViewModel  : ViewModel() {
    lateinit var pdfListFragment: PSPdfListFragment
    var pdfViewerFragment: PdfViewerFragment? = null
    private var pdfInfo: ExamItem? = null
    var overlayInfo: OverlayInfo? = null
    var openDocInfo: PSOpenDocumentInfo? = null

    val eventOpenDocument = MutableLiveData<PSOpenDocumentInfo>()
    val eventUploadedOverlayJson = MutableLiveData<Boolean>()
    val downloadedOverlayJson = MutableLiveData<DOTemplateData>()
    val eventErrorMessage = MutableLiveData<String>()

    // ======================
    // Overlay 다운로드
    // ======================
    fun downloadOverlay(pdfInfo: ExamItem) {
        this.pdfInfo = pdfInfo
        viewModelScope.launch {
//            try {
//                val response = repo.getTemplate(pdfInfo.id)
//                if (!response.isSuccessful) {
//                    throw IllegalStateException("서버 오류 ${response.code()}")
//                    return@launch
//                }
//
//                response.body()?.let {
//                    if (!it.success){
//                        //_errorMessage.value = "데이터를 불러오는데 실패했습니다."
//                    }else{
//                        downloadedOverlayJson.value = it.data
//                    }
//                }
//            } catch (e: Exception) {
//                eventErrorMessage.value = "문서를 불러오는데 실패했습니다."
//            } finally {
//                //showLoading.value = false
//            }
        }
    }

    // ======================
    // Overlay 업로드
    // ======================
    fun uploadOverlay(){
//        if(pdfInfo == null || overlayInfo == null) return
//        viewModelScope.launch {
//            val pdfid = pdfInfo?.id ?: 0
//            try {
//                val doTemplatedata = loadDOTemplateFile(application, "${overlayInfo!!.doc.id}_${overlayInfo!!.doc.publishId}_template.json")
//                if (doTemplatedata == null) return@launch
//                doTemplatedata.template.pages = overlayInfo!!.pages
//                val response = repo.uploadTemplate(pdfid, doTemplatedata)
//                val gson = Gson()
//                Log.d("test", gson.toJson(doTemplatedata))
//                if (!response.isSuccessful) {
//                    throw IllegalStateException("${response.code()}")
//                    return@launch
//                }
//
//                response.body()?.let { it ->
//                    if(it.success){
//                        eventUploadedOverlayJson.postValue(true)
//                    }else{
//                        eventUploadedOverlayJson.postValue(false)
//                        eventErrorMessage.value = "문서를 업로드하는데 실패했습니다. \n ${it.message}"
//                    }
//                }
//            } catch (e: Exception) {
//                eventUploadedOverlayJson.postValue(false)
//                eventErrorMessage.value = "문서를 업로드하는데 실패했습니다.\n ${e.message}"
//            } finally {
//                //showLoading.value = false
//            }
//        }
    }
}