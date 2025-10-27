package com.procedure.mobile1.tobe.proto.overdraw

import android.graphics.RectF
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.procedure.mobile1.tobe.proto.display.SizePt
import com.procedure.mobile1.tobe.proto.overdraw.PdfPtToViewPxMapper.DisplayInfo


/**
 * JSON(pt 좌표) 기반 기본 렌더러.
 * - 웹/서버가 준 pt 좌표(rectPt=[x,y,w,h])를 안드로이드 뷰(px)로 변환해 배치한다.
 * - yOriginTopLeft=true 이면 "상단 원점"(웹 좌표 일반적), false 이면 "하단 원점"(PDF user-space)
 * - rect 변환은 PdfPtToViewPxMapper.rectPtToPx 를 사용한다.
 */
class DefaultJsonOverlayRenderer(
    private val yOriginTopLeft: Boolean = true
) : OverlayRenderer<JsonElement> {

    override fun render(
        container: FrameLayout,
        pageSizePt: SizePt,
        rotationDeg: Int,
        data: JsonElement?
    ) {
        clear(container)

        val displayW = container.width
        val displayH = container.height
        if (displayW <= 0 || displayH <= 0) return

        // 현재 아이템(뷰)의 표시 크기(px) 기준 스케일 계산
        val display = DisplayInfo(
            displayW = displayW,
            displayH = displayH,
            scaleX = displayW / pageSizePt.w,
            scaleY = displayH / pageSizePt.h
        )

        when {
            data == null || data.isJsonNull -> return
            data.isJsonObject -> drawOne(
                container,
                pageSizePt,
                rotationDeg,
                display,
                data.asJsonObject
            )

            data.isJsonArray -> drawArray(
                container,
                pageSizePt,
                rotationDeg,
                display,
                data.asJsonArray
            )

            else -> {
                // primitive 등: 필요 시 라벨로 간단히 찍어준다.
                val tv = TextView(container.context).apply { text = data.toString() }
                container.addView(
                    tv,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                )
            }
        }
    }

    override fun clear(container: FrameLayout) {
        container.removeAllViews()
    }

    private fun drawArray(
        container: FrameLayout,
        pageSizePt: SizePt,
        rotationDeg: Int,
        display: DisplayInfo,
        arr: JsonArray
    ) {
        arr.forEach { el ->
            if (el.isJsonObject) {
                drawOne(container, pageSizePt, rotationDeg, display, el.asJsonObject)
            }
        }
    }

    private fun drawOne(
        container: FrameLayout,
        pageSizePt: SizePt,
        rotationDeg: Int,
        display: DisplayInfo,
        obj: JsonObject
    ) {
        // 필수: rectPt = [x, y, w, h] (단위: pt)
        val rect = obj["rectPt"]?.asJsonArray?.map { it.asFloat } ?: return
        val type = obj["type"]?.asString ?: "text"
        val readOnly = obj["readOnly"]?.asBoolean ?: false

        val rectPx: RectF = PdfPtToViewPxMapper.rectPtToPx(
            rectPt = rect,
            pageSizePt = pageSizePt,
            display = display,
            rotationDeg = rotationDeg,
            yOriginTopLeft = yOriginTopLeft
        )

        val lp = FrameLayout.LayoutParams(
            rectPx.width().toInt().coerceAtLeast(1),
            rectPx.height().toInt().coerceAtLeast(1)
        ).apply {
            leftMargin = rectPx.left.toInt()
            topMargin = rectPx.top.toInt()
        }

        val v: View = when (type) {
            "checkbox" -> CheckBox(container.context).apply { isEnabled = !readOnly }
            "number", "text" -> EditText(container.context).apply { isEnabled = !readOnly }
            else -> TextView(container.context).apply {
                text = obj["label"]?.asString ?: type
                isEnabled = !readOnly
            }
        }

        container.addView(v, lp)
    }
}
