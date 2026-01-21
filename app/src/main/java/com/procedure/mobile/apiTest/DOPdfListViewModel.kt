package com.procedure.mobile.apiTest

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.procedure.mobile.apiTest.api.DOApiClientPdf
import com.procedure.mobile.apiTest.api.data.DOPdfInfo
import com.procedure.mobile.apiTest.api.data.DOTemplateData
import com.procedure.mobile.apiTest.api.repository.DOApiRepository
import com.procedure.mobile.network.ApiService
import com.procedure.mobile.network.ExamItem
import com.procedure.mobile.network.ExamResponse
import com.procedure.mobile.network.createRetrofitService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

class DOPdfListViewModel(
    private val repo: DOApiRepository
) : ViewModel() {

    // ======================
    // LiveData
    // ======================
    private val _items = MutableLiveData<List<ExamItem>>(emptyList())
    val items: LiveData<List<ExamItem>> = _items

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _downloadedPdfFile = MutableLiveData<File>()
    val downloadedPdfFile: LiveData<File> = _downloadedPdfFile

    val showLoading = MutableLiveData(false)
    val eventSelectedItem = MutableLiveData<ExamItem>()

    val downloadProgress = MutableLiveData<Int>()   // 0 ~ 100
    val isDownloading = MutableLiveData(false)

    // ======================
    // PDF 리스트 조회
    // ======================
    fun refresh() {
        viewModelScope.launch {
//            try {
//                showLoading.value = true
//
//                val response = repo.getPdfList()
//                val list = response.body()
//
//                if (list.isNullOrEmpty()) {
//                    _errorMessage.value = "리스트가 비었습니다. ${response.message()}"
//                } else {
//                    _items.value = list
//                }
//            } catch (e: Exception) {
//                _errorMessage.value = "데이터를 불러오는데 실패했습니다."
//            } finally {
//                showLoading.value = false
//            }
            try {
                showLoading.value = true

                val apiService = createRetrofitService()

                val response = apiService.examSearchM()
                if (!response.isSuccessful){
                    _errorMessage.value = "데이터를 불러오는데 실패했습니다."
                    return@launch
                }
                val responsebody = response.body()?.string()
                val examList = jsonToExamItemList(responsebody.toString())
                _items.value = examList

            } catch (e: Exception) {
                _errorMessage.value = "데이터를 불러오는데 실패했습니다."
            } finally {
                showLoading.value = false
            }
        }
    }

    private fun jsonToExamItemList(json: String): List<ExamItem> {
        val response = Gson().fromJson(json, ExamResponse::class.java)
        return response.examList
    }

    fun getItemInfo(application: Application, item: ExamItem) {
        viewModelScope.launch {
            val apiService = createRetrofitService()
            val response = apiService.examJsonM(item.TST_UNQ_KY_VAL ?: 0)
            if (!response.isSuccessful){
                _errorMessage.value = "데이터를 불러오는데 실패했습니다."
                return@launch
            }
            val responsebody = response.body()?.string()

            val pdfresponse = apiService.downloadFile(
                "http://211.248.231.206:18080/GE_MP_FRM_M/20260108141108507_20260108141153108_936.pdf"
            )

            if (pdfresponse.isSuccessful) {
                val file = File(
                    application.getExternalFilesDir(null),
                    "20260108141108507_20260108141153108_936.pdf"
                )
                pdfresponse.body()?.byteStream()?.use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
            }
        }
    }

    // ======================
    // PDF 다운로드
    // ======================
//    fun downloadPdf(application: Application, pdfInfo: ExamItem) {
//        viewModelScope.launch {
//            showLoading.value = true
//            isDownloading.value = true
//            downloadProgress.value = 0
//
//            try {
//                val file = File(
//                    application.getExternalFilesDir(null),
//                    findFileName(pdfInfo.FNAME1)
//                )
//
//                if (file.exists() && file.length() > 0) {
//                    _downloadedPdfFile.postValue(file)
//                    return@launch
//                }
//
//                withContext(Dispatchers.IO) {
//                    val response = DOApiClientPdf.getService().downloadPdf(pdfInfo.id)
//
//                    if (!response.isSuccessful) {
//                        throw IllegalStateException("서버 오류 ${response.code()}")
//                    }
//
//                    val body = response.body() ?: throw IllegalStateException("PDF body null")
//                    val totalSize = body.contentLength()
//
//                    body.byteStream().use { input ->
//                        file.outputStream().use { output ->
//                            val buffer = ByteArray(8 * 1024)
//                            var bytesRead: Int
//                            var downloaded = 0L
//
//                            while (input.read(buffer).also { bytesRead = it } != -1) {
//                                output.write(buffer, 0, bytesRead)
//                                downloaded += bytesRead
//
//                                if (totalSize > 0) {
//                                    val progress =
//                                        ((downloaded * 100) / totalSize).toInt()
//                                    downloadProgress.postValue(progress)
//                                }
//                            }
//                        }
//                    }
//                }
//
//                _downloadedPdfFile.postValue( file)
//
//            } catch (e: Exception) {
//                e.printStackTrace()
//                _errorMessage.value = e.message ?: "PDF 다운로드 실패"
//            } finally {
//                showLoading.value = false
//                isDownloading.value = false
//            }
//        }
//    }

    fun findFileName(inputString: String?): String {
        return inputString
            ?.substringAfterLast('/')
            ?: ""
    }

}
