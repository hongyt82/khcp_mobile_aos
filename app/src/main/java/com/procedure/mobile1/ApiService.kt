package com.procedure.mobile1

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.procedure.mobile1.event.PeriodListItemListener
import com.procedure.mobile1.model.DocItemData
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import org.apache.commons.text.StringEscapeUtils
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.Response
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query
import java.io.File
import java.io.Serializable

interface ApiService {
    @GET("Sign_Search_M.do")
    suspend fun searchSign(
        @Query("PPCD") ppcd: String,
        @Query("REGPR_ID") regPrId: String = UserInfo.USER_ID ?: ""
    ): String

    @Multipart
    @POST("Sign_Result_M.do")
    suspend fun uploadSign(
        @Part("PPCD") ppcd: RequestBody,
        @Part("REGPR_ID") regPrId: RequestBody,
        @Part("REGPR_NM") regPrNm: RequestBody,
        @Part("SIGN_DATA") signData: RequestBody,
    ): ResponseBody

    @GET("Board_Insert_M.do")
    suspend fun addBoard(
        @Query("GRUP_CFY_CD") grupCfyCd: String,
        @Query("BLBR_TITL_NM") blbrTitlNm: String,
        @Query("BLBR_CTT") blbrCtt: String,
        @Query("USER_ID") userId: String = UserInfo.USER_ID ?: "",
        @Query("USER_NM") userNm: String = UserInfo.USER_NAME ?: "",
        @Query("REGPR_ID") regPrId: String = UserInfo.USER_ID ?: "",
        @Query("REGPR_NM") regPrNm: String = UserInfo.USER_NAME ?: "",
        ): String

    @GET("Board_Update_M.do")
    suspend fun updateBoard(
        @Query("BLBR_UNQ_KY_VAL") blbrUnqKyVal: String,
        @Query("GRUP_CFY_CD") grupCfyCd: String,
        @Query("BLBR_TITL_NM") blbrTitlNm: String,
        @Query("BLBR_CTT") blbrCtt: String,
        @Query("USER_ID") userId: String = UserInfo.USER_ID ?: "",
        @Query("USER_NM") userNm: String = UserInfo.USER_NAME ?: "",
        @Query("REGPR_ID") regPrId: String = UserInfo.USER_ID ?: "",
        @Query("REGPR_NM") regPrNm: String = UserInfo.USER_NAME ?: "",
    ): String

    @GET("Board_Search_M.do")
    suspend fun getBoardList(
        @Query("GRUP_CFY_CD") grupCfyCd: String
    ): String

    @GET("LoginJson.do")
    suspend fun getLogIn(@Query("LOGIN_ID") logInId: String): String

    @GET("Message_Search_M.do")
    suspend fun getChatMessage(
        @Query("TST_UNQ_KY_VAL") tstUnqKyVal: String,
        @Query("FRM_CFY") frmCfy: String
    ): ResponseBody

    @GET("Outcome_Item_History_M.do")
    suspend fun getOutcomeItemHistory(
        @Query("FRM_ID") frmId: String,
        @Query("FRM_UNQ_KY_VAL") frmUnqKyVal: Int,
        @Query("USER_ID") userId: String = UserInfo.USER_ID ?: ""
    ): String

    @GET("Exam_Search_M.do")
    suspend fun getDocList(
        @Query("PRCDOC_CFY") prcDocCFY: String,
        @Query("PRSTS_CFY_M") prstsCfyM:String,
        @Query("USER_ID") userId: String = UserInfo.USER_ID ?: ""

    ): String

    @GET("Exam_Search_M.do")
    suspend fun getCheckFormList(
        @Query("PRCDOC_CFY") prcDocCFY: String,
        @Query("FRM_UNQ_KY_VAL") frmUnqKyVal: String,
        @Query("USER_ID") userId: String = UserInfo.USER_ID ?: ""
    ): String

    @GET("Form_Popup_M.do?PRCDOC_CFY=M")
    suspend fun getCheckFormTypeList(
        @Query("USER_ID") userId: String = UserInfo.USER_ID ?: ""
    ): String

    @GET("JobViewer_M.do")
    suspend fun getPjbData(
        @Query("TST_UNQ_KY_VAL") tstUnqKyVal: Int,
        @Query("USER_ID") userId: String = UserInfo.USER_ID ?: ""
    ): String

    @GET("Etc_Form_Search_M.do?FRM_CFY=PDF")
    suspend fun getFormPDFList(@Query("USER_ID") userId: String = UserInfo.USER_ID ?: ""): String

    @GET("Etc_Outcome_Search_M.do?FRM_CFY=PDF")
    suspend fun getOutcomeFormPDFList(
        @Query("USER_ID") userId: String = UserInfo.USER_ID ?: ""
    ): String

    @GET("Outcome_Item_Search_M.do")
    suspend fun getOutcomeListData(
        @Query("TST_UNQ_KY_VAL") tstUnqKyVal: Int,
        @Query("FRM_UNQ_KY_VAL") frmUnqKyVal: Int
    ): String

    @GET("Words_Search_M.do")
    suspend fun getWordsList(
        @Query("PRCDOC_CFY") tstUnqKyVal: String,
        @Query("PRCDOC_UNQ_KY_VAL") frmUnqKyVal: Int
    ): String

    @GET("Exam_Insert_M.do")
    suspend fun createCheckForm(
        @Query("FRM_UNQ_KY_VAL") frmUnqKyVal: String,
        @Query("USER_ID") userId: String = UserInfo.USER_ID ?: "",
        @Query("USER_NM") userNm: String = UserInfo.USER_NAME ?: "",
        @Query("CHCK_STRT_DT") chckStrtId: String,
        @Query("CHCK_END_DT") chckEndId: String,
        @Query("TITL_NM") titlNm: String,
        @Query("CHKPR_ID") chkprId: String,
        @Query("CHKPR_FNM") chkprFnm: String,
    ): String

    @GET("Exam_FormId_Result_M.do")
    suspend fun setToDb(
        @Query("TST_UNQ_KY_VAL") tstUnqKyVal: Int,
        @Query("FRM_ID") frmId: String,
        @Query("ATCT_CFY") atctCfy: String,
        @Query("AGMST_VAL") agmstVal: String?,
        @Query("REGPR_ID") regprId: String,
        @Query("REGPR_NM") regprNm: String,
        @Query("USER_ID") userId: String = UserInfo.USER_ID ?: ""
    ): String

    @GET("Exam_CFY_Update.do")
    suspend fun setCfy(
        @Query("TST_UNQ_KY_VAL") tstUnqKyVal: Int,
        @Query("PRSTS_CFY") prstsCfy: String,
        @Query("FRM_PAGE_NO") frmPageNo: String = "",
        @Query("USER_ID") userId: String = UserInfo.USER_ID ?: "",
        @Query("REGPR_ID") regPrId: String = UserInfo.USER_ID ?: "",
        @Query("REGPR_NM") regPrNm: String = UserInfo.USER_NAME ?: "",
    ): String

