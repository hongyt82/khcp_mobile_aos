package com.procedure.mobile.fragment

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import com.procedure.mobile.data.SearchLineInfo
import com.procedure.mobile.data.PageTextInfo
import com.procedure.mobile.data.PdfTextExtractor
import com.procedure.mobile.data.TemplateManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File
import kotlin.text.replace

class PdfViewerViewModel : ViewModel() {
    lateinit var context: Context

    var pdfFile: File? = null
    var pdfPassword: String? = null
    var controlsJsonPath: String? = null
    var constraintsJsonPath: String? = null
    var templateManager: TemplateManager = TemplateManager()
    var listPdfCharInfo: List<PageTextInfo>? = null
    var listPdfLineInfo: List<SearchLineInfo>? = null
    val listSearchResult: MutableList<SearchLineInfo> = mutableListOf()
    var showSearchResultCount: Int = 0

    private val viewModelJob = SupervisorJob()
    private val viewModelScope = CoroutineScope(Dispatchers.Main + viewModelJob)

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

    fun extractTextPdfFile(){
        val pdfTextExtractor = PdfTextExtractor(context)
        if (pdfFile != null) {
            //listPdfCharInfo = pdfTextExtractor.extractAllPages(pdfFile!!)
            listPdfLineInfo = pdfTextExtractor.extractLinesAndChars(pdfFile!!)

//            for (line in listPdfLineInfo!!) {
//                Log.d("WORD", "page: ${line.page}, word: ${line.lineText.replace(Regex("[\\s\\p{Cntrl}]+"), "")}")
//            }
        }
    }

    fun doSearchLine(searchText:String) {
        listSearchResult.clear()
        if (listPdfLineInfo == null || searchText.isEmpty() || searchText == " ") return

        for (line in listPdfLineInfo!!) {
            val lineText = line.lineText.replace(Regex("[\\s\\p{Cntrl}]+"), "")
            if (lineText.contains(searchText.replace(Regex("[\\s\\p{Cntrl}]+"), ""))) {
                listSearchResult.add(line)
            }
        }

        for (line in listSearchResult) {
            Log.d("WORD", "page: ${line.page}, word: ${line.lineText}")
            Log.d("WORD", "page: ${line.page}, word: ${line.lineText.replace(Regex("[\\s\\p{Cntrl}]+"), "")}")
        }
    }

    fun previousSearchResult():Int{
        showSearchResultCount--
        if (showSearchResultCount < 0) {
            showSearchResultCount = 0
        }
        return showSearchResultCount
    }

    fun nextSearchResult():Int{
        showSearchResultCount++
        if (showSearchResultCount >= listSearchResult.size) {
            showSearchResultCount = listSearchResult.size - 1
        }
        return showSearchResultCount
    }
}