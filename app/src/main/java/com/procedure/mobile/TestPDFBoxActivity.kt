package com.procedure.mobile

import android.content.Context
import android.content.res.AssetManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.text.font.Typeface
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.procedure.mobile.databinding.ActivityTestPdfboxMainBinding
import com.procedure.mobile.tobe.scanner.ExportUtils
import com.procedure.mobile.tobe.scanner.PDFInfoScanner
import com.procedure.mobile.tobe.scanner.ShareUtils
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDCheckBox
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDComboBox
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDListBox
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDRadioButton
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDTextField
import com.tom_roush.pdfbox.rendering.ImageType
import com.tom_roush.pdfbox.rendering.PDFRenderer
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException


/**
 * AndroidPDFBox 기능 전면 테스트 구간
 * PDFBox 는 렌더링 용으로는 사용하지 않고
 * 편집의 기능과 PDFDocument 내의 정보획득
 * AcroForm 객체를 이용하여 특정 노드 추출
 * 특정 노드 삽입
 * PDF 파일 내에 문단 내용 추출
 *
 * 각 CheckBox 와 RadioBox 일반 적인 속성 가져와 Action 설정
 *
 */
class TestPDFBoxActivity : AppCompatActivity() {

    private val TAG: String = "TestPDFBoxActivity"

    private lateinit var binding: ActivityTestPdfboxMainBinding

    var root: File? = null

    var assetManager: AssetManager? = null

    var pageImage: Bitmap? = null

    var localPath = "/pdfbox/"

    var textView: TextView? = null

    val ctx: Context = this

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTestPdfboxMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        textView = binding.statusTextView
        binding.buttonPdfAnalyzer.setOnClickListener {
            checkPDFInfo()
        }
    }

    /**
     * 설정 entry
     */
    override fun onStart() {
        super.onStart()
//        setup()
    }

    /**
     * Initializes variables used for convenience
     */
    private fun setup() {
        // Enable Android asset loading
        PDFBoxResourceLoader.init(applicationContext)
        // Find the root of the external storage.
        root = applicationContext.cacheDir
        assetManager = assets
        textView = binding.statusTextView
//        textExtractor("")
//        binding.buttonFillForm.setOnClickListener {
//            fillForm()
//        }
    }

    /**
     * PDFBox 의 전반 객체 정보를 알아 내기 위한 사항
     * TextView 에도 출력하지만 너무 내용이 길어서
     * 외부로 파일 생성해서 추출해서 바로 볼 수 있음
     * 생성 위치는 sdcard/Download/PdfScan/[생성파일명.json]
     * Device Explorer 에서 바로 뺄수 도 있지만
     * adb 명령어 로도 바로 빼는 거 가능 README 에 기재함
     */
    private fun checkPDFInfo() {
        textView!!.setTextIsSelectable(true)
        textView!!.movementMethod = ScrollingMovementMethod.getInstance()
        lifecycleScope.launch {
            // 1) IO 스레드에서 스캔 + 파일 저장
            val saved: File = withContext(Dispatchers.IO) {
                PDFInfoScanner.scanAssetToJsonFile(
                    context = this@TestPDFBoxActivity,
                    assetPath = "pdfbox/sample_document_analyzer.pdf",    // <-- 네 자산 경로
                    outFileName = "scan_sample.json",
                    password = null,
                    pretty = true
                )
            }
            // 2) 파일 즉시 읽어서 UI에 뿌리기 (메인 스레드)
            val text = withContext(Dispatchers.IO) { saved.readText(Charsets.UTF_8) }
            textView!!.text = text

            // (선택) 파일 경로도 하단에 덧붙여 확인
            textView!!.append("\n\n--- saved at ---\n${saved.absolutePath}")

            chooseSaveWay(saved, 1)
        }
        // 로그로 확인 근데 짤립니다. 짤리기 때문에
        // 각 파일로 생성 혹은 해당 파일 공유기능 만들어 놨습니다. chooseSaveWay
        // 상황에 맞게 사용 가능
        // checkPdfFromLogcat()
    }

    /**
     * option 1 은 해당 경로 sdcard/Download/PdfScan/[생성파일명.json]
     * 바로 파일로 생성한 것 본인이 바로 확인 하여 json 파일 빼낼수 있음
     * optiob 2 는 그냥 바로 파일 공유 가능한 기능 확인은 모두 끝냄
     */
    private fun chooseSaveWay(source: File, option: Int) {
        if (option == 1) {
            ExportUtils.copyToDownloads(ctx, source, "scan_${System.currentTimeMillis()}.json")
        } else {
            ShareUtils.shareFile(ctx, source)
        }
    }

    /**
     * PDF 분석 내용 로그캣 으로 확인
     * 로그로 확인 근데 짤립니다. 짤리기 때문에
     * 각 파일로 생성 혹은 해당 파일 공유기능 만들어 놨습니다. chooseSaveWay
     * 상황에 맞게 사용 가능
     */
    private fun checkPdfFromLogcat() {
        val res = PDFInfoScanner.scanAssetToJson(this, "pdfbox/sample_document_analyzer.pdf")
        LongLog.d("PdfScan", res)
    }

    /**
     * 로그캣 내용이 짤리는 것 대응
     */
    object LongLog {
        fun d(tag: String, msg: String, chunk: Int = 3000) {
            if (msg.length <= chunk) {
                Log.d(tag, msg)
            } else {
                var i = 0
                while (i < msg.length) {
                    Log.d(tag, msg.substring(i, minOf(i + chunk, msg.length)))
                    i += chunk
                }
            }
        }
    }