    @Multipart
    @POST("Ozd_Upload.do")
    suspend fun uploadFile(
        @Part("TST_UNQ_KY_VAL") tstUnqKyVal: RequestBody,
        @Part("DIV") divV: RequestBody, // 신규면 INSERT, 수정이면 update
        @Part("CLASS") classV: RequestBody, // FRM:정주기, JOB:작업전회의, FRM_MNT:점검관리, ETC_FRM:일반양식
        @Part("REGPR_ID") regPrId: RequestBody,
        @Part("REGPR_NM") regPrNm: RequestBody,
        @Part("UNQ_ID") unqId: RequestBody,
        @Part("NOTN_DCR") notnDcr: RequestBody,
        @Part("NOTN_CTT") notnCtt: RequestBody,
        @Part("USER_ID") userId: RequestBody,
        @Part file: MultipartBody.Part
    ): ResponseBody

    @Multipart
    @POST("Ozd_Upload.do")
    suspend fun uploadFile9039(
        @Part("TST_UNQ_KY_VAL") tstUnqKyVal: RequestBody,
        @Part("DIV") divV: RequestBody, // 신규면 INSERT, 수정이면 update
        @Part("CLASS") classV: RequestBody, // FRM:정주기, JOB:작업전회의, FRM_MNT:점검관리, ETC_FRM:일반양식
        @Part("REGPR_ID") regPrId: RequestBody,
        @Part("REGPR_NM") regPrNm: RequestBody,
        @Part("UNQ_ID") unqId: RequestBody,
        @Part("NOTN_DCR") notnDcr: RequestBody,
        @Part("NOTN_CTT") notnCtt: RequestBody,
        @Part("USER_ID") userId: RequestBody,
        @Part file: MultipartBody.Part
    ): ResponseBody

    @Multipart
    @POST("Ozd_Upload.do")
    suspend fun uploadFileOutcome(
        @Part("UNQ_KY_VAL") unqKyVal: RequestBody,
        @Part("TST_UNQ_KY_VAL") tstUnqKyVal: RequestBody,
        @Part("DIV") divV: RequestBody, // 신규면 INSERT, 수정이면 update
        @Part("CLASS") classV: RequestBody, // FRM:정주기, JOB:작업전회의, FRM_MNT:점검관리, ETC_FRM:일반양식
        @Part("REGPR_ID") regPrId: RequestBody,
        @Part("REGPR_NM") regPrNm: RequestBody,
        @Part("UNQ_ID") unqId: RequestBody,
        @Part("NOTN_DCR") notnDcr: RequestBody,
        @Part("NOTN_CTT") notnCtt: RequestBody,
        @Part("USER_ID") userId: RequestBody,
        @Part("CHCK_YN") chckYn: RequestBody,
        @Part("RMK_NM") rmkNm: RequestBody,
        @Part file: MultipartBody.Part
    ): Response<ResponseBody>

    @Multipart
    @POST("Ozd_Upload.do")
    suspend fun uploadFMEFile(
        @Part("TST_UNQ_KY_VAL") tstUnqKyVal: RequestBody,
        @Part("DIV") divV: RequestBody, // 신규면 INSERT, 수정이면 update
        @Part("CLASS") classV: RequestBody, // FRM:정주기, JOB:작업전회의, FRM_MNT:점검관리, ETC_FRM:일반양식
        @Part("REGPR_ID") regPrId: RequestBody,
        @Part("REGPR_NM") regPrNm: RequestBody,
        @Part("UNQ_ID") unqId: RequestBody,
        @Part("UNQ_KY_VAL") unqKyVal: RequestBody,
        @Part("NOTN_DCR") notnDcr: RequestBody,
        @Part("NOTN_CTT") notnCtt: RequestBody,
        @Part("USER_ID") userId: RequestBody,
        @Part file: MultipartBody.Part
    ): Response<ResponseBody>

    @Multipart
    @POST("Ozd_Upload.do")
    suspend fun uploadPjbFile(
        @Part("TST_UNQ_KY_VAL") tstUnqKyVal: RequestBody,
        @Part("DIV") divV: RequestBody, // 신규면 INSERT, 수정이면 update
        @Part("CLASS") classV: RequestBody, // FRM:정주기, JOB:작업전회의, FRM_MNT:점검관리, ETC_FRM:일반양식
        @Part("REGPR_ID") regPrId: RequestBody,
        @Part("REGPR_NM") regPrNm: RequestBody,
        @Part("UNQ_ID") unqId: RequestBody,
        @Part("UNQ_KY_VAL") unqKyVal: RequestBody,
        @Part("USER_ID") userId: RequestBody,
        @Part file: MultipartBody.Part
    ): ResponseBody

    @Multipart
    @POST("Ozd_Upload.do")
    suspend fun uploadFormNoteFile(
        @Part("FRM_UNQ_KY_VAL") tstUnqKyVal: RequestBody,
        @Part("UNQ_KY_VAL") unqKyVal: RequestBody,
        @Part("DIV") divV: RequestBody, // 신규면 INSERT, 수정이면 update
        @Part("CLASS") classV: RequestBody, // FRM:정주기, JOB:작업전회의, FRM_MNT:점검관리, ETC_FRM:일반양식
        @Part("REGPR_ID") regPrId: RequestBody,
        @Part("REGPR_NM") regPrNm: RequestBody,
        @Part("UNQ_ID") unqId: RequestBody,
        @Part("TITL_NM") titlNm: RequestBody,
        @Part("FRM_CFY") frmCfy: RequestBody,
        @Part("USER_ID") userId: RequestBody,
        @Part file: MultipartBody.Part
    ): ResponseBody
}

//val baseUrl = "http://10.53.0.21:7200/"
var baseUrl = "http://10.53.0.21:8200/"
val baseUrlLogIn = "http://10.53.0.21/"

fun createRetrofitService(): ApiService {
    // 로그 인터셉터 설정
    val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("API_LOG", message)
    }.apply {
        // BODY: 요청/응답 전체 보기 (URL, Headers, Body 포함)
        level = HttpLoggingInterceptor.Level.BODY
    }

    val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(ScalarsConverterFactory.create())
        .build()

    return retrofit.create(ApiService::class.java)
}

fun createLogInRetrofitService(): ApiService {
    // 로그 인터셉터 설정
    val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("API_LOG", "[ LogIn ] "+message)
    }.apply {
        // BODY: 요청/응답 전체 보기 (URL, Headers, Body 포함)
        level = HttpLoggingInterceptor.Level.BODY
    }

    val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    val retrofit = Retrofit.Builder()
        .baseUrl(baseUrlLogIn)
        .client(client)
        .addConverterFactory(ScalarsConverterFactory.create())
        .build()

    return retrofit.create(ApiService::class.java)
}

fun createRetrofitUploadService(): ApiService {
    // 로그 인터셉터 설정
    val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("API_LOG", "[ Upload ] "+message)
    }.apply {
        // BODY: 요청/응답 전체 보기 (URL, Headers, Body 포함)
        level = HttpLoggingInterceptor.Level.BODY
    }

    val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    return retrofit.create(ApiService::class.java)
}

