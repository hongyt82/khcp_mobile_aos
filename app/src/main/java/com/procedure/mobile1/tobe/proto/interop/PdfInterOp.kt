package com.procedure.mobile1.tobe.proto.interop

import android.graphics.PointF
import android.graphics.Rect
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle

data class PageGeometry(
    val index: Int,
    val pdfWidthPt: Float,
    val pdfHeightPt: Float,
    val rotation: Int
)

/**
 * Viewer(px) <-> PDF(pt) 좌표 변환 + 페이지 rect 보관.
 */
class PdfInterOp(
    private var pd: PDDocument
) {
    private val pageGeo = mutableMapOf<Int, PageGeometry>()
    private val viewRects = mutableMapOf<Int, Rect>()   // 화면(px) 사각형
    private val pageGaps = mutableMapOf<Int, Int>()     // index와 index+1 사이 간격(px)

    fun document(): PDDocument = pd
    fun pageCount(): Int = pd.numberOfPages
    fun getPage(i: Int): PDPage = pd.getPage(i)

    fun geometry(i: Int): PageGeometry = pageGeo.getOrPut(i) {
        val p = pd.getPage(i)
        val box: PDRectangle = p.cropBox ?: p.mediaBox
        PageGeometry(i, box.width, box.height, p.rotation)
    }

    fun updateViewRect(i: Int, r: Rect) { viewRects[i] = r }
    fun updateGap(i: Int, gapPx: Int) { pageGaps[i] = gapPx }
    fun getGap(i: Int): Int = pageGaps[i] ?: 0
    fun getViewRect(i: Int): Rect? = viewRects[i]

    /** px -> pt (PDF 원점: 좌하단) */
    fun viewToPdf(i: Int, xPx: Float, yPx: Float): PointF {
        val g = geometry(i)
        val vr = viewRects[i] ?: Rect(0,0,1,1)
        val sx = g.pdfWidthPt / vr.width().coerceAtLeast(1)
        val sy = g.pdfHeightPt / vr.height().coerceAtLeast(1)
        val xPt = (xPx - vr.left) * sx
        val yFromTopPt = (yPx - vr.top) * sy
        val yPt = g.pdfHeightPt - yFromTopPt
        return PointF(xPt, yPt)
    }

    /** pt -> px (Android 원점: 좌상단) */
    fun pdfToView(i: Int, xPt: Float, yPt: Float): PointF {
        val g = geometry(i)
        val vr = viewRects[i] ?: Rect(0,0,1,1)
        val sx = vr.width().coerceAtLeast(1) / g.pdfWidthPt
        val sy = vr.height().coerceAtLeast(1) / g.pdfHeightPt
        val xPx = vr.left + xPt * sx
        val yPx = vr.top + (g.pdfHeightPt - yPt) * sy
        return PointF(xPx, yPx)
    }

    /** 편집 저장 후 재연결용 */
    fun reopen(newDoc: PDDocument) {
        try { pd.close() } catch (_: Throwable) {}
        pd = newDoc
        pageGeo.clear()
    }
}
