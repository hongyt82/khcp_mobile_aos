package com.procedure.mobile1

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import com.procedure.mobile1.databinding.ActivityTestMainBinding
import com.procedure.mobile1.tobe.pdfviewonly.base.BasePdfActivity
import com.procedure.mobile1.tobe.pdfviewonly.common.PdfFileProvider
import com.procedure.mobile1.tobe.pdfviewonly.layout.main.PdfLayoutBindable
import com.procedure.mobile1.tobe.pdfviewonly.layout.wrapper.MainLayoutBindingWrapper
import com.procedure.mobile1.tobe.pdfviewonly.pdf.helper.PdfInitialize
import com.procedure.mobile1.tobe.pdfviewonly.pdf.model.PdfUiState
import com.procedure.mobile1.tobe.pdfviewonly.pdf.ui.createStatusCallback
import com.procedure.mobile1.tobe.pdfviewonly.pdf.viewmodel.PdfViewModel
import java.io.File

/**
 * PDF (AndroidPDFViewer) 관련 사항 기본 테스트 클래스
 * 확인 필요한 사항
 *
 * PDF Viewer 의 기능만 포커싱 하여 테스트 하기 위한 Activity
 *
 * MainActivity => AppCompatActivity
 *
 * [ PdfRendererView 내부 이벤트 발생 ]
 *           ↓
 * [ StatusCallBack (PdfCallbackFactory 생성) 호출 ]
 *           ↓
 * [ ViewModel.postEvent(PdfEvent) ]
 *          ↓
 * [ UI(Activity/Fragment) observe()로 수신 ]
 *           ↓
 * [ 화면 상태 업데이트 ]
 *
 * Local 용으로
 */
class TestOnlyPDFViewerActivity : BasePdfActivity<ActivityTestMainBinding>() {

    private val TAG: String = "TestPDFViewerActivity"

    private val pdfViewModel: PdfViewModel by viewModels()

    private lateinit var layoutWrapper: PdfLayoutBindable

    private var files: File? = null

    private lateinit var mCtx: Context

    private val assetPDFSampleName: String = "test_35_page.pdf"

    override fun inflateBinding(): ActivityTestMainBinding {
        return ActivityTestMainBinding.inflate(layoutInflater)
    }

    override fun providePdfLayout(): PdfLayoutBindable {
        return layoutWrapper
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mCtx = this
        layoutWrapper = MainLayoutBindingWrapper(binding)
        PdfInitialize.init(this, binding)
        files = PdfFileProvider(this).getCopyAssetToInternalStorage(mCtx, assetPDFSampleName)
        PdfInitialize.initializeWithLocalFile(files!!, createStatusCallback(pdfViewModel))
        observeUiStateRegister()
        changeLayoutRatio()
    }

    private fun observeUiStateRegister() {
        pdfViewModel.uiState.observe(this) { state ->
            renderUi(state)
        }
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onStop() {
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onDestroy() {
        super.onDestroy()
        PdfInitialize.reset()
    }

    /**
     * UI 별 각 동작 현재의 부분에 정의
     */
    private fun renderUi(state: PdfUiState) = with(binding) {
        when (state) {
            is PdfUiState.Loading -> {
                Log.d(TAG, "PdfUiState.LoadStart")
            }

            is PdfUiState.Progress -> {
                Log.d(TAG, "PdfUiState.LoadProgress ${state.percent}")
            }

            is PdfUiState.Success -> {
                Log.d(TAG, "PdfUiState.LoadSuccess ${state.path}")
                if (binding.pdfview.isShown) {
                    Log.d(TAG, "PdfUiState.LoadSuccess ${PdfInitialize.getPdfViewTotalPage()}")
                } else {
                    //Log.d(TAG, "PdfUiState.RenderSuccess off ${PdfInitialize.getPdfViewTotalPage()}")
                }
//                createOverlayForEachPage(56)
//                pdfViewChildAttribute()
            }

            is PdfUiState.Error -> {
                Log.d(TAG, "PdfUiState.Error ${state.message}")
            }

            is PdfUiState.Page -> {
                Log.d(TAG, "PdfUiState.Page ${state.current} / ${state.total}")

//                files?.let {
//                    val (width, height) = PdfFileProvider(mCtx).getPdfPageSize(it, state.current)
//                    Log.d(TAG, "PdfUiState.Page Size : $width x $height")
//                }
            }

            is PdfUiState.Rendered -> {
                // 현재의 시점 에는 UI 의 상태를 직접 반영 하는 용도 보다는 상태값 선언 용으 로만 사용 한다.
                Log.d(TAG, "PdfUiState.RenderSuccess ")
            }

            is PdfUiState.RenderStart -> {
                Log.d(TAG, "PdfUiState.RenderStart")
            }

            PdfUiState.Idle -> Unit
        }
    }

    private fun changeLayoutRatio() {
        binding.nextPageButton.setOnClickListener {
            layoutViewModel.setPdfRatio(0.8f)
        }

        binding.prevPageButton.setOnClickListener {
            layoutViewModel.setPdfRatio(0.9f)
        }
    }

    /**
     * Jump To Page Function
     *
     * 바로 특정 페이지로 이동하여 넘길 수 있는 함수
     */
    private fun jumpToPageOnPDFViewer(
        pageNumber: Int,
        smoothScroll: Boolean = true,
        delayMillis: Long = 150L
    ) {
        binding.pdfview.jumpToPage(pageNumber, smoothScroll, delayMillis)
    }
}