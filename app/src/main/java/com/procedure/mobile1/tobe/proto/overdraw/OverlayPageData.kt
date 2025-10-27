package com.procedure.mobile1.tobe.proto.overdraw

import com.procedure.mobile1.tobe.proto.display.SizePt

/** 어댑터가 렌더러로 넘길 단일 페이지 오버레이 입력 묶음 */
data class OverlayPageData<T>(
    val pageIndex: Int,
    val pageSizePt: SizePt,  // PDF pt 단위
    val rotationDeg: Int,    // 0/90/180/270
    val data: T?             // 스키마 자유(JsonElement 등)
)
