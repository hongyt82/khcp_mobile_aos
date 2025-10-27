package com.procedure.mobile1.tobe.pdfviewonly.pdf.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.procedure.mobile1.tobe.pdfviewonly.pdf.model.PdfEvent
import com.procedure.mobile1.tobe.pdfviewonly.pdf.model.PdfUiState

/**
 * View Model
 *
 * PDF 의 각 상태 ViewModel 에서 내부 변환 일괄 처리 한다.
 *
 * 실행 흐름은 PdfEvent -> PdfUiState
 *
 * 비즈니스 로직, 상태 처리
 *
 */
class PdfViewModel : ViewModel() {

    private val _uiState = MutableLiveData<PdfUiState>()

    val uiState: LiveData<PdfUiState> get() = _uiState

    fun postEvent(event: PdfEvent) {
        _uiState.value = mapEventToUiState(event)
    }

    private fun mapEventToUiState(event: PdfEvent): PdfUiState {
        return when (event) {
            is PdfEvent.LoadStart -> PdfUiState.Loading
            is PdfEvent.LoadProgress -> PdfUiState.Progress(event.progress)
            is PdfEvent.LoadSuccess -> PdfUiState.Success(event.path)
            is PdfEvent.Error -> PdfUiState.Error(event.throwable.message ?: "Unknown error")
            is PdfEvent.PageChanged -> PdfUiState.Page(event.currentPage, event.totalPage)
            is PdfEvent.RenderSuccess -> PdfUiState.Rendered
            is PdfEvent.RenderStart -> PdfUiState.RenderStart
            else -> PdfUiState.Idle
        }
    }
}