data class EtcJobFormDetail(
    val WRK_TRGT_NM: String,
    val REGPR_ID: String,
    val FM_MTNG_DY: String,
    val PPCD: String,
    val PRCDOC_RVSN_NO: String,
    val MTNG_TITL: String,
    val MTNG_PLC_NM: String,
    val FRM_NM: String,
    val MTNG_HSMPR_ID: String,
    val HOGI: String,
    val ATFL_PHCL_NM: String,
    val REGPR_NM: String,
    val WRKOR_NO: String,
    val UNQ_KY_VAL: Int,
    val PRCDOC_NO: String,
    val FM_RG_DT: String,
    val FRM_CFY: String,
    val WRK_NM: String,
    val MTNG_DY: String,
    val WRK_SCTN_NM: String,
    val RG_DT: String
)

data class BoardListItem(
    val GRUP_CFY_CD: String,
    val BLBR_TITL_NM: String,
    val BLBR_UNQ_KY_VAL: Int,
    val MDF_DT: String,
    val FIRST_INPPR_ID: String,
    val FIRST_INPT_DT: String,
    val BLBR_CTT: String,
    val FIRST_INPPR_NM: String,
    val UPDR_ID: String,
    val LISTNUM: Int,
    val FM_MDF_DT: String,
    val UPDR_NM: String
) : Serializable

data class DocItem(
    val PRCDOC_NM: String,
    val REGPR_ID: String,
    val TST_UNQ_KY_VAL: Int,
    val UNQ_KY_VAL: Int,
    val PRSTS_CFY_NM: String,
    val CHKPR_ID: String,
    val CHKPR_FNM: String,
    val CNMR_ID: String,
    val CNMR_FNM: String,
    val ATWT_ID: String,
    val ATWT_FNM: String,
    val ATWT_RQST_YN: String,
    val REGPR_NM: String,
    val WRKOR_NO: String,
    val PRCDOC_NO: String,
    val PRCDOC_CFY: String,
    val CHCK_DT: String,
    val TITL_NM: String,
    val FM_RG_DT: String,
    val FRM_UNQ_KY_VAL: Int,
    val CHCK_STRT_DT: String,
    val ATWT_PPL_CNT: Int,
    val ATCT_NM: String,
    val ATCT_CFY: String,
    val PRSTS_CFY: String,
    val CHCK_END_DT: String,
    val JOB_FNAME1: String,
    val OZD_FNAME1: String,
    val FNAME1: String?,
    val FNAME2: String?,
    val FNAME3: String?,
    val FNAME4: String?,
    val FNAME5: String?,
    val RG_DT: String,
    val DOC_TYP: String,
    val DOC_PART_NO: String
) : Serializable

data class CheckFormTypeItem(
    val PRCDOC_NM: String,
    val REGPR_ID: String,
    val PRCDOC_RVSN_NO: String,
    val ATFL_CNT: Int,
    val ATFL_PHCL_NM: String,
    val LISTNUM: Int,
    val REGPR_NM: String,
    val PRCDOC_CFY: String,
    val PRCDOC_NO: String,
    val FM_RG_DT: String,
    val PRCDOC_UNQ_KY_VAL: Int,
    val FRM_UNQ_KY_VAL: Int,
    val DOC_TYP: String,
    val ATCT_NM: String,
    val PRCDOC_CFY_NM: String,
    val RG_DT: String
) : Serializable

data class ChatMessageItem(
    val REGPR_ID: String,
    val TST_UNQ_KY_VAL: Int,
    val FRM_CFY: String,
    val MSG_CTT: String,
    val RELTN_SCTN_NM: String,
    val REGPR_NM: String,
    val RG_DT: String
)

data class OutcomeHistoryItem(
    val FM_RG_DT: String,
    val AGMST_VAL: String
) : Serializable

data class OutcomeItem(
    val REGPR_ID: String,
    val TST_UNQ_KY_VAL: Int,
    val RMK_NM: String,
    val TH1_ITM_NM: String,
    val REGPR_NM: String,
    val UNQ_KY_VAL: Int,
    val FM_RG_DT: String,
    val OZD_FNAME1: String,
    val CHCK_YN: String,
    val FRM_UNQ_KY_VAL: Int,
    val CHCK_YN_NM: String,
    val FNAME1: String?,
    val FNAME2: String?,
    val UNQ_ID: String,
    val RG_DT: String
) : Serializable

data class WordsItem(
    val PRCDOC_NM: String,
    val REGPR_ID: String,
    val DIVS_CD: String,
    val PPCD: String,
    val PRCDOC_RVSN_NO: String,
    val WRGD_CTT: String,
    val LISTNUM: Int,
    val DOC_PART_NO: String,
    val REGPR_NM: String,
    val RRD_CFY: String,
    val PRCDOC_CFY: String,
    val PRCDOC_NO: String,
    val FM_RG_DT: String,
    val PRCDOC_UNQ_KY_VAL: Int,
    val DOC_TYP: String,
    val ATCT_NM: String,
    val RG_DT: String,
): Serializable

data class SignItem(
    val APLPR_NM: String,
    val APLPR_ID: String,
    val SIGN_DATA1: String,
    val SIGN_DATA2: String,
    val SIGN_DATA3: String,
    val SIGN_DATA4: String,
    val SIGN_DATA5: String,
    val SIGN_DATA6: String,
    val SIGN_DATA7: String,
    val SIGN_DATA8: String,
    val SIGN_DATA9: String,
    val SIGN_DATA10: String,
    val OZR_SIGN: String) : Serializable

object UserInfo {
    var JIKJE5: String? = null
    var HEADQUARTER: String? = null
    var PLANT: String? = null
    var JIKJE3: String? = null
    var SAJIN_URL: String? = null
    var JIKJE4: String? = null
    var HANJA_NAME: String? = null
    var JIKJE1: String? = null
    var JIKJE2: String? = null
    var USER_ID: String? = null
    var JIKWI: String? = null
    var DEPT_NM: String? = null
    var EMAIL: String? = null
    var PLANT_DESC: String? = null
    var EMGRD_NM: String? = null
    var JIKJE: String? = null
    var PERSG: String? = null
    var UP_CODE: String? = null
    var OFFICE_TEL: String? = null
    var EMGRD: String? = null
    var UNIT_TYPE: String? = null
    var JJTXT1: String? = null
    var JJTXT2: String? = null
    var EMGRP_NM: String? = null
    var JJTXT3: String? = null
    var JJTXT4: String? = null
    var JJTXT5: String? = null
    var JJTXT: String? = null
    var USER_NAME: String? = null
    var DUP_FLAG: String? = null
    var EMGRP: String? = null
    var DEPT_CD: String? = null
    var ENG_NAME: String? = null
    var TYPE_CD: String? = null
    var PCODE: String? = null
    var CEL_TEL: String? = null
    var TYPE_DESC: String? = null
}

