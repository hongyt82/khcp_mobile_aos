package com.procedure.mobile.fragment

import androidx.lifecycle.ViewModel

class TabLayoutContainerViewModel : ViewModel() {
    lateinit var tabListFragment: TabListFragment
    var pdfViewerFragment: PdfViewerFragment? = null
}