// com/procedure/mobile/proto/util/RecyclerSync.kt

package com.procedure.mobile1.tobe.proto.util

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

// ViewGroup에 대한 확장 함수만 남깁니다.
fun ViewGroup.findInnerRecycler(): RecyclerView? {
    val q: ArrayDeque<View> = ArrayDeque()
    q.add(this)
    while (q.isNotEmpty()) {
        val v = q.removeFirst()
        if (v is RecyclerView) return v
        if (v is ViewGroup) {
            for (i in 0 until v.childCount) q.add(v.getChildAt(i))
        }
    }
    return null
}

/** 필요 시 스크롤 동기화 함수 */
fun syncScroll(pdfRV: RecyclerView, overlayRV: RecyclerView) {
    overlayRV.layoutManager = object : LinearLayoutManager(overlayRV.context) {
        override fun canScrollVertically(): Boolean = false
    }
    pdfRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            overlayRV.scrollBy(dx, dy)
        }
    })
}
