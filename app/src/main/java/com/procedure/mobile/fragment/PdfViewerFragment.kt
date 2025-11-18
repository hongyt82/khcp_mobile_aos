package com.procedure.mobile.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.procedure.mobile.R
import com.procedure.mobile.data.PdfTextExtractor
import com.procedure.mobile.common.pdfviewer.PdfRendererView
import com.procedure.mobile.databinding.FragmentPdfViewerBinding
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs

class PdfViewerFragment : Fragment() {
    private lateinit var binding : FragmentPdfViewerBinding
    private lateinit var model: PdfViewerViewModel

    private val TAG: String = "PdfViewerFragment"
    private var curPageNumber = 0

    private var parserPageNum = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        model = ViewModelProvider(this).get(PdfViewerViewModel::class.java)
        model.context = this.requireContext()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_pdf_viewer, container, false)
        binding.viewModel = model
        binding.lifecycleOwner = viewLifecycleOwner

        binding.menuBarView.bindViewModel(this, viewLifecycleOwner)
        binding.floatingDrawingToolbox.bindViewModel(this, viewLifecycleOwner)
        binding.pdfRenderView.bindViewModel(this, viewLifecycleOwner)

        initMenuBarView()
        initPdfRenderView()

        binding.btnLoadOCR.setOnClickListener {
//            model.pdfFile?.let{ file ->
//                val ocrParsor = PdfOCRParser(viewLifecycleOwner, file)
//
//                ocrParsor.finishedPaserPage.observe(viewLifecycleOwner) {
//                    parserPageNum++
//
//                    if (parserPageNum == ocrParsor.pdfCount) {
//                        Log.d("OCR", "=== 파서 완료 ===")
//                    }else {
//                        lifecycleScope.launch {
//                            ocrParsor.startParserPage(parserPageNum)
//                        }
//                    }
//                }
//
//                parserPageNum = 0
//                lifecycleScope.launch {
//                    ocrParsor.startParserPage(parserPageNum)
//                }
//            }
///*
            lifecycleScope.launch {
                val pdfTextExtractor = PdfTextExtractor(model.context)
                val lines = pdfTextExtractor.extractLinesAndChars("origin_case.pdf")

                for (line in lines) {
                    Log.d("WORD", "page=${line.page}, word=${line.lineText}, x=${line.x}, y=${line.y}, width=${line.width}, height=${line.height}")
                }
            }
//*/
/*
            lifecycleScope.launch {
                val pdfTextExtractor = PdfTextExtractor(model.context)
                val pages = pdfTextExtractor.extractAllPages("origin_case.pdf")

                for (page in pages) {
                    Log.d("WORD", "=== page=${page.pageIndex} ===")
                    val chars = page.chars
                    for (charinfo in chars){
                        Log.d("WORD", "char=${charinfo.char}, x=${charinfo.x}, y=${charinfo.y}, width=${charinfo.width}, height=${charinfo.height}")
                    }

                }
            }
 */

        }
        return binding.root
    }

    private fun initMenuBarView(){
        binding.menuBarView.viewModel.eventPageNumChange.observe(viewLifecycleOwner) { pageNumber ->
            if(binding.pdfRenderView.pdfRendererCoreInitialised) {
                var smoothScroll = true
                if(abs(curPageNumber-pageNumber) > 3) smoothScroll = false

                curPageNumber = pageNumber.toInt()-1
                binding.pdfRenderView.jumpToPage(curPageNumber, smoothScroll)
            }
        }

        binding.menuBarView.viewModel.drawingMode.observe(viewLifecycleOwner) { drawingMode ->
            if(binding.pdfRenderView.pdfRendererCoreInitialised) {
                binding.pdfRenderView.setEnableDrawing(drawingMode)
                binding.floatingDrawingToolbox.visibility = if(drawingMode) View.VISIBLE else View.GONE
            }
        }
    }

    private fun initPdfRenderView() {
        binding.pdfRenderView.eventInitedRenderCore.observe(viewLifecycleOwner) {
            binding.menuBarView.setPageTotalCount(binding.pdfRenderView.totalPageCount)
            initFloatingDrawingToolbox()
        }

        binding.pdfRenderView.statusListener = object : PdfRendererView.StatusCallBack {
            override fun onPdfRenderSuccess() {

            }

            override fun onError(error: Throwable) {
                // PDF 렌더 에러
                Log.e(TAG, "======= ${error.message}")
            }

            override fun onPdfLoadStart() {
                // PDF 렌더 스타트
            }

            override fun onPdfLoadProgress(
                progress: Int,
                downloadedBytes: Long,
                totalBytes: Long?
            ) {
                // PDF 로드 진행 상황 관련
                //
            }

            override fun onPdfLoadSuccess(absolutePath: String) {}
            override fun onPdfRenderStart() {}
            override fun onPageChanged(currentPage: Int, totalPage: Int) {
                binding.menuBarView.setCurrentPageNumber("$currentPage")
            }
        }
    }

    private fun initFloatingDrawingToolbox() {
        binding.floatingDrawingToolbox.viewModel.drawMode.observe(viewLifecycleOwner) { mode ->
            binding.pdfRenderView.drawingSettings.drawingMode.postValue(mode)
        }

        binding.floatingDrawingToolbox.viewModel.penColor.observe(viewLifecycleOwner) { color ->
            binding.pdfRenderView.drawingSettings.color.postValue(color)
        }

        binding.floatingDrawingToolbox.viewModel.penThickness.observe(viewLifecycleOwner) { thickness ->
            binding.pdfRenderView.drawingSettings.thickness.postValue(thickness.toFloat())

        }
    }

    fun loadPdfFile(pdfFilePath:String, pdfPassword:String?=null, controlsJsonPath:String?=null, constraintsJsonPath:String?=null){
        copyPdfFromAssetsToCache(pdfFilePath)?.let { pdfFile ->
            model.loadPdfFileFromAssets(pdfFile, pdfPassword, controlsJsonPath, constraintsJsonPath)
            model.pdfFile?.let {
                binding.pdfRenderView.initWithFile(it)
            }
        }

        model.controlsJsonPath?.let { assetName ->
            binding.pdfRenderView.loadAssetTemplate(assetName)
        }

        model.constraintsJsonPath?.let { assetName ->
            binding.pdfRenderView.loadAssetConstraints(assetName)
        }
    }

    fun copyPdfFromAssetsToCache(assetFileName: String): File? {
        return try {
            val inputStream = this.requireContext().assets.open(assetFileName)
            val outFile = File(this.requireContext().cacheDir, assetFileName)

            inputStream.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            }

            outFile  // 성공 시 File 반환
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}