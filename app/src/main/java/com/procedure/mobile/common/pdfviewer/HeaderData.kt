package com.procedure.mobile.common.pdfviewer

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class HeaderData(val headers: Map<String, String> = emptyMap()) : Parcelable