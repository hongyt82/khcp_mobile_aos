package com.procedure.mobile.tobe.proto.overlay

import android.graphics.Rect
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.procedure.mobile.databinding.ItemOverlayPageBinding
import com.procedure.mobile.tobe.proto.interop.PdfInterOp

/**
 * 오버레이 RecyclerView 어댑터.
 * 각 아이템 높이를 뷰어의 페이지 높이에 맞추고, onLayout 후 페이지 rect를 interOp에 반영.
 */
class OverlayAdapter(
    private var pageHeights: MutableList<Int>,   // px
    private val interOp: PdfInterOp,
    private val onTouch: (pageIndex: Int, xPx: Float, yPx: Float) -> Unit
) : RecyclerView.Adapter<OverlayAdapter.VH>() {

    inner class VH(val bind: ItemOverlayPageBinding): RecyclerView.ViewHolder(bind.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemOverlayPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun getItemCount(): Int = pageHeights.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        // 페이지 높이를 동기화
        holder.bind.pageOverlay.layoutParams = holder.bind.pageOverlay.layoutParams.apply {
            height = pageHeights[position].coerceAtLeast(10)
        }

        holder.bind.pageOverlay.onPoint = { x, y ->
            onTouch(position, x, y)
        }

        // 아이템이 그려진 직후 화면 좌표를 interOp에 반영
        holder.itemView.post {
            val r = Rect()
            holder.itemView.getGlobalVisibleRect(r)
            val pr = Rect()
            holder.itemView.rootView.getGlobalVisibleRect(pr)
            r.offset(-pr.left, -pr.top)
            interOp.updateViewRect(position, r)
        }
    }

    /** 뷰어 측 재측정값을 반영 */
    fun updateHeights(heights: List<Int>) {
        pageHeights.clear()
        pageHeights.addAll(heights)
        notifyDataSetChanged()
    }
}