data class FormItem(
    val REGPR_ID: String,
    val FM_RG_DT: String,
    val DIVS_CD: String,
    val FRM_CFY: String,
    val PPCD: String,
    val FRM_CFY_NM: String,
    val FRM_UNQ_KY_VAL: Int,
    val FRM_NM: String,
    val ATFL_PHCL_NM: String,
    val REGPR_NM: String,
    val RG_DT: String,
    val OZD_FNAME1: String
)

data class FormNoteItem(
    val REGPR_ID: String,
    val TITL_NM: String,
    val FM_RG_DT: String,
    val DIVS_CD: String,
    val FRM_CFY: String,
    val PPCD: String,
    val FRM_CFY_NM: String,
    val FRM_UNQ_KY_VAL: Int,
    val UNQ_KY_VAL: Int,
    val FRM_NM: String,
    val REGPR_NM: String,
    val RG_DT: String,
    val OZD_FNAME1: String,
    val PDF_FNAME1: String
)

class DocListItemAdapter(context: Context, private val items: List<DocItem>) :
    ArrayAdapter<DocItem>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_procedure, parent, false)

        val defaultColor = ContextCompat.getColor(context, R.color.item_background)
        view.setBackgroundColor(defaultColor)

        val drawable =
            ContextCompat.getDrawable(context, R.drawable.border_item) as GradientDrawable
        drawable.setColor(defaultColor)
        view.background = drawable

        val item = items[position]

        if (UserInfo.USER_ID == item.REGPR_ID) {
            view.setBackgroundResource(R.drawable.border_item_my)
        }

        val titleTextView = view.findViewById<TextView>(R.id.title)
        val subTitleTextView = view.findViewById<TextView>(R.id.sub_title)
        val periodTextView = view.findViewById<TextView>(R.id.period)
        val nameTextView = view.findViewById<TextView>(R.id.name)
        val statusTextView = view.findViewById<TextView>(R.id.status)
        val dateTextView = view.findViewById<TextView>(R.id.date)

        // PRSTS_CFY_NM 이 "수행"이면 글자색을 빨간색으로
        if (item.PRSTS_CFY_NM == "수행") {
            statusTextView.setTextColor(Color.RED)
        }

        titleTextView.text = item.TITL_NM
        subTitleTextView.text = "${item.PRCDOC_NO}, ${item.PRCDOC_NM}"
        periodTextView.text = item.CHCK_DT
        nameTextView.text = item.CHKPR_FNM
        statusTextView.text = item.PRSTS_CFY_NM
        dateTextView.text = item.FM_RG_DT

        return view
    }
}

class CheckFormTypeListItemAdapter(
    context: Context,
    private val items: List<CheckFormTypeItem>,
    private val sharedPreferences: SharedPreferences
) :
    ArrayAdapter<CheckFormTypeItem>(context, 0, items) {

    private fun decodeHtml(encodedString: String): String {
        return StringEscapeUtils.unescapeHtml4(encodedString)
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_checkformtype, parent, false)

        val item = items[position]

        val titleTextView = view.findViewById<TextView>(R.id.title)
        val subTitleTextView = view.findViewById<TextView>(R.id.sub_title)
        val revTextView = view.findViewById<TextView>(R.id.rev)

        titleTextView.text = decodeHtml(item.ATCT_NM)
        subTitleTextView.text = decodeHtml("${item.PRCDOC_NO}, ${item.PRCDOC_NM}")
        revTextView.text = "개정번호 : " + decodeHtml(item.PRCDOC_RVSN_NO)

        val defaultColor = ContextCompat.getColor(context, R.color.item_background)
        val storedColor = sharedPreferences.getInt(item.PRCDOC_NO, defaultColor)
        view.setBackgroundColor(storedColor)

        val drawable =
            ContextCompat.getDrawable(context, R.drawable.border_item) as GradientDrawable
        drawable.setColor(storedColor)
        view.background = drawable

        if (isColorDark(storedColor)) {
            titleTextView.setTextColor(Color.WHITE)
            subTitleTextView.setTextColor(Color.WHITE)
            revTextView.setTextColor(Color.WHITE)
        } else {
            titleTextView.setTextColor(Color.BLACK)
            subTitleTextView.setTextColor(Color.BLACK)
            revTextView.setTextColor(Color.BLACK)
        }
        return view
    }

    private fun isColorDark(color: Int): Boolean {
        val darkness =
            1 - (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255
        return darkness >= 0.5
    }
}

