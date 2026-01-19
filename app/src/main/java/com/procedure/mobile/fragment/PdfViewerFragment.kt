package com.procedure.mobile.fragment

import android.Manifest
import android.app.AlertDialog
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.databinding.DataBindingUtil
import androidx.exifinterface.media.ExifInterface
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.procedure.mobile.R
import com.procedure.mobile.apiTest.DOOpenDocumentInfo
import com.procedure.mobile.apiTest.DOPdfListViewModel
import com.procedure.mobile.apiTest.api.DOApiClient
import com.procedure.mobile.apiTest.api.data.DOPdfInfo
import com.procedure.mobile.apiTest.api.data.DOTemplateData
import com.procedure.mobile.apiTest.api.data.saveFile
import com.procedure.mobile.apiTest.api.data.toOverlayInfo
import com.procedure.mobile.apiTest.api.repository.ApiPdfViewModelFactory
import com.procedure.mobile.apiTest.api.repository.DOApiPdfListViewModelFactory
import com.procedure.mobile.apiTest.api.repository.DOApiRepository
import com.procedure.mobile.data.ControlInfo
import com.procedure.mobile.data.PdfTextLineManager
import com.procedure.mobile.pdfviewer.PdfRendererView
import com.procedure.mobile.databinding.FragmentPdfViewerBinding
import com.procedure.mobile.network.SendQueueManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import kotlin.getValue
import kotlin.math.abs

class PdfViewerFragment : Fragment() {
    private lateinit var binding: FragmentPdfViewerBinding

    private val model: PdfViewerViewModel by viewModels {
        ApiPdfViewModelFactory(
            requireActivity().application
        )
    }

    private val TAG: String = "PdfViewerFragment"
    private var oldJumpToPageNumber = 0
    private var curPageNumber = 0
    private var parserPageNum = 0

    private val pdfTextLineManager = PdfTextLineManager()
    private val searchScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var imageUri: Uri? = null

    var eventUploadedOverlayJson:MutableLiveData<Boolean>? = null

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->

            if (uri == null) return@registerForActivityResult

            // Uri → Bitmap (+ 방향 보정)
            val bitmap = loadBitmapWithExif(requireContext(), uri)

            // 내부 저장소에 저장
            val savedPath = saveBitmapToInternalStorage(requireContext(), bitmap)

            // 결과 사용
            model.tempCameraBox?.let { cameraBox ->
                cameraBox.setFilePath(savedPath)

                val info = cameraBox.tag as ControlInfo
                model.overlayManager?.changeImagePathCameraAttachmentCtrlInPage(
                    info.pageNo,
                    info.id,
                    savedPath
                )
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_pdf_viewer, container, false)
        binding.viewModel = model
        binding.lifecycleOwner = viewLifecycleOwner

        binding.pdfRenderView.eventChangeEditPageMode = model.eventChangeEditPageMode
        binding.pdfRenderView.eventRequestCameraOpen = model.eventRequestCameraOpen
        binding.pdfRenderView.eventRequestGalleryOpen = model.eventRequestGalleryOpen

        binding.menuBarView.bindViewModel(this, viewLifecycleOwner)
        binding.searchBarView.bindViewModel(this, viewLifecycleOwner)
        binding.editPageBarView.bindViewModel(this, viewLifecycleOwner)
        binding.floatingDrawingToolbox.bindViewModel(this, viewLifecycleOwner)
        binding.pdfRenderView.bindViewModel(this, viewLifecycleOwner)

        model.overlayManager = binding.pdfRenderView.overlayManager

        model.downloadedOverlayJson.observe(viewLifecycleOwner) { data ->
            data?.let {
                val docinfo = it.template.doc
                //1. 파일로 저장
                it.saveFile(requireContext(), "${docinfo.id}_${docinfo.publishId}_template.json")
                //2. overlayInfo로 변경
                val overlayInfo = it.template.toOverlayInfo()
                //3. overlayInfo로 컨트롤 로드
                model.overlayManager?.set(overlayInfo)
            }
        }

