package com.procedure.mobile.fragment

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.procedure.mobile.common.DO_EditableCameraBox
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
    var templateManager: TemplateManager? = null
    var listPdfCharInfo: List<PageTextInfo>? = null
    var listPdfLineInfo: List<SearchLineInfo>? = null
    val listSearchResult: MutableList<SearchLineInfo> = mutableListOf()
    val isLoadingListPdfLineInfo: MutableLiveData<Boolean> = MutableLiveData(true)
    var curSearchResultNum: Int = 0
    val eventChangeEditPageMode: MutableLiveData<Boolean> = MutableLiveData(false)
    val eventRequestCameraOpen: MutableLiveData<DO_EditableCameraBox> = MutableLiveData()
    var tempCameraBox:DO_EditableCameraBox? = null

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
            Log.w("WORD", "extractTextPdfFile() start()")
            listPdfLineInfo = pdfTextExtractor.extractLinesAndChars(pdfFile!!)
            Log.w("WORD", "extractTextPdfFile() listPdfLineInfo.size = ${listPdfLineInfo?.size}")
            Log.w("WORD", "extractTextPdfFile() end()")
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

//        for (line in listSearchResult) {
//            Log.d("WORD", "page: ${line.page}, word: ${line.lineText}")
//            Log.d("WORD", "page: ${line.page}, word: ${line.lineText.replace(Regex("[\\s\\p{Cntrl}]+"), "")}")
//        }
    }

    fun previousSearchResult():Int{
        curSearchResultNum--
        if (curSearchResultNum < 0) {
            curSearchResultNum = 0
        }
        return curSearchResultNum
    }

    fun nextSearchResult():Int{
        curSearchResultNum++
        if (curSearchResultNum >= listSearchResult.size) {
            curSearchResultNum = listSearchResult.size - 1
        }
        return curSearchResultNum
    }
}