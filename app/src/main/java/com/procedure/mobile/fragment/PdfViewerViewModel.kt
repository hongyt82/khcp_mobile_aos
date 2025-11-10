package com.procedure.mobile.fragment

import android.content.Context
import androidx.lifecycle.ViewModel
import com.procedure.mobile.common.pdfviewer.PdfRendererCore
import com.procedure.mobile.common.pdfviewer.PdfViewAdapter
import com.procedure.mobile.common.pdfviewer.util.CacheStrategy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PdfViewerViewModel : ViewModel() {
    lateinit var context: Context

    var pdfFile: File? = null
    var pdfPassword: String? = null
    var controlsJsonPath: String? = null
    var constraintsJsonPath: String? = null

    fun loadPdfFile(pdfFilePath:String, pdfPassword:String?=null, controlsJsonPath:String?=null, constraintsJsonPath:String?=null){
        this.pdfFile = File(pdfFilePath)
        this.pdfPassword = pdfPassword
        this.controlsJsonPath = controlsJsonPath
        this.constraintsJsonPath = constraintsJsonPath
    }

    fun loadPdfFileFromAssets(pdfFile: File, pdfPassword:String?=null, controlsJsonPath:String?=null, constraintsJsonPath:String?=null) {
        this.pdfFile = pdfFile
        this.pdfPassword = pdfPassword
        this.controlsJsonPath = controlsJsonPath
        this.constraintsJsonPath = constraintsJsonPath
    }
}