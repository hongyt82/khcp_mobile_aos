package com.procedure.mobile.tobe.act

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.procedure.mobile.databinding.ActivityPdfDrBinding
import com.procedure.mobile.tobe.instance.TemplateManager
import com.procedure.mobile.tobe.pdfviewer.PdfRendererView
import com.procedure.mobile.tobe.proto.dummy.FitPolicy
import com.procedure.mobile.tobe.proto.dummy.Template
import com.procedure.mobile.tobe.proto.dummy.UseBox
import com.tom_roush.pdfbox.pdmodel.PDDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * PDFViewer (PdfRendererView) 해당 부분과
 * PDFBox 의 역할 기능 분리
 * 역할 분리:
 *  * - 렌더링: PdfRendererView (Pdf-Viewer)
 *  * - 편집/추출: PDFBox-Android (PDDocument)
 *  PDF-Viewer 와 PDFBox 에서 바라 보는 File 객체는
 *  같은 File 객체를 바라 본다.
 *  즉 현재의 PdfHostDRActivity 내에서의 전달받는
 *  intent.getStringExtra("DATA") 의 사항은
 *  TestPDFEntryActivity 에서 원격이든 내부 Asset 의 자원이든
 *  PDF 자원이 모두 처리되어 저장된 저장경로를 전달 받아 File 객체를
 *  만들어 현재의 Activity 에서 하나의 자원을 공유하여 사용한다.
 */
class PdfHostDRActivity : AppCompatActivity() {

    private lateinit var pdfView: PdfRendererView
    private var pd: PDDocument? = null
    private lateinit var binding: ActivityPdfDrBinding
    private var currentWorkingFile: File? = null
    private val TAG: String = "PdfHostDRActivity"

    // Dummy Template 모델 기준 으로
    private lateinit var template: Template

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPdfDrBinding.inflate(layoutInflater)
        setContentView(binding.root)
        pdfView = binding.pdfView
        val mode = intent.getStringExtra("MODE")
        val data = intent.getStringExtra("DATA")