        initMenuBarView()
        initSearchBarView()
        initPdfRenderView()
        initEditPageBarView()
        initObserver()

        return binding.root
    }

    private fun initObserver(){
        model.overlayManager?.let { overlayManager ->
            overlayManager.initializedOverlayEvent.observe(viewLifecycleOwner) { initialized ->
                binding.menuBarView.showEditPageButton(initialized)
            }
            binding.menuBarView.showEditPageButton(overlayManager.isInitialized)
            binding.pdfRenderView.reDrawing()
        }

        model.eventRequestCameraOpen.observe(viewLifecycleOwner) { cameraBox ->
            model.tempCameraBox = cameraBox
            checkCameraPermissionAndOpen()
        }

        model.eventRequestGalleryOpen.observe(viewLifecycleOwner) { cameraBox ->
            model.tempCameraBox = cameraBox
            openGallery()
        }

        model.isLoadingListPdfLineInfo.observe(viewLifecycleOwner) { isLoading ->
            binding.searchBarView.setLoadingViewVisibility(isLoading)
        }

        pdfTextLineManager.eventExtractorComplated.observe(viewLifecycleOwner) {
            model.isLoadingListPdfLineInfo.postValue(false)
            Log.w("WORD", "isLoadingListPdfLineInfo(false)")
        }

        pdfTextLineManager.eventSearched.observe(viewLifecycleOwner) {
            binding.searchBarView.setSearchCount(pdfTextLineManager.listSearchResult.size)
            pdfTextLineManager.curSearchResultNum =
                binding.pdfRenderView.setListSearchResult(pdfTextLineManager.listSearchResult)
            model.isLoadingListPdfLineInfo.postValue(false)
        }

        model.eventUploadedOverlayJson.observe(viewLifecycleOwner) { success->
            eventUploadedOverlayJson?.value = success
        }

        model.eventErrorMessage.observe(viewLifecycleOwner){ message ->
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun initMenuBarView() {
        binding.menuBarView.viewModel.eventPageNumChange.observe(viewLifecycleOwner) { pageNumber ->
            if (binding.pdfRenderView.pdfRendererCoreInitialised) {
                var smoothScroll = true
                if (abs(curPageNumber - pageNumber) > 3) smoothScroll = false

                oldJumpToPageNumber = pageNumber.toInt() - 1
                binding.pdfRenderView.jumpToPage(oldJumpToPageNumber, smoothScroll)
            }
        }

        binding.menuBarView.viewModel.drawingMode.observe(viewLifecycleOwner) { drawingMode ->
            if (binding.pdfRenderView.pdfRendererCoreInitialised) {
                binding.pdfRenderView.setEnableDrawing(drawingMode)
                binding.floatingDrawingToolbox.visibility =
                    if (drawingMode) View.VISIBLE else View.GONE
            }
        }

        binding.menuBarView.viewModel.eventBtnSearch.observe(viewLifecycleOwner) {
            binding.editPageBarView.viewModel.eventBtnClickedClose.postValue(Unit)
            binding.searchBarView.visibility = View.VISIBLE
        }

        binding.menuBarView.viewModel.eventBtnEditPage.observe(viewLifecycleOwner) {
            binding.searchBarView.viewModel.eventBtnClickedClose.postValue(Unit)
            binding.editPageBarView.visibility = View.VISIBLE
            model.eventChangeEditPageMode.postValue(true)
        }

        binding.menuBarView.viewModel.eventBtnShowGroupBox.observe(viewLifecycleOwner) {
            binding.pdfRenderView.showDialogGroupInCurrentPage()
        }

        binding.menuBarView.viewModel.eventBtnQrCode.observe(viewLifecycleOwner) { barcode ->
            binding.pdfRenderView.showQrCodeInCurrentPage(barcode)
        }
    }

    private fun initSearchBarView() {
        binding.searchBarView.viewModel.eventSearch.observe(viewLifecycleOwner) { searchText ->
            model.isLoadingListPdfLineInfo.postValue(true)
            pdfTextLineManager.doSearchLineBinaryAsync(searchText, searchScope)
        }

        binding.searchBarView.viewModel.eventBtnClickedClose.observe(viewLifecycleOwner) {
            binding.searchBarView.visibility = View.GONE
            binding.searchBarView.initSearching()
            pdfTextLineManager.clearSearchResult()
            binding.pdfRenderView.setListSearchResult(pdfTextLineManager.listSearchResult)
        }

        binding.searchBarView.viewModel.eventBtnClickedPrevious.observe(viewLifecycleOwner) {
            if (curSearchResultInCurPage()) {
                val index = pdfTextLineManager.previousSearchResult()
                binding.pdfRenderView.gotoSearchResult(index)
            } else {
                binding.pdfRenderView.gotoNearstSearchResult(pdfTextLineManager.listSearchResult)
            }
        }

        binding.searchBarView.viewModel.eventBtnClickedNext.observe(viewLifecycleOwner) {
            if (curSearchResultInCurPage()) {
                val index = pdfTextLineManager.nextSearchResult()
                binding.pdfRenderView.gotoSearchResult(index)
            } else {
                binding.pdfRenderView.gotoNearstSearchResult(pdfTextLineManager.listSearchResult)
            }
        }
    }

    private fun initEditPageBarView() {
        binding.editPageBarView.viewModel.eventBtnClickedClose.observe(viewLifecycleOwner) {
            binding.editPageBarView.visibility = View.GONE
            model.eventChangeEditPageMode.postValue(false)
        }

        binding.editPageBarView.viewModel.eventBtnClickedAddPage.observe(viewLifecycleOwner) {
            val curPageNumber = binding.editPageBarView.viewModel.curPageNumber
            val message = "${curPageNumber + 1}페이지에 새로운 페이지를 추가하시겠습니까?"
            showAlertDialog("알림", message) {
                if (binding.pdfRenderView.addPdfPage(curPageNumber)) {
                    binding.menuBarView.viewModel.setPageTotalCount(binding.pdfRenderView.totalPageCount)
                }
            }
        }

        binding.editPageBarView.viewModel.eventBtnClickedSubPage.observe(viewLifecycleOwner) {
            val curPageNumber = binding.editPageBarView.viewModel.curPageNumber
            val message = "${curPageNumber}페이지를 삭제 하시겠습니까?"
            showAlertDialog("알림", message) {
                if (binding.pdfRenderView.subPdfPage(curPageNumber)) {
                    binding.menuBarView.viewModel.setPageTotalCount(binding.pdfRenderView.totalPageCount)
                }
            }
        }

        binding.editPageBarView.viewModel.eventBtnClickedReloadPage.observe(viewLifecycleOwner) {

        }

        binding.editPageBarView.viewModel.eventBtnClickedAddTextbox.observe(viewLifecycleOwner) {
            binding.pdfRenderView.addTextBoxInPage(curPageNumber)
        }

        binding.editPageBarView.viewModel.eventBtnClickedAddCamerabox.observe(viewLifecycleOwner) {
            binding.pdfRenderView.addCameraBoxInPage(curPageNumber)
        }

    }

    private fun initPdfRenderView() {
        binding.pdfRenderView.eventInitedRenderCore.observe(viewLifecycleOwner) {
            binding.menuBarView.setPageTotalCount(binding.pdfRenderView.totalPageCount)
            initFloatingDrawingToolbox()
        }

        binding.pdfRenderView.eventGotoSearchResultIndex.observe(viewLifecycleOwner) { curSearchResultNum ->
            pdfTextLineManager.curSearchResultNum = curSearchResultNum
        }

        binding.pdfRenderView.ppcEvent.observe(viewLifecycleOwner) { ctrlLog ->
            Log.d("SQN", "ppcEvent: ${ctrlLog.ctrl.id}, ${ctrlLog.ctrl.type}, ${ctrlLog.value}")
            if (ctrlLog.value.isEmpty()) ctrlLog.value = "empty"
            SendQueueManager.getInstance(requireContext()).enqueue(ctrlLog)
        }

        binding.pdfRenderView.statusListener = object : PdfRendererView.StatusCallBack {
            override fun onPdfRenderSuccess() {
                model.pdfFile?.let {
                    model.isLoadingListPdfLineInfo.postValue(true)
                    pdfTextLineManager.extractTextPdfFile(requireContext(), it)
                }
            }

            override fun onError(error: Throwable) {
                // PDF 렌더 에러
                Log.e(TAG, "======= ${error.message}")
            }

            override fun onPdfLoadStart() {
                // PDF 렌더 스타트
                model.isLoadingListPdfLineInfo.postValue(true)
                Log.w("WORD", "isLoadingListPdfLineInfo(true)")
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

                val showBtnShowGroupBox = haveDialogGrupInPage(currentPage)
                val showBtnQrCode = haveQRDialogGrupInPage(currentPage)

                binding.menuBarView.setCurrentPageNumber(
                    "$currentPage",
                    showBtnShowGroupBox,
                    showBtnQrCode
                )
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

    fun loadPdfFileFromAssets(
        pdfFilePath: String,
        pdfPassword: String? = null,
        overlayJsonPath: String? = null,
        constraintsJsonPath: String? = null
    ) {
        copyPdfFromAssetsToCache(pdfFilePath)?.let { pdfFile ->
            model.loadPdfFileFromAssets(pdfFile, pdfPassword, overlayJsonPath, constraintsJsonPath)
            model.pdfFile?.let {
                binding.pdfRenderView.initWithFile(it)
            }
        }

        model.overlayJsonPath?.let { assetName ->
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
    private fun curSearchResultInCurPage(): Boolean {
        val curSearchResult = pdfTextLineManager.listSearchResult.getOrNull(pdfTextLineManager.curSearchResultNum)
        model.overlayManager?.let { overlayManager ->
            if (overlayManager.isInitialized) {
                val pagPtl = overlayManager.getPageTpl(curPageNumber)
                if (curSearchResult != null && pagPtl != null) {
                    //Log.d("WORD", " curSearchResult.page = ${curSearchResult.page}, pagPtl.pdfPageNo = ${pagPtl.pdfPageNo}")
                    if (abs(curSearchResult.page - pagPtl.pdfPageNo) > 1) return false
                }
            } else {
                if (curSearchResult != null) {
                    //Log.d("WORD", " curSearchResult.page = ${curSearchResult.page}, curPageNumber = ${curPageNumber}")
                    if (abs(curSearchResult.page - curPageNumber) > 1) return false
                }
            }
        }

        return true
    }

    private fun showAlertDialog(title: String, message: String, positiveLisener: () -> Unit) {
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

    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                openCamera()
            } else {
                Toast.makeText(requireContext(), "카메라 권한이 필요합니다.", Toast.LENGTH_SHORT).show()
            }
        }

    private fun checkCameraPermissionAndOpen() {
        when {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }

            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                Toast.makeText(requireContext(), "카메라 사용 권한이 필요합니다.", Toast.LENGTH_SHORT).show()
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }

            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    /** 카메라 실행 후 결과 처리 */
    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->

            if (!success || imageUri == null) return@registerForActivityResult

            // ⭐ URI 기반 보정 (path 사용 ❌)
            val fixedBitmap = fixCameraImage(requireContext(), imageUri!!)

            val savedPath = saveBitmapToInternalStorage(
                requireContext(),
                fixedBitmap
            )

            model.tempCameraBox?.let { cameraBox ->
                cameraBox.setFilePath(savedPath)

                val info = cameraBox.tag as ControlInfo
                model.overlayManager?.changeImagePathCameraAttachmentCtrlInPage(
                    info.pageNo,
                    info.id,
                    savedPath
                )
            }
        }

    fun fixCameraImage(context: Context, uri: Uri): Bitmap {

        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Cannot open input stream")

        val bitmap = BitmapFactory.decodeStream(inputStream)

        val exif = context.contentResolver.openInputStream(uri)?.use {
            ExifInterface(it)
        } ?: return bitmap

        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        val matrix = Matrix()

        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
        }

        return Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true
        )
    }


    private fun openCamera() {
        imageUri = createTempImageUri()
        takePictureLauncher.launch(imageUri)
    }

    private fun createTempImageUri(): Uri {
        val file = File(requireContext().filesDir, "temp_capture.png")

        return FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )
    }

    private fun haveDialogGrupInPage(currentPage: Int): Boolean {
        binding.pdfRenderView.overlayManager.getPageTpl(currentPage)?.pdfPageNo?.let { pdfPageNo ->
            binding.pdfRenderView.constraintsManager.getPageInfo(pdfPageNo)
                ?.let { constraintsInPage ->
                    return !constraintsInPage.dialoges.isNullOrEmpty()
                }
        }
        return false
    }

    private fun haveQRDialogGrupInPage(currentPage: Int): Boolean {
        binding.pdfRenderView.overlayManager.getPageTpl(currentPage)?.pdfPageNo?.let { pdfPageNo ->
            binding.pdfRenderView.constraintsManager.getPageInfo(pdfPageNo)
                ?.let { constraintsInPage ->
                    return !constraintsInPage.qr_dialoges.isNullOrEmpty()
                }
        }
        return false
    }

    fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap): String {
        val fileName = "img_${System.currentTimeMillis()}.png"
        val file = File(context.filesDir, fileName)

        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.flush()
        }
        return file.absolutePath
    }

    fun loadPdfFile(
        pdfFilePath: String,
        pdfPassword: String? = null,
        overlayJsonPath: String? = null,
        constraintsJsonPath: String? = null
    ) {
        val pdfFile = File(pdfFilePath)

        loadPdfFile(pdfFile, pdfPassword, overlayJsonPath, constraintsJsonPath)
    }

    fun loadPdfFile(
        pdfFile: File,
        pdfPassword: String? = null,
        overlayJsonPath: String? = null,
        constraintsJsonPath: String? = null
    ) {
        if (!pdfFile.exists()) {
            Log.e("PDF", "PDF 파일이 존재하지 않음: ${pdfFile.absolutePath}")
            return
        }

        model.loadPdfFile(pdfFile, pdfPassword, overlayJsonPath, constraintsJsonPath)

        model.pdfFile?.let {
            binding.pdfRenderView.initWithFile(it)
        }
    }

    fun loadPdfFile(
        docInfo: DOOpenDocumentInfo,
        pdfPassword: String? = null,
        overlayJsonPath: String? = null,
        constraintsJsonPath: String? = null
    ) {
        val pdfFile = docInfo.File
        if (!pdfFile.exists()) {
            Log.e("PDF", "PDF 파일이 존재하지 않음: ${pdfFile.absolutePath}")
            return
        }

        model.loadPdfFile(pdfFile, pdfPassword, overlayJsonPath, constraintsJsonPath)

        model.pdfFile?.let {
            binding.pdfRenderView.initWithFile(it)
        }

        model.downloadOverlay(docInfo.pdfInfo)
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.pdfRenderView.release()
        searchScope.cancel()
    }

    fun uploadOverlayJson(){
        model.uploadOverlay()
    }

    private fun openGallery() {
        pickImageLauncher.launch("image/*")
    }

    private fun loadBitmapWithExif(context: Context, uri: Uri): Bitmap {

        val resolver = context.contentResolver

        val bitmap = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        } ?: throw IllegalStateException("Bitmap decode failed")

        val exif = resolver.openInputStream(uri)?.use {
            ExifInterface(it)
        }

        val orientation = exif?.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        ) ?: ExifInterface.ORIENTATION_NORMAL

        val matrix = Matrix()

        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
        }

        return Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true
        )
    }
}