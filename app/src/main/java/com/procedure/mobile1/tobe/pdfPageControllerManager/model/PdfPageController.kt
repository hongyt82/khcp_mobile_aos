package com.procedure.mobile1.tobe.pdfPageControllerManager.model

import android.view.View

data class PdfPageController (
    val pageNo:Int,
    val id:String,
    val type: ControllerType,
    val controller: View
)

enum class ControllerType {
    textbox,
    checkbox,
    circleSlash,
    calendar,
    signaturebox,
    satisfactionbox
}
