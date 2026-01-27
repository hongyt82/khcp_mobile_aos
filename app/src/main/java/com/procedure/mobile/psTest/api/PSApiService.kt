package com.procedure.mobile.psTest.api

import com.daon.pdf_frame.data.ConstraintsForTemplate
import com.daon.pdf_frame.data.OverlayInfo
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query
import retrofit2.http.Streaming
import retrofit2.http.Url

interface PSApiService {
    @GET("Exam_Search_M.do")
    suspend fun examSearchM(

    ): Response<ResponseBody>

    @GET("Exam_Json_M.do")
    suspend fun examJsonM(
        @Query("TST_UNQ_KY_VAL") tstUnqKyVal: Int
    ): Response<ResponseBody>

    @GET
    @Streaming
    suspend fun downloadFile(
        @Url fileUrl: String
    ): Response<ResponseBody>

    @Multipart
    @POST("CheckJsonSave_M.do")
    suspend fun checkJsonSaveM(
        @Part("TST_UNQ_KY_VAL") tstUnqKyVal: RequestBody,
        @Part("USER_ID") userId: RequestBody,
        @Part("USER_NM") userNm: RequestBody,
        @Part("PDF_PATH") pdfPath: RequestBody,
        @Part("FRM_OVER_JSON") frmOverJson: RequestBody,
        @Part("FRM_CONS_JSON") frmConsJson: RequestBody,
    ): Response<ResponseBody>
}

data class ExamJsonResponse(
    val FRM_OVER_JSON: String,
    val FRM_CONS_JSON: String,
    val PDF_PATH: String
)


data class ExamResponse(
    val examList: List<ExamItem>
)

data class ExamItem(
    val PRCDOC_NM: String?,
    val PRCDOC_RVSN_NO: String?,
    val PRSTS_CFY_NM: String?,
    val CHKPR_ID: String?,
    val DOC_PART_NO: String?,
    val WRKOR_NO: String?,
    val PRCDOC_NO: String?,
    val CNMR_ID: String?,
    val FRM_UNQ_KY_VAL: Int?,
    val DOC_TYP: String?,
    val PRSTS_CFY: String?,
    val PRCDOC_CFY_NM: String?,
    val FNAME1: String?,
    val TST_UNQ_KY_VAL: Int?,
    val CHKPR_FNM: String?,
    val ATWT_RQST_YN: String?,
    val LISTNUM: Int?,
    val PRCDOC_CFY: String?,
    val CHCK_DT: String?,
    val MNTRG_YN: String?,
    val TITL_NM: String?,
    val FM_RG_DT: String?,
    val CHCK_STRT_DT: String?,
    val CHCK_END_DT: String?,
    val CNMR_FNM: String?,
    val RG_DT: String?,

    // 일부 항목은 특정 row에만 존재
    val REGPR_ID: String? = null,
    val REGPR_NM: String? = null
)

//val baseUrl = "http://10.53.0.21:7200/"
//var baseUrl = "http://10.53.0.21:8200/"
val baseUrl = "http://211.248.231.206:18080/"
val baseUrlLogIn = "http://10.53.0.21/"

fun createRetrofitService(): PSApiService {
    val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(ScalarsConverterFactory.create())
        .build()

    return retrofit.create(PSApiService::class.java)
}

fun createLogInRetrofitService(): PSApiService {
    val retrofit = Retrofit.Builder()
        .baseUrl(baseUrlLogIn)
        .addConverterFactory(ScalarsConverterFactory.create())
        .build()

    return retrofit.create(PSApiService::class.java)
}

fun createRetrofitUploadService(): PSApiService {
    val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    return retrofit.create(PSApiService::class.java)
}