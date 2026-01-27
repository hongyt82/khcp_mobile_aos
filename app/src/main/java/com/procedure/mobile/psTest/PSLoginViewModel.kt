package com.procedure.mobile.psTest

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.procedure.mobile.apiTest.api.data.DOLoginResult
import com.procedure.mobile.apiTest.api.data.DOUserInfo
import com.procedure.mobile.apiTest.api.repository.DOLoginRepository
import com.procedure.mobile.data.GlobalData
import kotlinx.coroutines.launch

class PSLoginViewModel  : ViewModel(){
    val idText = MutableLiveData<String>("admin")
    val passwordText = MutableLiveData<String>("daon123!")//("admin")//("daonhs123!")//("Rap246810*")
    val showToastEvent = MutableLiveData<String>()
    val loginSuccessEvent = MutableLiveData<DOLoginResult>()
    val loginFailEvent = MutableLiveData<String>()
    val showLoadingDialog = MutableLiveData<Boolean>()
    val networkIP = MutableLiveData<String>(GlobalData.BASE_URL)

    fun onLoginClick(){
        loginSuccessEvent.postValue(DOLoginResult(
            "","","","","",
            DOUserInfo(0, "", "", "", 0, "", "")))
    }
}