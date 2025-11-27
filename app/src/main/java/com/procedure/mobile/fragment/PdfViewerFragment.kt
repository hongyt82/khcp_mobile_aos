package com.procedure.mobile.fragment

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.procedure.mobile.R
import com.procedure.mobile.pdfviewer.PdfRendererView
import com.procedure.mobile.databinding.FragmentPdfViewerBinding
import com.procedure.mobile.network.SendQueueManager
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs

class PdfViewerFragment : Fragment() {
    private lateinit var binding : FragmentPdfViewerBinding
    private lateinit var model: PdfViewerViewModel

    private val TAG: String = "PdfViewerFragment"
    private var oldJumpToPageNumber = 0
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
        binding.searchBarView.bindViewModel(this, viewLifecycleOwner)
        binding.editPageBarView.bindViewModel(this, viewLifecycleOwner)
        binding.floatingDrawingToolbox.bindViewModel(this, viewLifecycleOwner)
        binding.pdfRenderView.bindViewModel(this, viewLifecycleOwner)

        model.templateManager = binding.pdfRenderView.templateManager

        initMenuBarView()
        initSearchBarView()
        initPdfRenderView()
        initEditPageBarView()

        model.templateManager?.let { templateManager ->
            templateManager.initializedTemplateEvent.observe(viewLifecycleOwner) { initialized ->
                binding.menuBarView.showEditPageButton(initialized)
            }
            binding.menuBarView.showEditPageButton(templateManager.isInitialized)
        }

