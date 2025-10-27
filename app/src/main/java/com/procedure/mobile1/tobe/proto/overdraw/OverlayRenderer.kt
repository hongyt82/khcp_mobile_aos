package com.procedure.mobile1.tobe.proto.overdraw

import android.widget.FrameLayout
import com.procedure.mobile1.tobe.proto.display.SizePt

/**
 * 오버레이 렌더러 공통 인터페이스.
 * - container: 오버레이가 얹힐 FrameLayout (아이템의 overlayContainer)
 * - pageSizePt: 해당 페이지의 PDF 크기(pt)
 * - rotationDeg: 페이지 회전(0/90/180/270)
 * - data: 페이지별 오버레이 데이터(스키마 자유)
 */
interface OverlayRenderer<T> {
    fun render(
        container: FrameLayout,
        pageSizePt: SizePt,
        rotationDeg: Int,
        data: T?
    )
    fun clear(container: FrameLayout) = container.removeAllViews()
}