package com.procedure.mobile.common;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View
import com.procedure.mobile.R

import kotlin.jvm.JvmOverloads;

class DO_SearchResultBox @JvmOverloads constructor(
        context:Context,
        attrs:AttributeSet? = null
) : View(context, attrs) {
    init {
        setBackgroundResource(R.drawable.pdf_search_highlight_bg)
    }
}
