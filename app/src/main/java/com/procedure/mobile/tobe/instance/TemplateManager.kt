package com.procedure.mobile.tobe.instance

import android.util.Log
import com.procedure.mobile.tobe.instance.model.Template
import com.google.gson.Gson
import com.procedure.mobile.tobe.instance.model.PdfPageInfo

/**
 * Template 싱글턴 매니저.
 *
 * - Gson으로 파싱한 Template를 메모리에 보관
 * - 어디서든 즉시 참조 가능
 * - 스레드 세이프(동기화) 처리
 *
 * ⚠️ 주의: 프로세스가 종료되면 메모리 값은 사라짐.
 *        영속 보관이 필요하면 파일/DB/Datastore와 함께 사용이 필요한 부분은 인지함.
 *        해당 부분을 위한 부분은 염두해 두고 있음
 *
 */
object TemplateManager {

    @Volatile
    private var cached: Template? = null

    @Volatile
    private var pdfPageInfos = ArrayList<PdfPageInfo>()

    /** 값이 세팅되어 있는지 여부 */
    val isInitialized: Boolean
        get() = cached != null

    /**
     * JSON 문자열을 파싱해서 보관하고 즉시 반환.
     * @throws IllegalArgumentException 파싱 실패 시
     */
    @Synchronized
    fun loadFromJson(json: String, gson: Gson = Gson()): Template {
        try {
            val parsed = gson.fromJson(json, Template::class.java)
                ?: throw IllegalArgumentException("Parsed Template is null")
            cached = parsed
            return parsed
        } catch (e: Exception) {
            Log.d("TemplateManager","${e.message}")
            throw IllegalArgumentException("Failed to parse Template from JSON: ${e.message}", e)
        }
    }

    /** 이미 만들어진 Template를 직접 주입 */
    @Synchronized
    fun set(template: Template) {
        cached = template
    }

    /** null 허용 조회 */
    fun getOrNull(): Template? = cached

    /**
     * null 비허용 조회.
     * @throws IllegalStateException 값이 아직 없음
     */
    fun require(): Template = cached ?: throw IllegalStateException("Template is not initialized")

    /** 값 제거 */
    @Synchronized
    fun clear() {
        cached = null
        pdfPageInfos.clear()
    }

    fun setPageInfo(pageInfo: PdfPageInfo) {
        for(pi in pdfPageInfos) {
            if(pageInfo.pageNo == pi.pageNo) return
        }

        pdfPageInfos.add(pageInfo)
    }

    fun getPageInfo(no:Int):PdfPageInfo? {
        for(pi in pdfPageInfos) {
            if(no == pi.pageNo) return pi
        }
        return null
    }
}
