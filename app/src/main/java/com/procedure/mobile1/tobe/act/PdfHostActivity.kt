package com.procedure.mobile1.tobe.act

import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.procedure.mobile1.databinding.ActivityPdfHostBinding
import com.procedure.mobile1.tobe.pdfviewer.PdfRendererView
import com.procedure.mobile1.tobe.proto.extract.CustomRegionStripper
import com.procedure.mobile1.tobe.proto.interop.PdfInterOp
import com.procedure.mobile1.tobe.proto.util.findInnerRecycler
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 현재의 Activity 는 일단 참고용 으로만 존재 하며
 * 추가적인 사항은 일단 홀드
 *
 * 역할 분리:
 * - 렌더링: PdfRendererView (Pdf-Viewer)
 * - 편집/추출: PDFBox-Android (PDDocument)
 * - 브릿지: PdfInterOp (px<->pt, 페이지 rect 저장)
 * - 오버레이: RecyclerView + OverlayAdapter (페이지별 1:1 레이어)
 *
 * 중요 포인트:
 * - PdfRendererView는 initWithUrl("file://...") 사용
 * - 영역 추출은 Rectangle2D 대신 CustomRegionStripper 또는 RectF 오버로드 사용
 * - 편집 후: document.save(path) -> 뷰어 재초기화 -> PDDocument 재오픈
 */
class PdfHostActivity : AppCompatActivity() {

    private val TAG: String = Class::class.simpleName.toString()

    private lateinit var b: ActivityPdfHostBinding

    // Viewer & Overlay
    private lateinit var pdfView: PdfRendererView
    private lateinit var overlayList: RecyclerView
//    private var overlayAdapter: OverlayAdapter? = null

    // 현재 세션
    private var pd: PDDocument? = null
    private var interOp: PdfInterOp? = null
    private var currentPdfFile: File? = null
    private var password: String? = null
    private var modeExtra: String? = null
    private var dataExtra: String? = null

    // 단순 예시: 페이지별 포인트(PDF pt 좌표) 누적 저장
    private val overlayPoints = mutableMapOf<Int, MutableList<Pair<Float, Float>>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityPdfHostBinding.inflate(layoutInflater)
        setContentView(b.root)
        pdfView = b.pdfView
        overlayList = b.overlayList
        // 1) extras 우선
        modeExtra = intent.getStringExtra("MODE")
        dataExtra = intent.getStringExtra("DATA")
        password = intent.getStringExtra("password")

        if (!modeExtra.isNullOrBlank() && !dataExtra.isNullOrBlank()) {
            // TestPDFViewerActivity에서 던진 4가지 케이스 (asset/file_path/content_uri/remote_url)
            initViewerBySource(modeExtra!!, dataExtra!!, password)
            return
        } else {
            // 일단 그냥 종료 Data 값이 없으면
            finish()
        }

        val uri: Uri = intent.data
            ?: run { toast("PDF Uri 없음"); finish(); return }

