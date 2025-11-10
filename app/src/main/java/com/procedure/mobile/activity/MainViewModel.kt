package com.procedure.mobile.activity

import androidx.lifecycle.ViewModel

class MainViewModel: ViewModel() {
    var pdfPath:String = "formatted_sample_document_analyzer_2025-09-22.pdf"
    var pdfPassword:String? = null
    var controlsJsonPath: String = "formatted_sample_document_analyzer_2025-10-27_overlays_1.json"
    var constraintsJsonPath: String = "formatted_sample_document_analyzer_2025-09-22_constraint.json"

}