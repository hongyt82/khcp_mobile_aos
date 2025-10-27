package com.procedure.mobile1.tobe.pdfviewonly.pdf.model

/**
 * 뷰 전용 상태 표현
 * PdfEvent
 */
sealed class PdfUiState {
    object Idle : PdfUiState()
    object Loading : PdfUiState()
    data class Progress(val percent: Int) : PdfUiState()
    data class Success(val path: String) : PdfUiState()
    data class Error(val message: String) : PdfUiState()
    data class Page(val current: Int, val total: Int) : PdfUiState()
    object Rendered : PdfUiState()
    object RenderStart : PdfUiState()
}