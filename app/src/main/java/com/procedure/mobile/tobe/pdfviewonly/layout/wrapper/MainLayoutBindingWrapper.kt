package com.procedure.mobile.tobe.pdfviewonly.layout.wrapper

import com.procedure.mobile.databinding.ActivityTestMainBinding
import com.procedure.mobile.tobe.pdfviewonly.layout.main.PdfLayoutBindable

class MainLayoutBindingWrapper(private val binding: ActivityTestMainBinding) : PdfLayoutBindable {
    override val topView = binding.top
    override val pdfView = binding.pdfview
    override val controlBar = binding.controlButtonBar
}