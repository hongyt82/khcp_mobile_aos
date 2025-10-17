package com.procedure.mobile.tobe.act

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.procedure.mobile.databinding.ActivityPdfDrBinding
import com.procedure.mobile.tobe.api.ApiClient
import com.procedure.mobile.tobe.api.CtrlLog
import com.procedure.mobile.tobe.controller.DrawingToolbar
import com.procedure.mobile.tobe.instance.ConstraintsManager
import com.procedure.mobile.tobe.instance.TemplateManager
import com.procedure.mobile.tobe.instance.model.ConstraintsForTemplate
import com.procedure.mobile.tobe.instance.model.Field
import com.procedure.mobile.tobe.instance.model.PageTpl
import com.procedure.mobile.tobe.instance.model.Template
import com.procedure.mobile.tobe.pdfPageControllerManager.PdfPageControllerManager
import com.procedure.mobile.tobe.pdfviewer.PdfRendererView
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDAcroForm
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDPushButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream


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
    private lateinit var constraints: ConstraintsForTemplate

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
            //loadAndValidateTemplate("template.json").also {
            //loadAndValidateTemplate("formatted_sample_document_analyzer_2025-09-22_overlays.json").also {
            loadAndValidateTemplate("template_2025-10-17_1.json").also {
                Toast.makeText(this, "Template OK (${it.pages.size} pages)", Toast.LENGTH_SHORT)
                    .show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Template error: ${e.message}", Toast.LENGTH_LONG).show()
            finish() // 치명적이면 액티비티 종료(선택)
            return
        }

        val constraintsDocName = ""
        if (constraintsDocName != null && constraintsDocName.isNotBlank()) {
            constraints = try {
                loadAndValidateConstraints(constraintsDocName).also {
                    Toast.makeText(
                        this,
                        "Constraints OK (${it.pages.size} pages)",
                        Toast.LENGTH_SHORT
                    )
                        .show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Constraints error: ${e.message}", Toast.LENGTH_LONG).show()
                finish() // 치명적이면 액티비티 종료(선택)
                return
            }
        }

        initDrawingTools()
        initTvDisplayInfo()
    }

    private fun initDrawingTools(){
        binding.btndrawing.setOnClickListener {
            //binding.drawingToolbar.visibility = View.VISIBLE
            //binding.btndrawing.visibility = View.GONE
            //pdfView.setEnableDrawing(true)

            lifecycleScope.launch {
                val currentPage = pdfView.recyclerView.getCurrentPageIndex()
                val bitmap = pdfView.getBitmapFromPdfPage(currentPage)
                bitmap?.let {
                    val file = File(cacheDir, "page_${currentPage}.png")
                    FileOutputStream(file).use {
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                    }
                    val intent = Intent(this@PdfHostDRActivity, PdfPageDrawingActivity::class.java)
                    intent.putExtra("page_no", currentPage)
                    intent.putExtra("image_path", file.absolutePath)
                    startActivity(intent)
                } ?: run{
                    AlertDialog.Builder(this@PdfHostDRActivity)
                        .setTitle("알림")
                        .setMessage("요청하신 페이지를 찾을 수 없습니다")
                        .show()
                }
            }
        }

        binding.drawingToolbar.onThicknessChanged = { thickness ->
            var outthinkness = 5f
            when(thickness){
                DrawingToolbar.THICKNESS.T1 -> outthinkness = 5f
                DrawingToolbar.THICKNESS.T2 -> outthinkness = 10f
                DrawingToolbar.THICKNESS.T3 -> outthinkness = 20f
                DrawingToolbar.THICKNESS.T4 -> outthinkness = 40f
                DrawingToolbar.THICKNESS.T5 -> outthinkness = 80f
            }

            pdfView.setDrawingThickness(outthinkness)
        }

        binding.drawingToolbar.onColorChanged = { color ->
            var icolor = Color.BLACK
            when(color){
                DrawingToolbar.COLOR.BLACK -> icolor = Color.BLACK
                DrawingToolbar.COLOR.GRAY -> icolor = Color.GRAY
                DrawingToolbar.COLOR.BLUE -> icolor = Color.BLUE
                DrawingToolbar.COLOR.RED -> icolor = Color.RED
                DrawingToolbar.COLOR.GREEN -> icolor = Color.GREEN
                DrawingToolbar.COLOR.YELLOW -> icolor = Color.YELLOW
            }

            pdfView.setDrawingColor(icolor)
        }

        binding.drawingToolbar.onPenSelected = {
            pdfView.usePen()
        }

        binding.drawingToolbar.onEraserSelected = {
            pdfView.useEraser()
        }

        binding.drawingToolbar.onClearClicked = {
            runOnUiThread {
                val dialog = AlertDialog.Builder(this)
                    .setTitle("알림")
                    .setMessage("현재 페이지의 전체 드로잉을 지우겠습니까?")
                    .setPositiveButton("확인") { _, _ ->
                        pdfView.clearDrawing()
                    }
                    .setNegativeButton("취소", null)
                    .create()
                    .show()
            }
        }

        binding.drawingToolbar.onRedoClicked = {
            pdfView.redoDrawing()
        }

        binding.drawingToolbar.onUndoClicked = {
            pdfView.undoDrawing()
        }

        binding.drawingToolbar.onCloseClicked = {
            binding.drawingToolbar.visibility = View.GONE
            binding.btndrawing.visibility = View.VISIBLE
            pdfView.setEnableDrawing(false)
        }

        TemplateManager.templateChangedEvent.observe(this) {
            pdfView.reDrawing()
        }
    }

    private fun initTvDisplayInfo(){
        PdfPageControllerManager.ppcEvent.observe(this) { ctrlLog ->
            binding.tvEvent.text = "ctrl id=${ctrlLog.ctrl.id}, value=${ctrlLog.value}"
            Log.d(TAG, "event lg : $ctrlLog")

            changeTemplateFromControllerEvent(ctrlLog)

            ApiClient.instance.sendLog(ctrlLog).enqueue(object : retrofit2.Callback<CtrlLog> {
                override fun onResponse(call: Call<CtrlLog>, response: retrofit2.Response<CtrlLog>) {
                    if (response.isSuccessful) {
                        val result = response.body()
                        println("✅ 로그 전송 성공: $result")
                    } else {
                        println("❌ 서버 에러: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<CtrlLog>, t: Throwable) {
                    println("❌ 전송 실패: ${t.message}")
                }
            })
        }

        PdfPageControllerManager.pointEvent.observe(this) { point ->
            binding.tvPointer.text = "X: ${point.first.toInt()}, Y: ${point.second.toInt()}"
        }

        PdfPageControllerManager.ctrlChangeStateEvent.observe(this) { pair ->
            runOnUiThread{
                PdfPageControllerManager.sendResultTargetCtrl(pair.first, pair.second)
            }

        }

        binding.btnSubCtrlState.setOnClickListener {
            PdfPageControllerManager.showLogSubControllersStateInCurrentPage()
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

//        check(
//            tpl.useBox == UseBox.CropBox,
//            "useBox=${tpl.useBox}",
//            "useBox must be CropBox."
//        )

//        check(
//            tpl.fitPolicy == FitPolicy.contain,
//            "fitPolicy=${tpl.fitPolicy}",
//            "fitPolicy must be 'contain'."
//        )

        // 페이지/필드 검증
        tpl.pages.forEach { p ->
            Log.d(
                TAG,
                "Page ${p.page}: sizePt=(${p.width},${p.height}), isChange=${p.isChange}"
            )

            check(
                p.width > 0 && p.height > 0,
                "page[${p.page}] size OK",
                "Invalid page size at index=${p.page} : ${p.width}, ${p.height}"
            )

            val wPt = p.width
            val hPt = p.height
            val eps = 0.01

            p.components.forEach { f ->
                check(
                    f.width > 0 && f.height > 0,
                    "field[${f.id}] w/h > 0",
                    "w/h must be > 0 at field=${f.id}"
                )

                check(
                    f.x >= 0 && f.y >= 0,
                    "field[${f.id}] x,y >= 0",
                    "x/y must be >= 0 at field=${f.id}"
                )

                check(
                    f.x + f.width <= wPt + eps && f.y + f.height <= hPt + eps,
                    "field[${f.id}] within page bounds",
                    "rectPt out of bounds at field=${f.id} page=${p.page} rect=${f.x},${f.y},${f.width},${f.height} page=($wPt,$hPt)"
                )

//                check(
//                    f.type in listOf("textbox", "circleslash", "checkbox", "calendar", "signature"),
//                    "field[${f.id}] type OK (${f.type})",
//                    "Unsupported type '${f.type}' at ${f.id}"
//                )
            }
        }

        Log.i(TAG, "Template OK: ${tpl.pages.size} pages")
        return tpl
    }

    fun loadAndValidateConstraints(assetName: String): ConstraintsForTemplate {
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
        val tpl = Gson().fromJson(json, ConstraintsForTemplate::class.java)
        // 실제 싱글턴 매니져 설정
        val constraintsForTemplate = ConstraintsManager.loadFromJson(json)
        Log.i(TAG, "constraints :  '$constraintsForTemplate")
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

//                val temefile_path01 = "/data/user/0/com.procedure.mobile/cache/temp_asset01.pdf"
//                val temefile_path02 = "/data/user/0/com.procedure.mobile/cache/temp_asset02.pdf"
//                var tempfile = File(temefile_path01)
//                val tempfile2 = File(temefile_path02)
//                if(tempfile.exists()){
//                    tempfile.delete()
//                    tempfile = tempfile2
//                }else if(tempfile2.exists()){
//                    tempfile2.delete()
//                }

                //파일 카피
                //copyFile(file.path, tempfile.path)

                //currentWorkingFile = tempfile
                //exampleEditAndSave()

                initViewerWithLocalFile(file)
                openPdfBoxWithFile(file)
            }

            else -> {
                // 권장 플로우가 아닌 경우: 파일 경로를 그대로 처리
                val file = File(data)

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

    fun copyFile(src: String, dest: String) {
        FileInputStream(File(src)).use { input ->
            FileOutputStream(File(dest)).use { output ->
                input.copyTo(output)
            }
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
                PDDocument.load(file).use { document ->
                    // TODO: 편집 로직 (본문 텍스트/이미지/주석 추가 등)
                    val page = document.getPage(0)

                    var acroForm = document.documentCatalog.acroForm
                    if (acroForm == null) {
                        acroForm = PDAcroForm(document)
                        document.documentCatalog.acroForm = acroForm
                    }

                    // 버튼 생성
                    val button = PDPushButton(acroForm).apply {
                        partialName = "myButton" // 버튼 이름
                        alternateFieldName = "Click Me!" // 버튼 라벨
                    }

                    // 버튼을 페이지에 추가
                    val widget = PDAnnotationWidget()
                    widget.page = page
                    widget.rectangle = PDRectangle(100f, 1000f, 200f, 100f) // (x, y, width, height)
                    button.widgets.add(widget)
                    page.annotations.add(widget)

                    // AcroForm에 버튼 등록
                    acroForm.fields.add(button)

                    PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true).use { contentStream ->
                        // 사각형 좌표(x, y, width, height)
                        val x = 100f
                        val y = 600f
                        val width = 200f
                        val height = 100f

                        // 사각형 외곽선
                        contentStream.addRect(x, y, width, height)
                        contentStream.setLineWidth(2f)
                        contentStream.setStrokingColor(255, 0, 255) // 파란색 테두리
                        contentStream.stroke()

                        // 사각형 내부 채우기
                        contentStream.addRect(x, y+height, width, height)
                        contentStream.setNonStrokingColor(200, 255, 255) // 연한 파란색 배경
                        contentStream.fill()


                        contentStream.moveTo(400f, 800f)
                        contentStream.lineTo(300f, 800f)
                        //contentStream.setLineWidth(2f)
                        //contentStream.setStrokingColor(255, 0, 255) // 파란색 테두리
                        contentStream.stroke()


                        // 안에 텍스트 넣기
//                        contentStream.beginText()
//                        contentStream.newLineAtOffset(x + 10, y + height - 30)
////                        val fontStream = applicationContext.assets.open("fonts/NotoSansKR-Regular.ttf")
////                        val fonts = PDType0Font.load(document, fontStream, true)
////                        contentStream.setFont(fonts, 14f)
//                        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14f)
//                        contentStream.showText("test")
//                        contentStream.endText()


                        contentStream.close()
                    }
                    document.save(file)
                    document.close()
                }
            }
            // 갱신: Viewer 재초기화 (또는 partial reload)
           // initViewerWithLocalFile(file)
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

    private fun changeTemplateFromControllerEvent(ctrlLog: CtrlLog){
        val template = TemplateManager.require()
        var pageTpl: PageTpl? = null

        for(tpt in template.pages) {
            if (tpt.page == ctrlLog.doc.pageNo+1) {
                pageTpl = tpt
                break
            }
        }

        if (pageTpl == null) return

        var field:Field? = null

        for(fi in pageTpl.components){
            if(fi.id == ctrlLog.ctrl.id){
                field = fi
                break
            }
        }
        if (field == null) return
        field.value = ctrlLog.value
    }
}