class PeriodListItemAdapter(
    context: Context,
    private val items: List<DocItem>,
    private val listener: PeriodListItemListener,
    private val primaryExternalStorage: File,
    private val testTitle: String = "시험수행"
) :
    ArrayAdapter<DocItem>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_period, parent, false)

        val defaultColor = ContextCompat.getColor(context, R.color.item_background)
        view.setBackgroundColor(defaultColor)

        val drawable =
            ContextCompat.getDrawable(context, R.drawable.border_item) as GradientDrawable
        drawable.setColor(defaultColor)
        view.background = drawable

        val item = items[position]

        if (UserInfo.USER_ID == item.REGPR_ID || UserInfo.USER_ID == item.CHKPR_ID || UserInfo.USER_ID == item.CNMR_ID || UserInfo.USER_ID == item.ATWT_ID) {
            view.setBackgroundResource(R.drawable.border_item_my)
        }

        val titleTextView = view.findViewById<TextView>(R.id.title)
        val subTitleTextView = view.findViewById<TextView>(R.id.sub_title)
        val periodTextView = view.findViewById<TextView>(R.id.period)
        val nameTextView = view.findViewById<TextView>(R.id.name)
        val statusTextView = view.findViewById<TextView>(R.id.status)
        val dateTextView = view.findViewById<TextView>(R.id.date)
        val buttonPjbView = view.findViewById<MaterialButton>(R.id.button_pjb)
        val buttonTestView = view.findViewById<MaterialButton>(R.id.button_test)

        titleTextView.text = item.TITL_NM
        subTitleTextView.text = "${item.PRCDOC_NO}, ${item.PRCDOC_NM}"
        periodTextView.text = item.CHCK_DT
        nameTextView.text = item.CHKPR_FNM
        statusTextView.text = item.PRSTS_CFY_NM
        dateTextView.text = item.FM_RG_DT

        buttonTestView.text = testTitle

        buttonPjbView.setOnClickListener {
            //여기
            var fileNames = listOfNotNull(
                item.JOB_FNAME1
            )

            fileNames = fileNames.filter { it.isNotEmpty() }
            fileNames = fileNames.map { it.replace(".ozr", ".ozd") }
            fileNames = fileNames.map { baseUrl + "upload/" + it }

            downloadFiles2(
                fileNames,
                fileNames.map { "$primaryExternalStorage/${it.substringAfterLast("/")}" },
                (context as? MasterActivity)
            ) {

                listener.onPJBButtonClick(
                    items[position],

                    DocItemData(
                        items[position].TST_UNQ_KY_VAL,
                        items[position].UNQ_KY_VAL,
                        "[PJB] " + items[position].TITL_NM,
                        fileNames.map { it.substringAfterLast("/") },
                        1,
                        ""
                    ),
                )
            }
        }

        if (item.PRSTS_CFY == "A") {
            buttonTestView.visibility = View.INVISIBLE
        } else {
            buttonTestView.visibility = View.VISIBLE
        }

        buttonTestView.setOnClickListener {
            var isFirst = true

            if (!items[position].OZD_FNAME1.isEmpty()) {
                isFirst = false

                var fileNames = listOfNotNull(
                    item.OZD_FNAME1
                )

                fileNames = fileNames.filter { it.isNotEmpty() }
                fileNames = fileNames.map { it.replace(".ozr", ".ozd") }
                fileNames = fileNames.map { baseUrl + "upload/" + it }

                var originFileNames = listOfNotNull(
                    items[position].FNAME1,
                    items[position].FNAME2,
                    items[position].FNAME3,
                    items[position].FNAME4,
                    items[position].FNAME5
                )

                fileNames = fileNames.filter { it.isNotEmpty() }

                downloadFiles2(
                    fileNames,
                    fileNames.map { "$primaryExternalStorage/${it.substringAfterLast("/")}" },
                    (context as? MasterActivity)
                ) {

                    listener.onTestButtonClick(
                        items[position],
                        DocItemData(
                            items[position].TST_UNQ_KY_VAL,
                            items[position].UNQ_KY_VAL,
                            items[position].TITL_NM,
                            fileNames.map { it.substringAfterLast("/") },
                            originFileNames.size,
                            "",
                            isFirst
                        ),
                    )
                }
            } else {
                var fileNames = listOfNotNull(
                    items[position].FNAME1,
                    items[position].FNAME2,
                    items[position].FNAME3,
                    items[position].FNAME4,
                    items[position].FNAME5
                )

                fileNames = fileNames.filter { it.isNotEmpty() }
                fileNames = fileNames.map { it.replace(".ozr", ".ozd") }
                fileNames = fileNames.map { baseUrl + "ozd/" + it }

                val externalStorageVolumes =
                    context.getExternalFilesDirs(null)
                val primaryExternalStorage = externalStorageVolumes[0]

                downloadFiles2(
                    fileNames,
                    fileNames.map { "$primaryExternalStorage/${it.substringAfterLast("/")}" },
                    (context as? MasterActivity)
                ) {

                    listener.onTestButtonClick(
                        items[position], DocItemData(
                            items[position].TST_UNQ_KY_VAL,
                            items[position].UNQ_KY_VAL,
                            items[position].PRCDOC_NM,
                            fileNames.map { it.substringAfterLast("/") },
                            fileNames.size,
                            "",
                            isFirst
                        )
                    )
                }
            }


        }

        return view
    }
}

class OutcomeListItemAdapter(context: Context, private val items: List<OutcomeItem>) :
    ArrayAdapter<OutcomeItem>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val item = items[position]

        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_outcome, parent, false)

        val defaultColor = ContextCompat.getColor(context, R.color.item_background)
        view.setBackgroundColor(defaultColor)

        val drawable =
            ContextCompat.getDrawable(context, R.drawable.border_item) as GradientDrawable
        drawable.setColor(defaultColor)
        view.background = drawable

        val title = view.findViewById<TextView>(R.id.title)
        val unqId = view.findViewById<TextView>(R.id.unq_id)
        val summary = view.findViewById<TextView>(R.id.summary)

        summary.text = ""

        if (item.REGPR_ID.isNotEmpty()) {
            view.setBackgroundResource(R.drawable.border_item_my)
            summary.text = "[" + item.CHCK_YN + "] " + item.RMK_NM
        }

        title.text = item.TH1_ITM_NM
        unqId.text = item.UNQ_ID

        return view
    }
}

class WordsListItemAdapter(context: Context, private val items: List<WordsItem>, private var inputWords: String) :
    ArrayAdapter<WordsItem>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val item = items[position]

        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_words, parent, false)

        val title = view.findViewById<TextView>(R.id.title)
        title.text = item.WRGD_CTT

        val defaultColor = ContextCompat.getColor(context, R.color.item_background)
        view.setBackgroundColor(defaultColor)

        val drawable =
            ContextCompat.getDrawable(context, R.drawable.border_item) as GradientDrawable
        drawable.setColor(defaultColor)
        view.background = drawable

        if (inputWords.isNotEmpty() && inputWords.contains(item.WRGD_CTT.trim())) {
            view.setBackgroundResource(R.drawable.border_item_my)
        }

        return view
    }

    fun changeBackground(inputWords: String) {
        this.inputWords = inputWords
        notifyDataSetChanged()
    }
}

class FormListItemAdapter(context: Context, private val items: List<FormItem>) :
    ArrayAdapter<FormItem>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_new_note, parent, false)

        val item = items[position]
        val titleTextView = view.findViewById<TextView>(R.id.title)
        val nameTextView = view.findViewById<TextView>(R.id.name)
        val dateTextView = view.findViewById<TextView>(R.id.date)

        titleTextView.text = item.FRM_NM
        nameTextView.text = item.REGPR_NM
        dateTextView.text = item.FM_RG_DT

        return view
    }
}

class FormNoteListItemAdapter(context: Context, private val items: List<FormNoteItem>) :
    ArrayAdapter<FormNoteItem>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_note, parent, false)

        val defaultColor = ContextCompat.getColor(context, R.color.item_background)
        view.setBackgroundColor(defaultColor)

        val drawable =
            ContextCompat.getDrawable(context, R.drawable.border_item) as GradientDrawable
        drawable.setColor(defaultColor)
        view.background = drawable

        val item = items[position]

        if (UserInfo.USER_ID == item.REGPR_ID) {
            view.setBackgroundResource(R.drawable.border_item_my)
        }

        val titleTextView = view.findViewById<TextView>(R.id.title)
        val subTitleTextView = view.findViewById<TextView>(R.id.sub_title)
        val nameTextView = view.findViewById<TextView>(R.id.name)
        val dateTextView = view.findViewById<TextView>(R.id.date)

        titleTextView.text = item.TITL_NM
        subTitleTextView.text = item.FRM_NM
        nameTextView.text = item.REGPR_NM
        dateTextView.text = item.FM_RG_DT

        return view
    }
}

