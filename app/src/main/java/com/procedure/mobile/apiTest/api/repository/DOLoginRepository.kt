package com.procedure.mobile.apiTest.api.repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.procedure.mobile.activity.LoginViewModel
import com.procedure.mobile.apiTest.DOLoginViewModel
import com.procedure.mobile.apiTest.api.DOApiService
import com.procedure.mobile.apiTest.api.data.DOLoginRequest
import com.procedure.mobile.apiTest.api.data.DOLoginResult
import com.procedure.mobile.network.repository.LoginRepository

class DOLoginRepository (
    private val api: DOApiService
) {
    suspend fun login(id: String, password: String): DOLoginResult {
        return api.login(DOLoginRequest(id, password))
    }
}

class DOLoginViewModelFactory(
    private val repo: DOLoginRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return DOLoginViewModel(repo) as T
    }
}