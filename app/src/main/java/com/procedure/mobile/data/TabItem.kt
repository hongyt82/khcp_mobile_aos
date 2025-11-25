package com.procedure.mobile.data

import com.procedure.mobile.fragment.PdfViewerFragment
import java.util.UUID

data class TabItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "탭",
    val fragment: PdfViewerFragment
)
