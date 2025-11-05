package com.procedure.mobile.data

import android.util.Log
import com.google.gson.Gson

object ConstraintsManager {
    @Volatile
    private var cached: ConstraintsForTemplate? = null

    val isInitialized: Boolean
        get() = cached != null

    @Synchronized
    fun loadFromJson(json: String, gson: Gson = Gson()): ConstraintsForTemplate {
        try {
            val parsed = gson.fromJson(json, ConstraintsForTemplate::class.java)
                ?: throw IllegalArgumentException("Parsed Template is null")
            cached = parsed
            return parsed
        } catch (e: Exception) {
            Log.d("ConstraintsForTemplate","${e.message}")
            throw IllegalArgumentException("Failed to parse ConstraintsForTemplate from JSON: ${e.message}", e)
        }
    }

    /** 이미 만들어진 Template를 직접 주입 */
    @Synchronized
    fun set(template: ConstraintsForTemplate) {
        cached = template
    }

    /** null 허용 조회 */
    fun getOrNull(): ConstraintsForTemplate? = cached

    /**
     * null 비허용 조회.
     * @throws IllegalStateException 값이 아직 없음
     */
    fun require(): ConstraintsForTemplate = cached ?: throw IllegalStateException("ConstraintsForTemplate is not initialized")

    /** 값 제거 */
    @Synchronized
    fun clear() {
        cached = null
    }

    fun getPageInfo(no:Int): ConstraintsInPage? {
        if(cached == null) return null

        for(pi in cached!!.pages) {
            if(no == pi.pageNo) return pi
        }
        return null
    }
}