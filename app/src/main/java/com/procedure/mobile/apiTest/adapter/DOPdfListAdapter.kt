package com.procedure.mobile.apiTest.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import androidx.lifecycle.MutableLiveData
import com.procedure.mobile.R
import com.procedure.mobile.apiTest.api.data.DOPdfInfo
import com.procedure.mobile.network.ExamItem

class DOPdfListAdapter(
    private val context: Context,
    private var items: List<ExamItem>,
    private val eventSelectedItem: MutableLiveData<ExamItem>
) : BaseAdapter() {

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): ExamItem = items[position]

    override fun getItemId(position: Int): Long = items[position].FRM_UNQ_KY_VAL?.toLong() ?: -1

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context)
                .inflate(R.layout.item_do_pdflist, parent, false)

            holder = ViewHolder(
                tvType = view.findViewById(R.id.tvType),
                tvDocName = view.findViewById(R.id.tvDocName),
                tvName = view.findViewById(R.id.tvName),
                tvCHKPR_FNM = view.findViewById(R.id.tvCHKPR_FNM),
                tvPRSTS_CFY_NM = view.findViewById(R.id.tvPRSTS_CFY_NM),
                tvCheckDT = view.findViewById(R.id.tvCheckDT)
            )
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val item = getItem(position)

        holder.tvType.text = item.PRCDOC_CFY_NM ?: "-"
        holder.tvDocName.text = item.PRCDOC_NO ?: "-"
        holder.tvName.text = item.PRCDOC_NM ?: "-"
        holder.tvCHKPR_FNM.text = item.CHKPR_FNM ?: "-"
        holder.tvPRSTS_CFY_NM.text = item.PRSTS_CFY_NM ?: "-"
        holder.tvCheckDT.text = item.CHCK_DT ?: "-"

        view.setOnClickListener {
            eventSelectedItem.postValue(item)
        }

        return view
    }

    fun updateData(newItems: List<ExamItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun formatFileSize(size: Long): String {
        return when {
            size < 1024 -> "${size}B"
            size < 1024 * 1024 -> "${size / 1024}KB"
            else -> String.format("%.1fMB", size / 1024f / 1024f)
        }
    }

    private data class ViewHolder(
        val tvType: TextView,
        val tvDocName: TextView,
        val tvName: TextView,
        val tvCHKPR_FNM: TextView,
        val tvPRSTS_CFY_NM: TextView,
        val tvCheckDT: TextView
    )
}
