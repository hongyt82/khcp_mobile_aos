package com.procedure.mobile.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.procedure.mobile.R
import com.procedure.mobile.databinding.FragmentPdfViewerBinding
import com.procedure.mobile.data.ConstraintsManager
import com.procedure.mobile.data.TemplateManager
import com.procedure.mobile.data.ConstraintsForTemplate
import com.procedure.mobile.data.Template
import java.io.File
import java.io.FileOutputStream

class PdfViewerFragment : Fragment() {
    private lateinit var binding : FragmentPdfViewerBinding
    private lateinit var model: PdfViewerViewModel

    private val TAG: String = "PdfViewerFragment"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        model = ViewModelProvider(this).get(PdfViewerViewModel::class.java)
        model.context = this.requireContext()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_pdf_viewer, container, false)
        binding.viewModel = model
        binding.lifecycleOwner = viewLifecycleOwner

        return binding.root
    }

    fun loadPdfFile(pdfFilePath:String, pdfPassword:String?=null, controlsJsonPath:String?=null, constraintsJsonPath:String?=null){
        copyPdfFromAssetsToCache(pdfFilePath)?.let { pdfFile ->
            model.loadPdfFileFromAssets(pdfFile, pdfPassword, controlsJsonPath, constraintsJsonPath)
            model.pdfFile?.let {
                binding.pdfRenderView.initWithFile(it)
            }
        }

        model.controlsJsonPath?.let {
            loadAndValidateTemplate(it).also {
                Toast.makeText(requireContext(), "Template OK (${it.pages.size} pages)", Toast.LENGTH_SHORT)
                    .show()
                binding.pdfRenderView.setTemplate(it)
            }
        }

        model.constraintsJsonPath?.let {
            loadAndValidateConstraints(it).also {
                Toast.makeText(requireContext(),"Constraints OK (${it.pages.size} pages)", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    // onCreate 내부: 로드 + 검증 + 상세 로그
    private fun loadAndValidateTemplate(assetName: String): Template {
        fun check(cond: Boolean, okMsg: String, errMsg: String) {
            if (cond) {
                Log.d(TAG, "OK  | $okMsg")
            } else {
                Log.e(TAG, "FAIL| $errMsg")
                throw IllegalArgumentException(errMsg)
            }
        }

        val json = resources.getAssets().open(assetName).bufferedReader().use { it.readText() }
        Log.i(TAG, "Reading '$assetName' (${json.length} bytes)")

        // 실제 싱글턴 매니져 설정
        val template = model.templateManager.loadFromJson(json)
        Log.i(TAG, "Template :  '$template")

        // 메타 검증
        check(
            template.pages.size >= 3,
            "pages >= 3 (${template.pages.size})",
            "Template must have at least 3 pages (found ${template.pages.size})."
        )

        // 페이지/필드 검증
        template.pages.forEach { p ->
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

        Log.i(TAG, "Template OK: ${template.pages.size} pages")
        return template
    }

    private fun loadAndValidateConstraints(assetName: String): ConstraintsForTemplate {
        fun check(cond: Boolean, okMsg: String, errMsg: String) {
            if (cond) {
                Log.d(TAG, "OK  | $okMsg")
            } else {
                Log.e(TAG, "FAIL| $errMsg")
                throw IllegalArgumentException(errMsg)
            }
        }

        val json = resources.getAssets().open(assetName).bufferedReader().use { it.readText() }
        Log.i(TAG, "Reading '$assetName' (${json.length} bytes)")
        // 현재 객체는 확인용 으로만
        val tpl = Gson().fromJson(json, ConstraintsForTemplate::class.java)
        // 실제 싱글턴 매니져 설정
        val constraintsForTemplate = ConstraintsManager.loadFromJson(json)
        Log.i(TAG, "constraints :  '$constraintsForTemplate")
        return tpl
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