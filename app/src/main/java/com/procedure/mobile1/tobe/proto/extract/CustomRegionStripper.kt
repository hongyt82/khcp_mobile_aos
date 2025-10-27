package com.procedure.mobile1.tobe.proto.extract

import android.graphics.RectF
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition

/**
 * Rectangle2D 없이 영역 텍스트 추출을 위한 커스텀 스트리퍼.
 * regionPt는 PDF 좌표계(원점 좌하단, top>bottom).
 */
class CustomRegionStripper(
    private val pageHeightPt: Float,
    private val regionPt: RectF   // left, top, right, bottom (PDF coord)
) : PDFTextStripper() {

    private val sb = StringBuilder()

    override fun processTextPosition(text: TextPosition?) {
        if (text == null) return

        // 글자 위치(대략). 폰트에 따라 보정이 필요할 수 있음.
        val x = text.textMatrix.translateX
        val y = text.textMatrix.translateY
        val charTop = y + text.heightDir
        val charBottom = y

        val withinX = x >= regionPt.left && x <= regionPt.right
        val withinY = charBottom <= regionPt.top && charTop >= regionPt.bottom
        if (withinX && withinY) {
            sb.append(text.unicode)
        }
    }

    fun collected(): String = sb.toString()
}
