package com.procedure.mobile

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.procedure.mobile.databinding.ActivityTestPdfboxMainBinding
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

    private lateinit var binding: ActivityTestPdfboxMainBinding

    var root: File? = null

    var assetManager: AssetManager? = null

    var pageImage: Bitmap? = null

    var localPath = "pdfbox/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTestPdfboxMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.statusTextView
        setup()
        textExtractor()
    }

    /**
     * 설정 entry
     */
    override fun onStart() {
        super.onStart()
        setup()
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
//        tv = findViewById<View>(R.id.statusTextView) as TextView
//        textExtractor("")
        binding.buttonFillForm.setOnClickListener{
            fillForm()
        }
    }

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

    private fun textExtractor(){
        val doc = PDDocument.load(assetManager!!.open("${localPath}test_35_page.pdf"))
        val stripper = PDFTextStripper().apply {
            startPage = 1
            endPage = doc.numberOfPages
        }
        val text = stripper.getText(doc)
        doc.close()
        Log.d("PDF", text)
    }

    /**
     * Loads an existing PDF and renders it to a Bitmap
     */
    fun renderFile(v: View?) {
        // Render the page and save it to an image file
        try {
            // Load in an already created PDF
            val document = PDDocument.load(assetManager!!.open("${localPath}Created.pdf"))
            // Create a renderer for the document
            val renderer = PDFRenderer(document)
            // Render the image to an RGB Bitmap
            pageImage = renderer.renderImage(0, 1f, ImageType.RGB)

            // Save the render result to an image
            val path = root!!.absolutePath + "/render.jpg"
            val renderFile = File(path)
            val fileOut = FileOutputStream(renderFile)
            pageImage!!.compress(Bitmap.CompressFormat.JPEG, 100, fileOut)
            fileOut.close()
            // TextView 에 이미지 출력
            binding.statusTextView.text = "Successfully rendered image to $path"
            // Optional: display the render result on screen
            // displayRenderedImage()
        } catch (e: IOException) {
            Log.e("PdfBox-Android-Sample", "Exception thrown while rendering file", e)
        }
    }

    /**
     * Fills in a PDF form and saves the result
     */
    fun fillForm() {
        try {
            // Load the document and get the AcroForm
            val document = PDDocument.load(assetManager!!.open("${localPath}FormTest.pdf"))
            val docCatalog = document.documentCatalog
            val acroForm = docCatalog.acroForm

            // Fill the text field
            val field = acroForm.getField("TextField") as PDTextField
            field.value = "Filled Text Field"
            // Optional: don't allow this field to be edited
            field.isReadOnly = true

            val checkbox = acroForm.getField("Checkbox")
            (checkbox as PDCheckBox).check()

            val radio = acroForm.getField("Radio")
            (radio as PDRadioButton).value = "Second"

            val listbox = acroForm.getField("ListBox")
            val listValues: MutableList<Int> = ArrayList()
            listValues.add(1)
            listValues.add(2)
            (listbox as PDListBox).selectedOptionsIndex = listValues

            val dropdown = acroForm.getField("Dropdown")
            (dropdown as PDComboBox).setValue("Hello")

            val path = root!!.absolutePath + "/FilledForm.pdf"
            binding.buttonFillForm.setText("Saved filled form to $path")
            document.save(path)
            document.close()
        } catch (e: IOException) {
            Log.e("PdfBox-Android-Sample", "Exception thrown while filling form fields", e)
        }
    }
}