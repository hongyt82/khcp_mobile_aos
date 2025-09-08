package com.procedure.mobile.proto.base

import android.os.Bundle
import androidx.viewbinding.ViewBinding
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.procedure.mobile.proto.layout.main.PdfLayoutBindable
import com.procedure.mobile.proto.pdf.helper.PdfLayoutAdjuster
import com.procedure.mobile.proto.pdf.viewmodel.PdfLayoutViewModel

abstract class BasePdfActivity <B :  ViewBinding> : AppCompatActivity()  {

    protected lateinit var binding: B

    protected lateinit var layoutViewModel: PdfLayoutViewModel

    abstract fun inflateBinding(): B

    abstract fun providePdfLayout(): PdfLayoutBindable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = inflateBinding()
        setContentView(binding.root)
        layoutViewModel = ViewModelProvider(this)[PdfLayoutViewModel::class.java]
        observeLayoutRatio()
    }

    /**
     * 기본 설정
     */
    private fun observeLayoutRatio() {
        layoutViewModel.pdfRatio.observe(this) { ratio ->
            PdfLayoutAdjuster.adjustMainLayoutForObserver(providePdfLayout(), ratio)
        }
    }
}