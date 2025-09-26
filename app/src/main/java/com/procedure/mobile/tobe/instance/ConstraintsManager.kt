package com.procedure.mobile.tobe.instance

import android.util.Log
import com.google.gson.Gson
import com.procedure.mobile.tobe.instance.model.ConstraintsForTemplate
import com.procedure.mobile.tobe.instance.model.ConstraintsInPage
import com.procedure.mobile.tobe.instance.model.PdfPageInfo

object ConstraintsManager {
    @Volatile
    private var cached: ConstraintsForTemplate? = null

    val isInitialized: Boolean
        get() = ConstraintsManager.cached != null

    @Synchronized
    fun loadFromJson(json: String, gson: Gson = Gson()): ConstraintsForTemplate {
        try {
            val parsed = gson.fromJson(json, ConstraintsForTemplate::class.java)
                ?: throw IllegalArgumentException("Parsed Template is null")
            ConstraintsManager.cached = parsed
            return parsed
        } catch (e: Exception) {
            Log.d("ConstraintsForTemplate","${e.message}")
            throw IllegalArgumentException("Failed to parse ConstraintsForTemplate from JSON: ${e.message}", e)
        }
    }

    /** 이미 만들어진 Template를 직접 주입 */
    @Synchronized
    fun set(template: ConstraintsForTemplate) {
        ConstraintsManager.cached = template
    }

    /** null 허용 조회 */
    fun getOrNull(): ConstraintsForTemplate? = ConstraintsManager.cached

    /**
     * null 비허용 조회.
     * @throws IllegalStateException 값이 아직 없음
     */
    fun require(): ConstraintsForTemplate = ConstraintsManager.cached ?: throw IllegalStateException("ConstraintsForTemplate is not initialized")

    /** 값 제거 */
    @Synchronized
    fun clear() {
        ConstraintsManager.cached = null
    }

    fun getPageInfo(no:Int): ConstraintsInPage? {
        if(ConstraintsManager.cached == null) return null

        for(pi in ConstraintsManager.cached!!.pages) {
            if(no == pi.pageNo) return pi
        }
        return null
    }
}