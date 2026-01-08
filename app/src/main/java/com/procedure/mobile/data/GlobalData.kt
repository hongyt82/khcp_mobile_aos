package com.procedure.mobile.data

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.procedure.mobile.apiTest.api.data.DOLoginResult

object GlobalData {
    val networkStatusResource = MutableLiveData<Int>(0)
    var loginInfo: DOLoginResult? = null
    var BASE_URL = "http://192.168.0.124:3110/api/"//"http://10.0.2.2:3000/" // 에뮬레이터 localhost
}

