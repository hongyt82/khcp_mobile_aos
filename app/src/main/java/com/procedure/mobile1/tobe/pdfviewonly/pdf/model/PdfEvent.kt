package com.procedure.mobile1.tobe.pdfviewonly.pdf.model

/**
 * PDF Event
 * PdfRendererView.StatusCallBack 에 오버 라이드 함수 기능
 * 원시 이벤트 표현
 */
sealed class PdfEvent {
    object LoadStart : PdfEvent()
    data class LoadProgress(val progress: Int, val downloadedBytes: Long, val totalBytes: Long?) : PdfEvent()
    data class LoadSuccess(val path: String) : PdfEvent()
    data class Error(val throwable: Throwable) : PdfEvent()
    data class PageChanged(val currentPage: Int, val totalPage: Int) : PdfEvent()
    object RenderStart : PdfEvent()
    object RenderSuccess : PdfEvent()
}