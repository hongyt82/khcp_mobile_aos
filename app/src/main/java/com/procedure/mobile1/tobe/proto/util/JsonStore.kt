package com.procedure.mobile1.tobe.proto.util

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * 페이지별 PDF 좌표(pt) 포인트를 JSON으로 저장하는 간단 예시.
 * 실제 앱에서는 오브젝트 타입(선, 사각형, 텍스트 등) 스키마를 확장하세요.
 */
object JsonStore {
    fun saveOverlay(
        context: Context,
        name: String,
        data: Map<Int, List<Pair<Float, Float>>>
    ): File {
        val pages = JSONObject()
        data.forEach { (page, list) ->
            val arr = JSONArray()
            list.forEach { (xPt, yPt) ->
                val o = JSONObject().apply {
                    put("x", xPt)
                    put("y", yPt)
                }
                arr.put(o)
            }
            pages.put(page.toString(), arr)
        }
        val root = JSONObject().apply { put("pages", pages) }
        val f = File(context.filesDir, "$name.json")
        f.writeText(root.toString(2))
        return f
    }
}