fun parsePjbData(jsonData: String): EtcJobFormDetail {
    val jsonObject = JSONObject(jsonData)
    val jsonObject2 = jsonObject.getJSONObject("EtcJobFormDetail")

    return EtcJobFormDetail(
        WRK_TRGT_NM = jsonObject2.optString("WRK_TRGT_NM"),
        REGPR_ID = jsonObject2.optString("REGPR_ID"),
        FM_MTNG_DY = jsonObject2.optString("FM_MTNG_DY"),
        PPCD = jsonObject2.optString("PPCD"),
        PRCDOC_RVSN_NO = jsonObject2.optString("PRCDOC_RVSN_NO"),
        MTNG_TITL = jsonObject2.optString("MTNG_TITL"),
        MTNG_PLC_NM = jsonObject2.optString("MTNG_PLC_NM"),
        FRM_NM = jsonObject2.optString("FRM_NM"),
        MTNG_HSMPR_ID = jsonObject2.optString("MTNG_HSMPR_ID"),
        HOGI = jsonObject2.optString("HOGI"),
        ATFL_PHCL_NM = jsonObject2.optString("ATFL_PHCL_NM"),
        REGPR_NM = jsonObject2.optString("REGPR_NM"),
        WRKOR_NO = jsonObject2.optString("WRKOR_NO"),
        UNQ_KY_VAL = jsonObject2.optInt("UNQ_KY_VAL"),
        PRCDOC_NO = jsonObject2.optString("PRCDOC_NO"),
        FM_RG_DT = jsonObject2.optString("FM_RG_DT"),
        FRM_CFY = jsonObject2.optString("FRM_CFY"),
        WRK_NM = jsonObject2.optString("WRK_NM"),
        MTNG_DY = jsonObject2.optString("MTNG_DY"),
        WRK_SCTN_NM = jsonObject2.optString("WRK_SCTN_NM"),
        RG_DT = jsonObject2.optString("RG_DT")
    )
}

fun parseJsonChatMessages(jsonData: String): List<ChatMessageItem> {
    val jsonObject = JSONObject(jsonData)
    val jsonArray = jsonObject.getJSONArray("MessageList")

    val items = mutableListOf<ChatMessageItem>()

    for (i in 0 until jsonArray.length()) {
        val jsonObject = jsonArray.getJSONObject(i)
        val item = ChatMessageItem(
            REGPR_ID = jsonObject.optString("REGPR_ID"),
            TST_UNQ_KY_VAL = jsonObject.optInt("TST_UNQ_KY_VAL"),
            FRM_CFY = StringEscapeUtils.unescapeHtml4(jsonObject.optString("FRM_CFY")),
            MSG_CTT = StringEscapeUtils.unescapeHtml4(jsonObject.optString("MSG_CTT")),
            RELTN_SCTN_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("RELTN_SCTN_NM")),
            REGPR_NM = jsonObject.optString("REGPR_NM"),
            RG_DT = jsonObject.optString("RG_DT")
        )

        items.add(item)
    }

    return items
}

fun parseJsonDocList(jsonData: String): List<DocItem> {
    val jsonObject = JSONObject(jsonData)

    val jsonArray = jsonObject.getJSONArray("examList")

    val items = mutableListOf<DocItem>()

    for (i in 0 until jsonArray.length()) {
        val jsonObject = jsonArray.getJSONObject(i)
        val item = DocItem(
            PRCDOC_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("PRCDOC_NM")),
            REGPR_ID = StringEscapeUtils.unescapeHtml4(jsonObject.optString("REGPR_ID")),
            TST_UNQ_KY_VAL = jsonObject.getInt("TST_UNQ_KY_VAL"),
            PRSTS_CFY_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("PRSTS_CFY_NM")),
            CHKPR_FNM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("CHKPR_FNM")),
            ATWT_RQST_YN = StringEscapeUtils.unescapeHtml4(jsonObject.optString("ATWT_RQST_YN")),
            REGPR_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("REGPR_NM")),
            WRKOR_NO = StringEscapeUtils.unescapeHtml4(jsonObject.optString("WRKOR_NO")),
            PRCDOC_NO = StringEscapeUtils.unescapeHtml4(jsonObject.optString("PRCDOC_NO")),
            PRCDOC_CFY = StringEscapeUtils.unescapeHtml4(jsonObject.optString("PRCDOC_CFY")),
            CHCK_DT = StringEscapeUtils.unescapeHtml4(jsonObject.optString("CHCK_DT")),
            TITL_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("TITL_NM")),
            FM_RG_DT = StringEscapeUtils.unescapeHtml4(jsonObject.optString("FM_RG_DT")),
            FRM_UNQ_KY_VAL = jsonObject.getInt("FRM_UNQ_KY_VAL"),
            CHCK_STRT_DT = StringEscapeUtils.unescapeHtml4(jsonObject.optString("CHCK_STRT_DT")),
            ATWT_PPL_CNT = jsonObject.optInt("ATWT_PPL_CNT"),
            ATCT_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("ATCT_NM")),
            PRSTS_CFY = StringEscapeUtils.unescapeHtml4(jsonObject.optString("PRSTS_CFY")),
            CHCK_END_DT = StringEscapeUtils.unescapeHtml4(jsonObject.optString("CHCK_END_DT")),
            OZD_FNAME1 = StringEscapeUtils.unescapeHtml4(jsonObject.optString("OZD_FNAME1")),
            FNAME1 = StringEscapeUtils.unescapeHtml4(jsonObject.optString("FNAME1")),
            FNAME2 = StringEscapeUtils.unescapeHtml4(jsonObject.optString("FNAME2")),
            FNAME3 = StringEscapeUtils.unescapeHtml4(jsonObject.optString("FNAME3")),
            FNAME4 = StringEscapeUtils.unescapeHtml4(jsonObject.optString("FNAME4")),
            FNAME5 = StringEscapeUtils.unescapeHtml4(jsonObject.optString("FNAME5")),
            RG_DT = StringEscapeUtils.unescapeHtml4(jsonObject.optString("RG_DT")),
            ATCT_CFY = StringEscapeUtils.unescapeHtml4(jsonObject.optString("ATCT_CFY")),
            JOB_FNAME1 = StringEscapeUtils.unescapeHtml4(jsonObject.optString("JOB_FNAME1")),
            UNQ_KY_VAL = jsonObject.optInt("UNQ_KY_VAL"),
            DOC_TYP = StringEscapeUtils.unescapeHtml4(jsonObject.optString("DOC_TYP")),
            DOC_PART_NO = StringEscapeUtils.unescapeHtml4(jsonObject.optString("DOC_PART_NO")),
            CHKPR_ID = StringEscapeUtils.unescapeHtml4(jsonObject.optString("CHKPR_ID")),
            CNMR_ID = StringEscapeUtils.unescapeHtml4(jsonObject.optString("CNMR_ID")),
            CNMR_FNM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("CNMR_FNM")),
            ATWT_ID = StringEscapeUtils.unescapeHtml4(jsonObject.optString("ATWT_ID")),
            ATWT_FNM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("ATWT_FNM")),
        )
        items.add(item)
    }

    return items
}