        if (mode.isNullOrBlank() || data.isNullOrBlank()) {
            toast("PDF 소스 정보가 없습니다.")
            finish()
            return
        }
        initViewerBySource(mode, data)
        // 바로 호출해서 결과 확인
        template = try {
            loadAndValidateTemplate("template.json").also {
                Toast.makeText(this, "Template OK (${it.pages.size} pages)", Toast.LENGTH_SHORT)
                    .show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Template error: ${e.message}", Toast.LENGTH_LONG).show()
            finish() // 치명적이면 액티비티 종료(선택)
            return
        }
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onStop() {
        super.onStop()
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        runCatching {
            pd?.close()
            // 이전에 저장된 사항 초기화 후 다시 설정
            TemplateManager.clear()
        }
    }

    // onCreate 내부: 로드 + 검증 + 상세 로그
    fun loadAndValidateTemplate(assetName: String): Template {
        fun check(cond: Boolean, okMsg: String, errMsg: String) {
            if (cond) {
                Log.d(TAG, "OK  | $okMsg")
            } else {
                Log.e(TAG, "FAIL| $errMsg")
                throw IllegalArgumentException(errMsg)
            }
        }

        val json = assets.open(assetName).bufferedReader().use { it.readText() }
        Log.i(TAG, "Reading '$assetName' (${json.length} bytes)")
        // 현재 객체는 확인용 으로만
        val tpl = Gson().fromJson(json, Template::class.java)
        // 실제 싱글턴 매니져 설정
        val template = TemplateManager.loadFromJson(json)
        Log.i(TAG, "Template :  '$template")

        // 메타 검증
        check(
            tpl.pages.size >= 3,
            "pages >= 3 (${tpl.pages.size})",
            "Template must have at least 3 pages (found ${tpl.pages.size})."
        )

        check(
            tpl.useBox == UseBox.CropBox,
            "useBox=${tpl.useBox}",
            "useBox must be CropBox."
        )

        check(
            tpl.fitPolicy == FitPolicy.contain,
            "fitPolicy=${tpl.fitPolicy}",
            "fitPolicy must be 'contain'."
        )

        // 페이지/필드 검증
        tpl.pages.forEach { p ->
            Log.d(
                TAG,
                "Page ${p.index}: sizePt=(${p.sizePt.w},${p.sizePt.h}), rotation=${p.rotation}, fields=${p.fields.size}"
            )

            check(
                p.sizePt.w > 0 && p.sizePt.h > 0,
                "page[${p.index}] size OK",
                "Invalid page size at index=${p.index} : ${p.sizePt}"
            )

            check(
                p.rotation in listOf(0, 90, 180, 270),
                "page[${p.index}] rotation OK",
                "Invalid rotation ${p.rotation} at page=${p.index}"
            )

            val wPt = p.sizePt.w
            val hPt = p.sizePt.h
            val eps = 0.01

            p.fields.forEach { f ->
                check(
                    f.rectPt.size == 4,
                    "field[${f.id}] rect size OK",
                    "rectPt must be [x,y,w,h] at field=${f.id}"
                )

                val (x, y, w, h) = f.rectPt
                check(
                    w > 0 && h > 0,
                    "field[${f.id}] w/h > 0",
                    "w/h must be > 0 at field=${f.id}"
                )

                check(
                    x >= 0 && y >= 0,
                    "field[${f.id}] x,y >= 0",
                    "x/y must be >= 0 at field=${f.id}"
                )

                check(
                    x + w <= wPt + eps && y + h <= hPt + eps,
                    "field[${f.id}] within page bounds",
                    "rectPt out of bounds at field=${f.id} page=${p.index} rect=${f.rectPt} page=($wPt,$hPt)"
                )

                check(
                    f.type in listOf("text", "number", "checkbox"),
                    "field[${f.id}] type OK (${f.type})",
                    "Unsupported type '${f.type}' at ${f.id}"
                )
            }
        }

        Log.i(TAG, "Template OK: ${tpl.pages.size} pages")
        return tpl
    }

    /** Source 처리: cached_file(권장) 기반으로 Viewer/PDFBox 초기화 */
    private fun initViewerBySource(mode: String, data: String) {
        Log.e(TAG, "======= initViewerBySource >> $mode  ||  $data========")
        // TestPDFActivity 에서 이미 생성 하여 저장된 위치의 경로 정보를 그대로 전달 받아 File 객체를
        // 만들어 해당 부분을 지향 하고 가져 온다. (즉 외부 에서 로드된 유형이 어떻든 공용화 된 저장 구역을 확보 하여 사용 한다.)
        when (mode) {
            "cached_file", "file_path" -> {
                val file = File(data)
                if (!file.exists()) {
                    Log.e(TAG, "=======$data========")
                    toast("파일을 찾을 수 없습니다: $data")
                    finish()
                    return
                }
                currentWorkingFile = file
                initViewerWithLocalFile(file)
                openPdfBoxWithFile(file)
            }

            else -> {
                // 권장 플로우가 아닌 경우: 파일 경로를 그대로 처리
                val file = File(data)
                currentWorkingFile = file
                initViewerWithLocalFile(file)
                openPdfBoxWithFile(file)
            }
        }

        // 렌더 완료 후 오버 레이 초기화
        pdfView.statusListener = object : PdfRendererView.StatusCallBack {
            override fun onPdfRenderSuccess() {
                // PDF Viewer 렌더링 완료
                prepareOverlay()
            }

            override fun onError(error: Throwable) {
                // PDF 렌더 에러
                Log.e(TAG, "======= ${error.message}")
                toast("Viewer 오류: ${error.message}")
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
            override fun onPageChanged(currentPage: Int, totalPage: Int) {}
        }
    }

    /** Viewer: 로컬 파일 초기화 (내부 캐시를 새로 만들지 않음) */
    /** TestPDFViewerActivity 에서 이미 생성한 위치의 경로에 File 객체 자체를 받는다.**/
    private fun initViewerWithLocalFile(file: File) {
        pdfView.initWithFile(file) // CacheStrategy 기본값 사용
    }

    /** PDFBox: 작업본 로드 */
    private fun openPdfBoxWithFile(file: File) {
        runCatching { pd?.close() }
        pd = PDDocument.load(file)
    }

    /** 예시: PDFBox 편집 후 저장 & Viewer 갱신 */
    private fun exampleEditAndSave() {
        val file = currentWorkingFile ?: return
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                PDDocument.load(file).use { doc ->
                    // TODO: 편집 로직 (본문 텍스트/이미지/주석 추가 등)
                    doc.save(file)
                }
            }
            // 갱신: Viewer 재초기화 (또는 partial reload)
            initViewerWithLocalFile(file)
        }
    }

    /** 오버 레이 초기화 (재정의 필요) */
    private fun prepareOverlay() {
        // TODO: 페이지별 크기/간격을 수집해 OverlayAdapter에 전달하고
        // 각 장마다 1:1 매칭되는 오버레이 뷰를 배치하세요.
        Log.e(TAG, "=========prepareOverlay======")
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

//    /** 필요하면 Uri 초기화 메서드 (현재 플로우에서는 사용되지 않지만 레거시 대비) */
//    private fun initViewerWithContentUri(uri: Uri) {
//        pdfView.initWithUri(uri)
//    }
//
//    /** 필요하면 원격 URL 초기화 메서드 (현재 플로우에서는 사용되지 않음) */
//    private fun initViewerWithRemoteUrl(url: String) {
//        pdfView.initWithUrl(
//            url = url,
//            headers = HeaderData(),
//            lifecycleCoroutineScope = lifecycleScope,
//            lifecycle = lifecycle
//        )
//    }
}