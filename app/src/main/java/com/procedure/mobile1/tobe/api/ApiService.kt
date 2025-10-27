package com.procedure.mobile1.tobe.api

import retrofit2.Call

import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("logs")
    fun sendLog(@Body log: CtrlLog): Call<CtrlLog>
}