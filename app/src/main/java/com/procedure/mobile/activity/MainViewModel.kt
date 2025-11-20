package com.procedure.mobile.activity

import androidx.lifecycle.ViewModel

class MainViewModel: ViewModel() {
    var pdfPath:String = "origin_case.pdf"
    var pdfPassword:String? = null
    var controlsJsonPath: String? = null//"formatted_sample_document_analyzer_2025-10-27_overlays.json"
    var constraintsJsonPath: String? = null //"formatted_sample_document_analyzer_2025-09-22_constraint.json"

}