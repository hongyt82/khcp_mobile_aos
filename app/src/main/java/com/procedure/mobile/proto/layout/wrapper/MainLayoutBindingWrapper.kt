package com.procedure.mobile.proto.layout.wrapper

import com.procedure.mobile.databinding.ActivityTestMainBinding
import com.procedure.mobile.proto.layout.main.PdfLayoutBindable

class MainLayoutBindingWrapper(private val binding: ActivityTestMainBinding) : PdfLayoutBindable {
    override val topView = binding.top
    override val pdfView = binding.pdfview
    override val controlBar = binding.controlButtonBar
}