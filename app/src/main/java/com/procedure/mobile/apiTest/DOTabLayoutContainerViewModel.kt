package com.procedure.mobile.apiTest

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.procedure.mobile.fragment.PdfViewerFragment
import java.io.File

class DOTabLayoutContainerViewModel : ViewModel() {
    lateinit var pdfListFragment: DOPdfListFragment
    var pdfViewerFragment: PdfViewerFragment? = null

    val eventOpenDocument = MutableLiveData<DOOpenDocumentInfo>()
    val eventUploadedOverlayJson = MutableLiveData<Boolean>()
}