fun parseBoardList(jsonData: String): List<BoardListItem> {
    val jsonObject = JSONObject(jsonData)
    val jsonArray = jsonObject.getJSONArray("boardList")

    val items = mutableListOf<BoardListItem>()

    for (i in 0 until jsonArray.length()) {
        val jsonObject = jsonArray.getJSONObject(i)
        val item = BoardListItem(
            GRUP_CFY_CD = jsonObject.optString("GRUP_CFY_CD"),
            BLBR_TITL_NM = jsonObject.optString("BLBR_TITL_NM"),
            BLBR_UNQ_KY_VAL = jsonObject.optInt("BLBR_UNQ_KY_VAL"),
            MDF_DT = jsonObject.optString("MDF_DT"),
            FIRST_INPPR_ID = jsonObject.optString("FIRST_INPPR_ID"),
            FIRST_INPT_DT = jsonObject.optString("FIRST_INPT_DT"),
            BLBR_CTT = jsonObject.optString("BLBR_CTT"),
            FIRST_INPPR_NM = jsonObject.optString("FIRST_INPPR_NM"),
            UPDR_ID = jsonObject.optString("UPDR_ID"),
            LISTNUM = jsonObject.optInt("LISTNUM"),
            FM_MDF_DT = jsonObject.optString("FM_MDF_DT"),
            UPDR_NM = jsonObject.optString("UPDR_NM")
        )
        items.add(item)
    }

    return items
}

fun parseCheckFormTypeList(jsonData: String): List<CheckFormTypeItem> {
    val jsonObject = JSONObject(jsonData)

    val jsonArray = jsonObject.getJSONArray("formList")

    val items = mutableListOf<CheckFormTypeItem>()

    for (i in 0 until jsonArray.length()) {
        val jsonObject = jsonArray.getJSONObject(i)
        val item = CheckFormTypeItem(
            PRCDOC_NM = jsonObject.optString("PRCDOC_NM"),
            REGPR_ID = jsonObject.optString("REGPR_ID"),
            PRCDOC_RVSN_NO = jsonObject.optString("PRCDOC_RVSN_NO"),
            ATFL_CNT = jsonObject.optInt("ATFL_CNT"),
            ATFL_PHCL_NM = jsonObject.optString("ATFL_PHCL_NM"),
            LISTNUM = jsonObject.optInt("LISTNUM"),
            REGPR_NM = jsonObject.optString("REGPR_NM"),
            PRCDOC_CFY = jsonObject.optString("PRCDOC_CFY"),
            PRCDOC_NO = jsonObject.optString("PRCDOC_NO"),
            FM_RG_DT = jsonObject.optString("FM_RG_DT"),
            PRCDOC_UNQ_KY_VAL = jsonObject.optInt("PRCDOC_UNQ_KY_VAL"),
            FRM_UNQ_KY_VAL = jsonObject.optInt("FRM_UNQ_KY_VAL"),
            DOC_TYP = jsonObject.optString("DOC_TYP"),
            ATCT_NM = jsonObject.optString("ATCT_NM"),
            PRCDOC_CFY_NM = jsonObject.optString("PRCDOC_CFY_NM"),
            RG_DT = jsonObject.optString("RG_DT")
        )
        items.add(item)
    }

    return items
}

fun parseJsonUser(jsonData: String) {
    val jsonObject = JSONObject(jsonData)

    UserInfo.JIKJE5 = jsonObject.optString("JIKJE5")
    UserInfo.HEADQUARTER = jsonObject.optString("HEADQUARTER")
    UserInfo.PLANT = jsonObject.optString("PLANT")
    UserInfo.JIKJE3 = jsonObject.optString("JIKJE3")
    UserInfo.SAJIN_URL = jsonObject.optString("SAJIN_URL")
    UserInfo.JIKJE4 = jsonObject.optString("JIKJE4")
    UserInfo.HANJA_NAME = jsonObject.optString("HANJA_NAME")
    UserInfo.JIKJE1 = jsonObject.optString("JIKJE1")
    UserInfo.JIKJE2 = jsonObject.optString("JIKJE2")
    UserInfo.USER_ID = jsonObject.optString("USER_ID")
    UserInfo.JIKWI = jsonObject.optString("JIKWI")
    UserInfo.DEPT_NM = jsonObject.optString("DEPT_NM")
    UserInfo.EMAIL = jsonObject.optString("EMAIL")
    UserInfo.PLANT_DESC = jsonObject.optString("PLANT_DESC")
    UserInfo.EMGRD_NM = jsonObject.optString("EMGRD_NM")
    UserInfo.JIKJE = jsonObject.optString("JIKJE")
    UserInfo.PERSG = jsonObject.optString("PERSG")
    UserInfo.UP_CODE = jsonObject.optString("UP_CODE")
    UserInfo.OFFICE_TEL = jsonObject.optString("OFFICE_TEL")
    UserInfo.EMGRD = jsonObject.optString("EMGRD")
    UserInfo.UNIT_TYPE = jsonObject.optString("UNIT_TYPE")
    UserInfo.JJTXT1 = jsonObject.optString("JJTXT1")
    UserInfo.JJTXT2 = jsonObject.optString("JJTXT2")
    UserInfo.EMGRP_NM = jsonObject.optString("EMGRP_NM")
    UserInfo.JJTXT3 = jsonObject.optString("JJTXT3")
    UserInfo.JJTXT4 = jsonObject.optString("JJTXT4")
    UserInfo.JJTXT5 = jsonObject.optString("JJTXT5")
    UserInfo.JJTXT = jsonObject.optString("JJTXT")
    UserInfo.USER_NAME = jsonObject.optString("USER_NAME")
    UserInfo.DUP_FLAG = jsonObject.optString("DUP_FLAG")
    UserInfo.EMGRP = jsonObject.optString("EMGRP")
    UserInfo.DEPT_CD = jsonObject.optString("DEPT_CD")
    UserInfo.ENG_NAME = jsonObject.optString("ENG_NAME")
    UserInfo.TYPE_CD = jsonObject.optString("TYPE_CD")
    UserInfo.PCODE = jsonObject.optString("PCODE")
    UserInfo.CEL_TEL = jsonObject.optString("CEL_TEL")
    UserInfo.TYPE_DESC = jsonObject.optString("TYPE_DESC")
}

fun parseJsonOutcomeHistoryList(jsonData: String): List<OutcomeHistoryItem> {
    val jsonObject = JSONObject(jsonData)

    val jsonArray = jsonObject.getJSONArray("OutcomeItemHistoryList")

    val items = mutableListOf<OutcomeHistoryItem>()

    for (i in 0 until jsonArray.length()) {
        val jsonObject = jsonArray.getJSONObject(i)
        val item = OutcomeHistoryItem(
            FM_RG_DT = jsonObject.optString("FM_RG_DT"),
            AGMST_VAL = jsonObject.optString("AGMST_VAL"),
        )
        items.add(item)
    }

    return items
}