//    /**
//     * PDF 내에서 문단 Text 추출
//     */
//    private fun textExtractor() {
//        val doc = PDDocument.load(assetManager!!.open("${localPath}test_35_page.pdf"))
//        val stripper = PDFTextStripper().apply {
//            startPage = 1
//            endPage = doc.numberOfPages
//        }
//        val text = stripper.getText(doc)
//        doc.close()
//        Log.d("PDF", text)
//    }

//    /**
//     * Loads an existing PDF and renders it to a Bitmap
//     */
//    fun renderFile(v: View?) {
//        // Render the page and save it to an image file
//        try {
//            // Load in an already created PDF
//            val document = PDDocument.load(assetManager!!.open("${localPath}Created.pdf"))
//            // Create a renderer for the document
//            val renderer = PDFRenderer(document)
//            // Render the image to an RGB Bitmap
//            pageImage = renderer.renderImage(0, 1f, ImageType.RGB)
//
//            // Save the render result to an image
//            val path = root!!.absolutePath + "/render.jpg"
//            val renderFile = File(path)
//            val fileOut = FileOutputStream(renderFile)
//            pageImage!!.compress(Bitmap.CompressFormat.JPEG, 100, fileOut)
//            fileOut.close()
//            // TextView 에 이미지 출력
//            binding.statusTextView.text = "Successfully rendered image to $path"
//            // Optional: display the render result on screen
//            // displayRenderedImage()
//        } catch (e: IOException) {
//            Log.e("PdfBox-Android-Sample", "Exception thrown while rendering file", e)
//        }
//    }

//    /**
//     * Fills in a PDF form and saves the result
//     */
//    fun fillForm() {
//        try {
//            // Load the document and get the AcroForm
//            val document = PDDocument.load(assetManager!!.open("${localPath}FormTest.pdf"))
//            val docCatalog = document.documentCatalog
//            val acroForm = docCatalog.acroForm
//
//            // Fill the text field
//            val field = acroForm.getField("TextField") as PDTextField
//            field.value = "Filled Text Field"
//            // Optional: don't allow this field to be edited
//            field.isReadOnly = true
//
//            val checkbox = acroForm.getField("Checkbox")
//            (checkbox as PDCheckBox).check()
//
//            val radio = acroForm.getField("Radio")
//            (radio as PDRadioButton).value = "Second"
//
//            val listbox = acroForm.getField("ListBox")
//            val listValues: MutableList<Int> = ArrayList()
//            listValues.add(1)
//            listValues.add(2)
//            (listbox as PDListBox).selectedOptionsIndex = listValues
//
//            val dropdown = acroForm.getField("Dropdown")
//            (dropdown as PDComboBox).setValue("Hello")
//
//            val path = root!!.absolutePath + "/FilledForm.pdf"
//            binding.buttonFillForm.setText("Saved filled form to $path")
//            document.save(path)
//            document.close()
//        } catch (e: IOException) {
//            Log.e("PdfBox-Android-Sample", "Exception thrown while filling form fields", e)
//        }
//    }

    //    /**
//     * Asset 에 미리 만들어 놓은 PDF 샘플을 로드 한다. (렌더 부분)
//     */
//    private fun pdfLoadFromAsset() {
//        // 1) File
//        val docFromFile = PDDocument.load(File(filesDir, "${localPath}test_35_page.pdf"))
//
//        // 2) ByteArray
////        val bytes: ByteArray = /* ... */
////        val docFromBytes = PDDocument.load(bytes)
//    }

//    /**
//     * Server 로 부터 PDF 를 다운 로드 받아 출력 한다. (렌더 부분)
//     */
//    private fun pdfLoadFromServer(uri: Uri) {
//        // 3) Content Uri
//        contentResolver.openInputStream(uri)?.use { ins ->
//            val docFromUri = PDDocument.load(ins)
//            // ...
//        }
//    }

//    /**
//     * 암호화 PDF 열기 => 렌더 부분
//     * 예상으로는 현재의 암호화된 PDF 를 열기 위해서는
//     * 암호화된 상태 여부 , 암호화 풀기 위한 비번 정보
//     */
//    private fun openEncryptDocument(){
//        val password = "1234"
//        val encrypted = PDDocument.load(File(filesDir, "locked.pdf"), password)
//        encrypted.close()
//    }
}