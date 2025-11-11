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

        binding.menuBarView.bindViewModel(this, viewLifecycleOwner)

        return binding.root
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