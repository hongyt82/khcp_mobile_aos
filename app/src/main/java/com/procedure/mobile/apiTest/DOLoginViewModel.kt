package com.procedure.mobile.apiTest

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.procedure.mobile.apiTest.api.data.DOLoginResult
import com.procedure.mobile.apiTest.api.repository.DOLoginRepository
import kotlinx.coroutines.launch

class DOLoginViewModel(
    private val repo: DOLoginRepository
) : ViewModel(){
    val idText = MutableLiveData<String>("admin")
    val passwordText = MutableLiveData<String>("Rap246810*")
    val showToastEvent = MutableLiveData<String>()
    val loginSuccessEvent = MutableLiveData<DOLoginResult>()
    val loginFailEvent = MutableLiveData<String>()
    val showLoadingDialog = MutableLiveData<Boolean>()


    fun onLoginClick(){
        val id = idText.value ?: ""
        val password = passwordText.value ?: ""

        if(id.isEmpty() || password.isEmpty()) {
            showToastEvent.value = "아이디와 비밀번호를 입력해주세요."
            return
        }
        showLoadingDialog.value = true

        viewModelScope.launch {
            try {
                val result = repo.login(id, password)
                loginSuccessEvent.postValue(result)
            }catch (e: Exception){
                loginFailEvent.postValue("네트워크 확인이 필요합니다.\n${e.message}")
            }
        }
    }
}