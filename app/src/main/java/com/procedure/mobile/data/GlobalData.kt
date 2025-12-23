package com.procedure.mobile.data

import androidx.lifecycle.MutableLiveData
import com.procedure.mobile.apiTest.api.data.DOLoginResult

object GlobalData {
    val networkStatusResource = MutableLiveData<Int>(0)
    var loginInfo: DOLoginResult? = null
}