package com.procedure.mobile.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.procedure.mobile.R
import com.procedure.mobile.databinding.FragmentPdfViewerBinding

class PdfViewerFragment : Fragment() {
    private lateinit var binding : FragmentPdfViewerBinding
    private lateinit var model: PdfViewerViewModel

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
}