fun parseJsonOutcomeList(jsonData: String): List<OutcomeItem> {
    val jsonObject = JSONObject(jsonData)

    val jsonArray = jsonObject.getJSONArray("OutcomeItemList")

    val items = mutableListOf<OutcomeItem>()

    for (i in 0 until jsonArray.length()) {
        val jsonObject = jsonArray.getJSONObject(i)
        val item = OutcomeItem(
            REGPR_ID = jsonObject.optString("REGPR_ID"),
            TST_UNQ_KY_VAL = jsonObject.optInt("TST_UNQ_KY_VAL"),
            RMK_NM = jsonObject.optString("RMK_NM"),
            TH1_ITM_NM = jsonObject.optString("TH1_ITM_NM"),
            REGPR_NM = jsonObject.optString("REGPR_NM"),
            UNQ_KY_VAL = jsonObject.optInt("UNQ_KY_VAL"),
            FM_RG_DT = jsonObject.optString("FM_RG_DT"),
            OZD_FNAME1 = jsonObject.optString("OZD_FNAME1"),
            CHCK_YN = jsonObject.optString("CHCK_YN"),
            FRM_UNQ_KY_VAL = jsonObject.optInt("FRM_UNQ_KY_VAL"),
            CHCK_YN_NM = jsonObject.optString("CHCK_YN_NM"),
            FNAME1 = jsonObject.optString("FNAME1"),
            FNAME2 = jsonObject.optString("FNAME2"),
            UNQ_ID = jsonObject.optString("UNQ_ID"),
            RG_DT = jsonObject.optString("RG_DT"),
        )

        items.add(item)
    }

    return items
}

fun parseJsonWordsList(jsonData: String): List<WordsItem> {
    val jsonObject = JSONObject(jsonData)
    val jsonArray = jsonObject.getJSONArray("wordsList")

    val items = mutableListOf<WordsItem>()

    for (i in 0 until jsonArray.length()) {
        val jsonObject = jsonArray.getJSONObject(i)
        val item = WordsItem(
            PRCDOC_NM = jsonObject.optString("PRCDOC_NM"),
            REGPR_ID = jsonObject.optString("REGPR_ID"),
            DIVS_CD = jsonObject.optString("DIVS_CD"),
            PPCD = jsonObject.optString("PPCD"),
            PRCDOC_RVSN_NO = jsonObject.optString("PRCDOC_RVSN_NO"),
            WRGD_CTT = jsonObject.optString("WRGD_CTT"),
            LISTNUM = jsonObject.optInt("LISTNUM"),
            DOC_PART_NO = jsonObject.optString("DOC_PART_NO"),
            REGPR_NM = jsonObject.optString("REGPR_NM"),
            RRD_CFY = jsonObject.optString("RRD_CFY"),
            PRCDOC_CFY = jsonObject.optString("PRCDOC_CFY"),
            PRCDOC_NO = jsonObject.optString("PRCDOC_NO"),
            FM_RG_DT = jsonObject.optString("FM_RG_DT"),
            PRCDOC_UNQ_KY_VAL = jsonObject.optInt("PRCDOC_UNQ_KY_VAL"),
            DOC_TYP = jsonObject.optString("DOC_TYP"),
            ATCT_NM = jsonObject.optString("ATCT_NM"),
            RG_DT = jsonObject.optString("RG_DT"),
        )
        items.add(item)
    }

    return items
}

fun parseSignList(jsonData:String): List<SignItem> {
    val jsonObject = JSONObject(jsonData)

    val jsonArray = jsonObject.getJSONArray("signList")

    val items = mutableListOf<SignItem>()

    for (i in 0 until jsonArray.length()) {
        val jsonObject = jsonArray.getJSONObject(i)
        val item = SignItem(
            APLPR_NM = jsonObject.optString("APLPR_NM"),
            APLPR_ID = jsonObject.optString("APLPR_ID"),
            SIGN_DATA1 = jsonObject.optString("SIGN_DATA1"),
            SIGN_DATA2 = jsonObject.optString("SIGN_DATA2"),
            SIGN_DATA3 = jsonObject.optString("SIGN_DATA3"),
            SIGN_DATA4 = jsonObject.optString("SIGN_DATA4"),
            SIGN_DATA5 = jsonObject.optString("SIGN_DATA5"),
            SIGN_DATA6 = jsonObject.optString("SIGN_DATA6"),
            SIGN_DATA7 = jsonObject.optString("SIGN_DATA7"),
            SIGN_DATA8 = jsonObject.optString("SIGN_DATA8"),
            SIGN_DATA9 = jsonObject.optString("SIGN_DATA9"),
            SIGN_DATA10 = jsonObject.optString("SIGN_DATA10"),
            OZR_SIGN = jsonObject.optString("OZR_SIGN"),
        )


        items.add(item)
    }

    return items
}

fun parseJsonFormList(jsonData: String): List<FormItem> {
    val jsonObject = JSONObject(jsonData)

    val jsonArray = jsonObject.getJSONArray("etcFormList")

    val items = mutableListOf<FormItem>()

    for (i in 0 until jsonArray.length()) {
        val jsonObject = jsonArray.getJSONObject(i)
        val item = FormItem(
            REGPR_ID = jsonObject.optString("REGPR_ID"),
            FM_RG_DT = jsonObject.optString("FM_RG_DT"),
            DIVS_CD = jsonObject.optString("DIVS_CD"),
            FRM_CFY = jsonObject.optString("FRM_CFY"),
            PPCD = StringEscapeUtils.unescapeHtml4(jsonObject.optString("PPCD")),
            FRM_CFY_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("FRM_CFY_NM")),
            FRM_UNQ_KY_VAL = jsonObject.getInt("FRM_UNQ_KY_VAL"),
            FRM_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("FRM_NM")),
            ATFL_PHCL_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("ATFL_PHCL_NM")),
            REGPR_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("REGPR_NM")),
            RG_DT = jsonObject.optString("RG_DT"),
            OZD_FNAME1 = jsonObject.optString("OZD_FNAME1"),
        )
        items.add(item)
    }

    return items
}

fun parseJsonFormNoteList(jsonData: String): List<FormNoteItem> {
    val jsonObject = JSONObject(jsonData)

    val jsonArray = jsonObject.getJSONArray("etcOutcomeList")

    val items = mutableListOf<FormNoteItem>()

    for (i in 0 until jsonArray.length()) {
        val jsonObject = jsonArray.getJSONObject(i)
        val item = FormNoteItem(
            REGPR_ID = jsonObject.optString("REGPR_ID"),
            TITL_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("TITL_NM")),
            FM_RG_DT = jsonObject.optString("FM_RG_DT"),
            DIVS_CD = jsonObject.optString("DIVS_CD"),
            FRM_CFY = jsonObject.optString("FRM_CFY"),
            PPCD = jsonObject.optString("PPCD"),
            FRM_CFY_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("FRM_CFY_NM")),
            FRM_UNQ_KY_VAL = jsonObject.getInt("FRM_UNQ_KY_VAL"),
            FRM_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("FRM_NM")),
            REGPR_NM = StringEscapeUtils.unescapeHtml4(jsonObject.optString("REGPR_NM")),
            RG_DT = jsonObject.optString("RG_DT"),
            OZD_FNAME1 = jsonObject.optString("OZD_FNAME1"),
            PDF_FNAME1 = jsonObject.optString("PDF_FNAME1"),
            UNQ_KY_VAL = jsonObject.optInt("UNQ_KY_VAL"),
        )
        items.add(item)
    }

    return items
}