        return binding.root
    }

    private fun initMenuBarView(){
        binding.menuBarView.viewModel.eventPageNumChange.observe(viewLifecycleOwner) { pageNumber ->
            if(binding.pdfRenderView.pdfRendererCoreInitialised) {
                var smoothScroll = true
                if(abs(curPageNumber-pageNumber) > 3) smoothScroll = false

                oldJumpToPageNumber = pageNumber.toInt()-1
                binding.pdfRenderView.jumpToPage(oldJumpToPageNumber, smoothScroll)
            }
        }

        binding.menuBarView.viewModel.drawingMode.observe(viewLifecycleOwner) { drawingMode ->
            if(binding.pdfRenderView.pdfRendererCoreInitialised) {
                binding.pdfRenderView.setEnableDrawing(drawingMode)
                binding.floatingDrawingToolbox.visibility = if(drawingMode) View.VISIBLE else View.GONE
            }
        }

        binding.menuBarView.viewModel.eventBtnSearch.observe(viewLifecycleOwner) {
            binding.editPageBarView.viewModel.eventBtnClickedClose.postValue(Unit)
            binding.searchBarView.visibility = View.VISIBLE
        }

        binding.menuBarView.viewModel.eventBtnEditPage.observe(viewLifecycleOwner) {
            binding.searchBarView.viewModel.eventBtnClickedClose.postValue(Unit)
            binding.editPageBarView.visibility = View.VISIBLE
        }
    }

    private fun initSearchBarView() {
        binding.searchBarView.viewModel.eventSearch.observe(viewLifecycleOwner) { searchText ->
            model.doSearchLine(searchText)
            binding.searchBarView.setSearchCount(model.listSearchResult.size)
            model.curSearchResultNum = binding.pdfRenderView.setListSearchResult(model.listSearchResult)
        }

        binding.searchBarView.viewModel.eventBtnClickedClose.observe(viewLifecycleOwner) {
            binding.searchBarView.visibility = View.GONE
            binding.searchBarView.initSearching()
            model.listSearchResult.clear()
            binding.pdfRenderView.setListSearchResult(model.listSearchResult)
        }

        binding.searchBarView.viewModel.eventBtnClickedPrevious.observe(viewLifecycleOwner) {
            if(curSearchResultInCurPage()) {
                val index = model.previousSearchResult()
                binding.pdfRenderView.gotoSearchResult(index)
            }else{
                binding.pdfRenderView.gotoNearstSearchResult(model.listSearchResult)
            }
        }

        binding.searchBarView.viewModel.eventBtnClickedNext.observe(viewLifecycleOwner) {
            if(curSearchResultInCurPage()) {
                val index = model.nextSearchResult()
                binding.pdfRenderView.gotoSearchResult(index)
            }else{
                binding.pdfRenderView.gotoNearstSearchResult(model.listSearchResult)
            }
        }
    }

    private fun initEditPageBarView(){
        binding.editPageBarView.viewModel.eventBtnClickedClose.observe(viewLifecycleOwner) {
            binding.editPageBarView.visibility = View.GONE
        }

        binding.editPageBarView.viewModel.eventBtnClickedAddPage.observe(viewLifecycleOwner) {
            val curPageNumber = binding.editPageBarView.viewModel.curPageNumber
            val message = "${curPageNumber}페이지에 새로운 페이지를 추가하시겠습니까?"
            showAlertDialog("알림", message) {

            }
        }

        binding.editPageBarView.viewModel.eventBtnClickedSubPage.observe(viewLifecycleOwner) {
            val curPageNumber = binding.editPageBarView.viewModel.curPageNumber
            val message = "${curPageNumber}페이지를 삭제 하시겠습니까?"
            showAlertDialog("알림", message) {

            }
        }

        binding.editPageBarView.viewModel.eventBtnClickedAddTextbox.observe(viewLifecycleOwner) {

        }

        binding.editPageBarView.viewModel.eventBtnClickedAddCamerabox.observe(viewLifecycleOwner) {

        }

    }

    private fun initPdfRenderView() {
        binding.pdfRenderView.eventInitedRenderCore.observe(viewLifecycleOwner) {
            binding.menuBarView.setPageTotalCount(binding.pdfRenderView.totalPageCount)
            initFloatingDrawingToolbox()
        }

        binding.pdfRenderView.eventGotoSearchResultIndex.observe(viewLifecycleOwner){ curSearchResultNum ->
            model.curSearchResultNum = curSearchResultNum
        }

        binding.pdfRenderView.ppcEvent.observe(viewLifecycleOwner){ ctrlLog ->
            SendQueueManager.getInstance(requireContext()).enqueue(ctrlLog)
        }

        binding.pdfRenderView.statusListener = object : PdfRendererView.StatusCallBack {
            override fun onPdfRenderSuccess() {
                Thread {
                    model.extractTextPdfFile()
                }.start()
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

            override fun onPdfLoadSuccess(absolutePath: String) {
            }
            override fun onPdfRenderStart() {}
            override fun onPageChanged(currentPage: Int, totalPage: Int) {
                curPageNumber = currentPage
                binding.menuBarView.setCurrentPageNumber("$currentPage")
                binding.editPageBarView.viewModel.curPageNumber = currentPage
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

    //현재 페이지에 현재 마킹된 검색결과가 있는 확인
    private fun curSearchResultInCurPage(): Boolean{
        val curSearchResult = model.listSearchResult.getOrNull(model.curSearchResultNum)
        model.templateManager?.let { templateManager ->
            if (templateManager.isInitialized) {
                val pagPtl = templateManager.getPageTpl(curPageNumber)
                if (curSearchResult != null && pagPtl != null) {
                    //Log.d("WORD", " curSearchResult.page = ${curSearchResult.page}, pagPtl.pdfPageNo = ${pagPtl.pdfPageNo}")
                    if (abs(curSearchResult.page - pagPtl.pdfPageNo) > 1) return false
                }
            }else{
                if (curSearchResult != null){
                    //Log.d("WORD", " curSearchResult.page = ${curSearchResult.page}, curPageNumber = ${curPageNumber}")
                    if (abs(curSearchResult.page - curPageNumber) > 1) return false
                }
            }
        }

        return true
    }

    private fun showAlertDialog(title:String, message:String, positiveLisener:() -> Unit){
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("예") { dialog, _ ->
                positiveLisener()
                dialog.dismiss()
            }
            .setNegativeButton("아니오") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}