        lifecycleScope.launch {
            // 1) Uri -> 캐시에 복사(뷰어/박스가 공유 하는 실제 파일 경로)
            val absPath = withContext(Dispatchers.IO) { copyToCache(uri) }
            currentPdfFile = File(absPath)

            // 2) PDFBox 로드 (암호 있으면 함께)
            withContext(Dispatchers.IO) {
                pd = if (password.isNullOrEmpty()) PDDocument.load(currentPdfFile)
                else PDDocument.load(currentPdfFile, password)
            }
            interOp = PdfInterOp(pd!!)

            // 3) Viewer 초기화 (initWithUrl("file://..."))
            initViewerWithLocalFile(absPath)

            // 4) 버튼들
            b.btnAddPage.setOnClickListener { addPage() }
            b.btnDelPage.setOnClickListener { deleteCurrentPage() }
            b.btnRotate.setOnClickListener { rotateCurrentPage() }
            b.btnExtract.setOnClickListener { extractAllText() }
//            b.btnSaveJson.setOnClickListener { saveOverlayJson() }
        }
    }

    // -------------------- Viewer --------------------

    private fun initViewerWithLocalFile(absPath: String) {
        val fileUrl = "file://$absPath"
        //pdfView.initWithFile()
        //pdfView.initWithUrl()
        //pdfView.initWithUri()
        pdfView.initWithUrl(
            url = fileUrl,
            lifecycleCoroutineScope = lifecycleScope,
            lifecycle = lifecycle
        )

        pdfView.statusListener = object : PdfRendererView.StatusCallBack {
            override fun onPdfLoadStart() { /* no-op */
            }

            override fun onPdfLoadProgress(
                progress: Int,
                downloadedBytes: Long,
                totalBytes: Long?
            ) {
                // 로컬 파일이면 거의 즉시 완료
            }

            override fun onPdfLoadSuccess(absolutePath: String) {
                // 필요 시 library가 알려주는 로컬 경로 사용 가능
            }

            override fun onError(error: Throwable) {
                Log.e(TAG,"${error.message}")
                toast("Viewer 오류: ${error.message}")
            }

            override fun onPageChanged(currentPage: Int, totalPage: Int) {
                // 필요 시 현재 페이지 기반 로직
            }

            override fun onPdfRenderStart() { /* no-op */
            }

            override fun onPdfRenderSuccess() {
                // 렌더 완료 → 페이지 실제 배치가 끝남 → 오버레이 동기화
                prepareOverlay()
            }
        }
    }

    // PdfHostActivity.kt
    private fun prepareOverlay() {
        val io = interOp ?: return

        // 1) 페이지 개수와 초기 높이(임시값) 준비
        val pageCount = io.pageCount()
        val initialHeights = MutableList(pageCount) { 1200 } // 임시 값, 이후 실측으로 갱신

//        // 2) 어댑터 생성 시 pageHeights 전달
//        overlayAdapter = OverlayAdapter(
//            pageHeights = initialHeights,
//            interOp = io
//        ) { pageIndex, xPx, yPx ->
//            val pt = io.viewToPdf(pageIndex, xPx, yPx)
//            // (예시) 터치 근처 텍스트
//            lifecycleScope.launch(Dispatchers.IO) {
//                val page = io.getPage(pageIndex)
//                val txt = localTextAt(pageIndex, page, pt.x, pt.y)
//                withContext(Dispatchers.Main) {
//                    if (txt.isNotBlank()) toast("텍스트: ${txt.take(50)}")
//                }
//            }
//            overlayPoints.getOrPut(pageIndex) { mutableListOf() }.add(pt.x to pt.y)
//        }

//        overlayList.apply {
//            layoutManager = LinearLayoutManager(this@PdfHostActivity).apply {
//                orientation = RecyclerView.VERTICAL
//            }
//            itemAnimator = null
//            adapter = overlayAdapter
//            visibility = View.VISIBLE
//        }

        // 3) PdfRendererView 내부 RecyclerView를 찾아 실측 높이 스냅샷 → 어댑터 갱신
        val pdfRV = (pdfView as? ViewGroup)?.findInnerRecycler() // util 함수 사용
        if (pdfRV != null) {
            fun snapshotHeights(): List<Int> {
                val heights = MutableList(pageCount) { 0 }
                for (i in 0 until pageCount) {
                    val vh = pdfRV.findViewHolderForAdapterPosition(i)
                    heights[i] = when {
                        vh?.itemView != null -> vh.itemView.measuredHeight.coerceAtLeast(10)
                        i > 0 && heights[i - 1] > 0 -> heights[i - 1]
                        else -> 1200
                    }
                    // 각 페이지 화면 사각형(px)도 interOp에 반영
                    vh?.itemView?.let { item ->
                        val r = Rect()
                        item.getGlobalVisibleRect(r)
                        val pr = Rect()
                        item.rootView.getGlobalVisibleRect(pr)
                        r.offset(-pr.left, -pr.top)
                        io.updateViewRect(i, r)
                    }
                }
                return heights
            }

            // 최초 1회 갱신
            overlayList.post {
//                overlayAdapter?.updateHeights(snapshotHeights())
            }
            // 스크롤/레이아웃 변화 때 갱신(정밀도↑)
            pdfRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
//                    overlayAdapter?.updateHeights(snapshotHeights())
                }
            })
            pdfRV.viewTreeObserver.addOnGlobalLayoutListener {
//                overlayAdapter?.updateHeights(snapshotHeights())
            }
        }
    }

    // 2) 소스 타입 명시용 sealed class
    private sealed class ViewerOpenable {
        data class RemoteUrl(val url: String): ViewerOpenable()
        data class LocalFile(val file: File): ViewerOpenable()
        data class ContentUri(val uri: Uri): ViewerOpenable()
    }

    // 1) 호출부: onCreate에서 Uri/Mode를 해석해서 이 함수만 부르면 됩니다.
    private fun initViewerBySource(
        mode: String,               // "asset" | "file_path" | "content_uri" | "remote_url"
        data: String,               // 파일명/절대경로/uri string/url
        password: String?
    ) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val opened = when (mode) {
                    "remote_url" -> ViewerOpenable.RemoteUrl(data)
                    "content_uri" -> ViewerOpenable.ContentUri(Uri.parse(data))
                    "file_path" -> {
                        val f = File(data); require(f.exists()) { "파일 없음: $data" }
                        ViewerOpenable.LocalFile(f)
                    }
                    "asset" -> {
                        // assets → 캐시로 복사
                        val cache = File.createTempFile("asset_", ".pdf", cacheDir)
                        assets.open(data).use { input ->
                            cache.outputStream().use { output -> input.copyTo(output) }
                        }
                        ViewerOpenable.LocalFile(cache)
                    }
                    else -> error("지원하지 않는 MODE: $mode")
                }

                withContext(Dispatchers.Main) {
                    // PDFBox도 같은 파일/소스로 로드
                    //openPdfBoxDocument(opened, password)
                    // Viewer 초기화
                    //initPdfViewer(opened)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { toast("열기 실패: ${e.message}") }
            }
        }
    }



    // -------------------- PDFBox 편집/추출 --------------------

    private fun addPage() {
        val doc = pd ?: return
        val file = currentPdfFile ?: return

        lifecycleScope.launch(Dispatchers.IO) {
            doc.addPage(PDPage())
            doc.save(file.absolutePath)
            withContext(Dispatchers.Main) { reloadViewer("페이지 추가") }
        }
    }

    private fun deleteCurrentPage() {
        val doc = pd ?: return
        val file = currentPdfFile ?: return
        val current = currentVisiblePageIndex() ?: 0

        lifecycleScope.launch(Dispatchers.IO) {
            if (doc.numberOfPages > 1 && current in 0 until doc.numberOfPages) {
                doc.removePage(current)
                doc.save(file.absolutePath)
                withContext(Dispatchers.Main) { reloadViewer("페이지 삭제: $current") }
            } else {
                withContext(Dispatchers.Main) { toast("삭제 불가") }
            }
        }
    }

    private fun rotateCurrentPage() {
        val doc = pd ?: return
        val file = currentPdfFile ?: return
        val idx = currentVisiblePageIndex() ?: 0

        lifecycleScope.launch(Dispatchers.IO) {
            val page = doc.getPage(idx)
            page.rotation = ((page.rotation ?: 0) + 90) % 360
            doc.save(file.absolutePath)
            withContext(Dispatchers.Main) { reloadViewer("회전: ${page.rotation}") }
        }
    }

    private fun extractAllText() {
        val doc = pd ?: return
        lifecycleScope.launch(Dispatchers.IO) {
            val stripper = PDFTextStripper()
            val all = stripper.getText(doc)
            withContext(Dispatchers.Main) { toast("텍스트 길이: ${all.length}") }
        }
    }

    // Rectangle2D 없이 영역 텍스트 추출 (커스텀 스트리퍼 사용)
    private fun localTextAt(pageIndex: Int, page: PDPage, xPt: Float, yPt: Float): String {
        val io = interOp ?: return ""
        val g = io.geometry(pageIndex)

        // 8x8pt 박스 예시 (PDF 좌표: 원점 하단)
        val region = RectF(
            xPt - 4f,    /* left   */
            yPt + 4f,    /* top    */
            xPt + 4f,    /* right  */
            yPt - 4f     /* bottom */
        )

        val stripper = CustomRegionStripper(
            pageHeightPt = g.pdfHeightPt,
            regionPt = region
        ).apply {
            startPage = pageIndex + 1
            endPage = pageIndex + 1
        }

        stripper.getText(io.document()) // 내부적으로 processTextPosition 호출
        return stripper.collected().trim()
    }

    // -------------------- 공통/유틸 --------------------

    private fun reloadViewer(reason: String) {
        val path = currentPdfFile?.absolutePath ?: return
        // Viewer 재초기화
        initViewerWithLocalFile(path)

        // PDFBox도 새로 로드하여 interOp 업데이트
        lifecycleScope.launch(Dispatchers.IO) {
            val reopened = if (password.isNullOrEmpty())
                PDDocument.load(File(path))
            else
                PDDocument.load(File(path), password)
            pd?.close()
            pd = reopened
            interOp?.reopen(reopened)

            withContext(Dispatchers.Main) { toast(reason) }
        }
    }

    private fun copyToCache(source: Uri): String {
        val tmp = File.createTempFile("doc", ".pdf", cacheDir)
        contentResolver.openInputStream(source)?.use { input ->
            tmp.outputStream().use { output -> input.copyTo(output) }
        }
        return tmp.absolutePath
    }

    private fun currentVisiblePageIndex(): Int? {
        val lm = (pdfView as? View)?.let { _ ->
            // PdfRendererView 내부가 라이브러리 버전에 따라 달라질 수 있어
            // 페이지 인덱스는 statusListener의 onPageChanged로 추적하거나
            // OverlayRecycler의 LayoutManager에서 firstVisibleItem을 사용해도 됨.
            (overlayList.layoutManager as? LinearLayoutManager)
        } ?: return null
        return lm.findFirstVisibleItemPosition().takeIf { it != RecyclerView.NO_POSITION }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    override fun onDestroy() {
        super.onDestroy()
        try {
            pd?.close()
        } catch (_: Throwable) {
        }
    }



}