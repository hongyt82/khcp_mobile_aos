package com.procedure.mobile.psTest.api

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.work.BackoffPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.daon.pdf_frame.data.CtrlLog
import com.daon.pdf_frame.data.PathDeltaData
import com.google.gson.Gson
import com.procedure.mobile.data.UserInfo
import com.procedure.mobile.network.SendQueueManager
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.TimeUnit

class PSSendQueueManager private constructor(context: Context)
    : SendQueueManager(context) {

    companion object {
        @Volatile private var instance: PSSendQueueManager? = null
        val chageSendQueueStatus = MutableLiveData<SEND_QUEUE_STATUS>(SEND_QUEUE_STATUS.done)

        fun getInstance(context: Context): PSSendQueueManager =
            instance ?: synchronized(this) {
                instance ?: PSSendQueueManager(context).also { instance = it }
            }

        fun retryAll(context: Context) {
            Log.d("PS-SQN", "load retryAll() - enqueue()")
            getInstance(context).processQueue()
        }
    }

    override fun sendLog(id: Long, log: CtrlLog) {
        // CtrlLog → StrokeMeta / Path 변환
        if (log.ctrl.type == "drawing"){
            scope.launch {
                sendStrokInfo(id, log)
            }
        }
    }

    override fun scheduleRetry() {
        val work = OneTimeWorkRequestBuilder<PSSendQueueWorker>()
            .setInitialDelay(5, TimeUnit.SECONDS)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "PSSendQueueRetry",
            ExistingWorkPolicy.KEEP,
            work
        )
    }

    private suspend fun sendStrokInfo(id: Long, log: CtrlLog) {
        val apiService = createRetrofitService()
        chageSendQueueStatus.postValue(SEND_QUEUE_STATUS.sending)

        val strokeInfo = Gson().fromJson(log.value, PathDeltaData::class.java)

        try {
            val response = if (isDeleteStorke(strokeInfo)) {
                sendDeleteStorke(apiService, strokeInfo)
            } else {
                sendUploadStorke(apiService, strokeInfo, log)
            }

            if (response.isSuccessful) {
                Log.d("PS-SQN", "✅ success strokeId=${strokeInfo.id}")
                scope.launch { mutex.withLock { db.delete(id) } }
                chageSendQueueStatus.postValue(SEND_QUEUE_STATUS.done)
            } else {
                Log.e("PS-SQN", "❌ server error ${response.code()}")
                scheduleRetry()
                chageSendQueueStatus.postValue(SEND_QUEUE_STATUS.error)
            }

        } catch (e: Exception) {
            Log.e("PS-SQN", "❌ network error", e)
            scheduleRetry()
            chageSendQueueStatus.postValue(SEND_QUEUE_STATUS.error)
        }
    }

    private fun isDeleteStorke(storkeInfo: PathDeltaData): Boolean {
        return storkeInfo.points.isEmpty()
    }

    private suspend fun sendUploadStorke(
        apiService: PSApiService,
        strokeInfo: PathDeltaData,
        log: CtrlLog
    ): Response<String> {
        // 1. meta JSON
        val metaJson = Gson().toJson(
            mapOf(
                "STROKE_ID" to strokeInfo.id.toString(),
                "FRM_UNQ_KY_VAL" to log.doc.id,
                "PAGE_NO" to log.doc.pageNo,
                "STROKE_COLOR" to strokeInfo.color,
                "STROKE_WIDTH" to strokeInfo.strokWidth,
                "CREPR_ID" to UserInfo.USER_ID,
                "CRE_DT" to log.createTime
            )
        )

        val metaBody = metaJson
            .toRequestBody("application/json".toMediaType())

        // 2. path binary (Short → ByteArray)
        val buffer = ByteBuffer
            .allocate(strokeInfo.points.size * 2)
            .order(ByteOrder.LITTLE_ENDIAN)

        strokeInfo.points.forEach { buffer.putShort(it) }

        val pathBody = buffer.array()
            .toRequestBody("application/octet-stream".toMediaType())

        val pathPart = MultipartBody.Part.createFormData(
            name = "path",
            filename = "stroke_${strokeInfo.id}.bin",
            body = pathBody
        )

        // 3. API 호출
        return apiService.uploadStroke(metaBody, pathPart)
    }

    private suspend fun sendDeleteStorke(
        apiService: PSApiService,
        strokeInfo: PathDeltaData
    ): Response<String> {
        return apiService.deleteStroke(
            strokeId = strokeInfo.id.toString()
        )
    }
}
