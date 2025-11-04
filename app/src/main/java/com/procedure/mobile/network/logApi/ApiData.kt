package com.procedure.mobile.network.logApi

data class DocInfo(
    val id: String,
    val usingId: String,
    val pageNo: Int
)

data class CtrlInfo(
    val id: String,
    val type: String
)

data class CtrlLog(
    val doc: DocInfo,
    val ctrl: CtrlInfo,
    val user: String,
    val value: String
)