package com.procedure.mobile1.tobe.pdfviewonly.pdf.ui

import com.procedure.mobile1.tobe.pdfviewer.PdfRendererView
import com.procedure.mobile1.tobe.pdfviewonly.pdf.model.PdfEvent
import com.procedure.mobile1.tobe.pdfviewonly.pdf.viewmodel.PdfViewModel

/**
 * PdfCallbackFactory 는
 * PdfRendererView.StatusCallBack 을
 * 생성 해주는 함수(팩토리) 를 담고 있는 유틸 리티 클래스
 * 1. PdfRendererView 가 발생 시키는 PDF 렌더링 상태 이벤트 들을 수신 하기 위한 StatusCallBack 객체를 ViewModel 과 연결 하여 생성
 * 2. 이를 통해 Activity/Fragment 는 직접 콜백을 구현 하지 않고도 ViewModel 을 통해 상태를 수신 가능
 * 3. MVVM 기반 에서 View 와 ViewModel 간 연결을 분리 하는 역할
 * 4. 브릿지 / View 와 ViewModel 사이
 */
fun createStatusCallback(viewModel: PdfViewModel): PdfRendererView.StatusCallBack {
    return object : PdfRendererView.StatusCallBack {

        override fun onPdfLoadStart() {
            viewModel.postEvent(PdfEvent.LoadStart)
        }

        override fun onPdfLoadProgress(progress: Int, downloadedBytes: Long, totalBytes: Long?) {
            viewModel.postEvent(PdfEvent.LoadProgress(progress, downloadedBytes, totalBytes))
        }

        override fun onPdfLoadSuccess(absolutePath: String) {
            viewModel.postEvent(PdfEvent.LoadSuccess(absolutePath))
        }

        override fun onError(error: Throwable) {
            viewModel.postEvent(PdfEvent.Error(error))
        }

        override fun onPageChanged(currentPage: Int, totalPage: Int) {
            viewModel.postEvent(PdfEvent.PageChanged(currentPage, totalPage))
        }

        override fun onPdfRenderStart() {
            viewModel.postEvent(PdfEvent.RenderStart)
        }

        override fun onPdfRenderSuccess() {
            viewModel.postEvent(PdfEvent.RenderSuccess)
        }
    }
}