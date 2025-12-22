package com.procedure.mobile.apiTest

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.procedure.mobile.apiTest.api.data.DOPdfInfo
import com.procedure.mobile.apiTest.api.repository.DOApiRepository
import kotlinx.coroutines.launch
import java.io.File

class DOPdfListViewModel(
    application: Application,
    private val repo: DOApiRepository
) : AndroidViewModel(application) {

    // ======================
    // LiveData
    // ======================
    private val _items = MutableLiveData<List<DOPdfInfo>>(emptyList())
    val items: LiveData<List<DOPdfInfo>> = _items

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _downloadedPdfFile = MutableLiveData<File>()
    val downloadedPdfFile: LiveData<File> = _downloadedPdfFile

    val showLoading = MutableLiveData(false)
    val eventSelectedItem = MutableLiveData<DOPdfInfo>()

    // ======================
    // PDF 리스트 조회
    // ======================
    fun refresh() {
        viewModelScope.launch {
            try {
                showLoading.value = true

                val response = repo.getPdfList()
                val list = response.body()

                if (list.isNullOrEmpty()) {
                    _errorMessage.value = "리스트가 비었습니다. ${response.message()}"
                } else {
                    _items.value = list
                }
            } catch (e: Exception) {
                _errorMessage.value = "데이터를 불러오는데 실패했습니다."
            } finally {
                showLoading.value = false
            }
        }
    }

    // ======================
    // PDF 다운로드
    // ======================
    fun downloadPdf(pdfInfo: DOPdfInfo) {
        viewModelScope.launch {
            try {
                showLoading.value = true

                val checkfile = File(
                    getApplication<Application>().getExternalFilesDir(null),
                    "${pdfInfo.file_name ?: "document.pdf"}"
                )
                if (checkfile.exists() && checkfile.length()>0) {
                    // ✅ 다운로드 완료 이벤트
                    _downloadedPdfFile.value = checkfile
                    return@launch
                }

                val response = repo.downloadPdf(pdfInfo.id)

                if (!response.isSuccessful) {
                    _errorMessage.value = "서버 응답 오류 (${response.code()})"
                    return@launch
                }

                val body = response.body()
                if (body == null) {
                    _errorMessage.value = "PDF 데이터가 비어있습니다."
                    return@launch
                }

                // 📁 앱 전용 저장소
                val file = File(
                    getApplication<Application>().getExternalFilesDir(null),
                    "${pdfInfo.file_name ?: "document.pdf"}"
                )

                // 💾 파일 저장 (Streaming)
                body.byteStream().use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                // ✅ 다운로드 완료 이벤트
                _downloadedPdfFile.value = file

            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "PDF 문서를 불러오는데 실패했습니다."
            } finally {
                showLoading.value = false
            }
        }
    }
}
