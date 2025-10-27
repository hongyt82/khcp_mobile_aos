package com.procedure.mobile1.tobe.proto.overdraw

import android.graphics.RectF
import com.procedure.mobile1.tobe.proto.display.SizePt

object PdfPtToViewPxMapper {

    data class DisplayInfo(
        val displayW: Int,
        val displayH: Int,
        val scaleX: Float,
        val scaleY: Float
    )

    /**
     * rectPt = [x, y, w, h] (단위: pt, 웹/서버에서 온 PDF 좌표)
     * pageSizePt = PDF 페이지 크기(pt)
     * display = 현재 아이템(overlayContainer)의 표시 정보(px)와 스케일
     * rotationDeg = 페이지 회전(0/90/180/270)
     * yOriginTopLeft = true면 입력 y가 상단 원점(웹 좌표 일반적), false면 하단 원점(PDF user-space 전통)
     *
     * 결과: 뷰 좌표계(px) RectF
     */
    fun rectPtToPx(
        rectPt: List<Float>,
        pageSizePt: SizePt,
        display: DisplayInfo,
        rotationDeg: Int = 0,
        yOriginTopLeft: Boolean = true
    ): RectF {
        require(rectPt.size >= 4) { "rectPt must be [x, y, w, h] in pt" }

        var x = rectPt[0]
        var y = rectPt[1]
        var w = rectPt[2]
        var h = rectPt[3]

        // 1) 페이지 회전 보정(입력 rect가 항상 페이지 좌표라고 가정)
        when ((rotationDeg % 360 + 360) % 360) {
            0 -> { /* no-op */
            }

            90 -> { // 시계 90도
                val nx = y
                val ny = pageSizePt.w - x - w
                val nw = h
                val nh = w
                x = nx; y = ny; w = nw; h = nh
            }

            180 -> {
                x = pageSizePt.w - x - w
                y = pageSizePt.h - y - h
            }

            270 -> { // 시계 270도
                val nx = pageSizePt.h - y - h
                val ny = x
                val nw = h
                val nh = w
                x = nx; y = ny; w = nw; h = nh
            }
        }

        // 2) y 원점 보정
        val yTop = if (yOriginTopLeft) y else (pageSizePt.h - y - h)

        // 3) 스케일 적용
        val left = x * display.scaleX
        val top = yTop * display.scaleY
        val right = (x + w) * display.scaleX
        val bottom = (yTop + h) * display.scaleY

        return RectF(left, top, right, bottom)
    }
}