package com.procedure.mobile.data

data class ControlInfo(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val pageNo: Int,
    val type: ControllerType,
    val isAttachment: Boolean = false)
