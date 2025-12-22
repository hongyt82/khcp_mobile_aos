package com.procedure.mobile.apiTest.api.repository

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.procedure.mobile.apiTest.DOPdfListViewModel
import com.procedure.mobile.apiTest.api.DOApiService
import com.procedure.mobile.apiTest.api.data.DOLoginRequest
import com.procedure.mobile.apiTest.api.data.DOLoginResult

class DOApiRepository (
    private val api: DOApiService
) {
    suspend fun getPdfList() = api.getPdfList()
    suspend fun getDocInfo(id: Int) = api.getPdfInfo(id)
    suspend fun downloadPdf(id: Int) = api.downloadPdf(id)
}

class DOApiPdfListViewModelFactory(
    private val application: Application,
    private val repo: DOApiRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DOPdfListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DOPdfListViewModel(application, repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
