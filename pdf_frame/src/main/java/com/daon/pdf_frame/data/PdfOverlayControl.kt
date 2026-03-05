package com.daon.pdf_frame.data

import android.view.View

data class PdfOverlayControl (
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
    satisfactionbox,
    searchResultBox,
    editableTextBox,
    editableCameraBox,
    editableAuditorBox,
    buttonOXTN
}
