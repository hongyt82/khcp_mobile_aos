package com.procedure.mobile.activity

import android.content.res.Configuration
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.procedure.mobile.R
import com.procedure.mobile.databinding.ActivityMainBinding
import com.procedure.mobile.fragment.PdfViewerFragment
import com.procedure.mobile.network.SendQueueManager

class MainActivity : AppCompatActivity(){
    private lateinit var binding : ActivityMainBinding
    private lateinit var model: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        model = ViewModelProvider(this).get(MainViewModel::class.java)
        binding.viewModel = model
        binding.lifecycleOwner = this

        SendQueueManager.getInstance(this)

        loadDocument()
    }

    fun loadDocument(){
        val pdfViewerFragment = supportFragmentManager.findFragmentById(R.id.pdfViewerFragment) as PdfViewerFragment

        pdfViewerFragment.viewLifecycleOwnerLiveData.observe(this) { viewLifecycleOwner ->
            if (viewLifecycleOwner != null) {
                pdfViewerFragment.loadPdfFile(model.pdfPath,
                    model.pdfPassword,
                    model.controlsJsonPath,
                    model.constraintsJsonPath)
            }
        }
    }
}