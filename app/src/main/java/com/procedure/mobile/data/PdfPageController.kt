package com.procedure.mobile.data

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
