package com.procedure.mobile.proto.pdf.helper

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleCoroutineScope
import com.procedure.mobile.databinding.ActivityTestMainBinding
import com.procedure.mobile.tobe.pdfviewer.HeaderData
import com.procedure.mobile.tobe.pdfviewer.PdfRendererCore
import com.procedure.mobile.tobe.pdfviewer.PdfRendererView
import java.io.File

/**
 * bind.pdfview 객체 싱클턴 생성 및 선언
 */
@SuppressLint("StaticFieldLeak")
object PdfInitialize {

    private const val TAG = "PdfInitialize"

    private var context: Context? = null

    private var binding: ActivityTestMainBinding? = null

    private var isInitialized = false

    /**
     * 초기화
     */
    fun init(context: Context, binding: ActivityTestMainBinding) {
        if (isInitialized) {
            Log.w(TAG, "Already initialized. Skipping re-initialization.")
            return
        }
        // 누수 방지
        PdfInitialize.context = context.applicationContext
        PdfInitialize.binding = binding
        isInitialized = true
    }

    /**
     * 사용한 공통 객체 삭제
     */
    fun reset() {
        context = null
        binding = null
        isInitialized = false
        Log.d(TAG, "PdfInitialize reset complete")
    }

    /**
     * Asset 에 저장된 PDF 파일을 Copy 하여 단말 안에
     * 저장소 경로로 Copy 및 전송 하여 전달된 PDF 파일 불러 들임
     */
    fun initializeWithLocalFile(file: File, statusCallback: PdfRendererView.StatusCallBack) {
        requireInit()
        val ctx = context!!
        val bind = binding!!
        val (width, height) = getPdfPageSize(file, 0)
        Log.d(TAG, "Page 0: $width x $height")
        Log.d(TAG, "Local Files Exist")
        bind.pdfview.initWithFile(file)
        bind.pdfview.statusListener = statusCallback
    }

    /**
     * 원격 상에 있는 PDF 파일 로드함
     */
    fun initializeWithURLFile(
        url: String,
        headers: HeaderData = HeaderData(),
        lifecycleCoroutineScope: LifecycleCoroutineScope,
        lifecycle: Lifecycle
    ) {
        requireInit()
        val ctx = context!!
        val bind = binding!!
        bind.pdfview.initWithUrl(url, headers, lifecycleCoroutineScope, lifecycle)
    }

    /**
     * 원격 상에 있는 PDF 파일 로드함
     */
    fun initializeWithUriFile(uri: Uri, statusCallback: PdfRendererView.StatusCallBack) {
        requireInit()
        val ctx = context!!
        val bind = binding!!
        Log.d(TAG, "PDF Uri: $uri")
        bind.pdfview.initWithUri(uri)
        bind.pdfview.statusListener = statusCallback
    }

    /**
     *
     */
    fun getPdfViewTotalPage(): Int {
        return if (this.isInitialized) {
            binding!!.pdfview.totalPageCount
        } else {
            -1
        }
    }

    /**
     * 초기화 필요 한지 아닌지 check
     */
    private fun requireInit() {
        if (!isInitialized || context == null || binding == null) {
            throw IllegalStateException("PdfInitialize must be initialized first.")
        }
    }

    private fun getPdfPageSize(pdfFile: File, pageIndex: Int): Pair<Int, Int> {
        val fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val pdfRenderer = PdfRenderer(fileDescriptor)

        val page = pdfRenderer.openPage(pageIndex)
        val width = page.width      // px 단위
        val height = page.height    // px 단위
        page.close()
        pdfRenderer.close()
        fileDescriptor.close()

        return Pair(width, height)
    }
}