package com.procedure.mobile.list

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.GridView
import android.widget.ListAdapter
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.procedure.mobile.BoardListItem
import com.procedure.mobile.DocItem
import com.procedure.mobile.MasterActivity
import com.procedure.mobile.event.OnReloadInterface
import com.procedure.mobile.event.PeriodListItemListener
import com.procedure.mobile.R
import com.procedure.mobile.layout.SizableGridView
import com.procedure.mobile.UserInfo
import com.procedure.mobile.createRetrofitService
import com.procedure.mobile.model.DocItemData
import com.procedure.mobile.parseBoardList
import com.procedure.mobile.showMessageDialog
import com.procedure.mobile.viewer.PeriodViewerFragment
import com.procedure.mobile.viewer.PjbViewerFragment
import com.procedure.mobile.viewer.SignViewerFragment
import kotlinx.coroutines.launch

class DashboardFragment : Fragment(), PeriodListItemListener, OnReloadInterface, SizableGridView {
    private var items = listOf<DocItem>()
    private var boardItems = listOf<BoardListItem>()
    private var parentTag: String? = null
    private var isLeft: Boolean? = null

    companion object {
        fun newInstance(isLeft: Boolean, tag: String): DashboardFragment {
            val fragment = DashboardFragment()
            val args = Bundle()
            args.putString("tag", tag)
            args.putBoolean("isLeft", isLeft)
            fragment.arguments = args
            return fragment
        }
    }

    override fun setGridViewColumns(columns: Int) {}

    fun updateGridViewHeight(gridView: GridView, columns: Int) {
        val listAdapter: ListAdapter = gridView.adapter ?: return
        var totalHeight = 0
        val items = listAdapter.count
        val rows = (items + columns - 1) / columns

        for (i in 0 until rows) {
            val listItem: View = listAdapter.getView(i * columns, null, gridView)
            listItem.measure(
                View.MeasureSpec.makeMeasureSpec(gridView.width, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.UNSPECIFIED
            )
            totalHeight += listItem.measuredHeight
        }

        val verticalSpacing = gridView.verticalSpacing
        totalHeight += verticalSpacing * (rows - 1)

        totalHeight += gridView.paddingTop + gridView.paddingBottom

        val params: ViewGroup.LayoutParams = gridView.layoutParams
        params.height = totalHeight
        gridView.layoutParams = params
        gridView.requestLayout()
    }

    override fun reload() {
    }

    override fun onPJBButtonClick(item: DocItem, data: DocItemData) {
        val fragment = PjbViewerFragment()

        fragment.arguments = Bundle().apply {
            putBoolean("isLeft", isLeft!!)
            putBoolean("readOnly", false)
            putInt("TST_UNQ_KY_VAL", data.TST_UNQ_KY_VAL)
            putString("atctCtfy", data.atctCtfy)
            putString("title", data.title)
            putStringArrayList(
                "procedureFileList",
                data.fileNames.toMutableList() as ArrayList<String>
            )
            putInt("originFileSize", data.originFileSize)
            putInt("FRM_UNQ_KY_VAL", item.FRM_UNQ_KY_VAL)
            putInt("UNQ_KY_VAL", item.UNQ_KY_VAL)
            putString("PRSTS_CFY", item.PRSTS_CFY)
        }

        (activity as? MasterActivity)?.replaceFragment(
            isLeft!!,
            fragment,
            parentTag ?: ""
        )
    }

    override fun onTestButtonClick(item: DocItem, data: DocItemData) {
        if ((activity as? MasterActivity)?.isTstUnqKyValListContains(data.TST_UNQ_KY_VAL) == true) {
            val builder = AlertDialog.Builder(requireActivity())
            builder.setTitle("알림")
            builder.setMessage("이미 열려있는 시험입니다. 읽기 전용으로 열까요?")
            builder.setPositiveButton("예") { dialog, _ ->
                dialog.dismiss()

                (activity as? MasterActivity)?.addTstUnqKyValList(data.TST_UNQ_KY_VAL)

                val fragment = PeriodViewerFragment()
                fragment.arguments = Bundle().apply {
                    putBoolean("isLeft", isLeft!!)
                    putBoolean("readOnly", true)
                    putInt("TST_UNQ_KY_VAL", data.TST_UNQ_KY_VAL)
                    putString("atctCtfy", data.atctCtfy)
                    putString("title", data.title)
                    putStringArrayList(
                        "procedureFileList",
                        data.fileNames.toMutableList() as ArrayList<String>
                    )
                    putInt("originFileSize", data.originFileSize)
                    putInt("FRM_UNQ_KY_VAL", item.FRM_UNQ_KY_VAL)
                    putString("PRSTS_CFY", item.PRSTS_CFY)
                    putString("PRCDOC_NO", item.PRCDOC_NO)
                    putString("DOC_TYP", item.DOC_TYP)
                    putString("DOC_PART_NO", item.DOC_PART_NO)
                    putString("CHKPR_ID", item.CHKPR_ID)
                    putString("CNMR_ID", item.CNMR_ID)
                    putString("ATWT_ID", item.ATWT_ID)
                }

                (activity as? MasterActivity)?.replaceFragment(
                    isLeft!!,
                    fragment,
                    parentTag ?: ""
                )
            }
            builder.setNegativeButton("아니오") { dialog, _ ->
                dialog.dismiss()
            }
            builder.show()

            return
        }

        (activity as? MasterActivity)?.addTstUnqKyValList(data.TST_UNQ_KY_VAL)

        val fragment = PeriodViewerFragment()
        fragment.arguments = Bundle().apply {
            putBoolean("isLeft", isLeft!!)
            putBoolean("readOnly", false)
            putInt("TST_UNQ_KY_VAL", data.TST_UNQ_KY_VAL)
            putString("atctCtfy", data.atctCtfy)
            putString("title", data.title)
            putStringArrayList(
                "procedureFileList",
                data.fileNames.toMutableList() as ArrayList<String>
            )
            putInt("originFileSize", data.originFileSize)
            putInt("FRM_UNQ_KY_VAL", item.FRM_UNQ_KY_VAL)
            putString("PRSTS_CFY", item.PRSTS_CFY)
            putString("PRCDOC_NO", item.PRCDOC_NO)
            putString("DOC_TYP", item.DOC_TYP)
            putString("DOC_PART_NO", item.DOC_PART_NO)
            putString("CHKPR_ID", item.CHKPR_ID)
            putString("CNMR_ID", item.CNMR_ID)
            putString("ATWT_ID", item.ATWT_ID)
        }

        (activity as? MasterActivity)?.replaceFragment(
            isLeft!!,
            fragment,
            parentTag ?: ""
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        parentTag = arguments?.getString("tag")
        isLeft = arguments?.getBoolean("isLeft") ?: true

        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        getDataNotice()
        getDataImprovement()

        setGridViewColumns(
            if (isLeft == true) (activity as MasterActivity).leftGridColumns else (activity as MasterActivity).rightGridColumns
        )

        val btnAddImprovement: MaterialButton = view.findViewById(R.id.btnAddImprovement)
        btnAddImprovement.visibility = View.VISIBLE

        btnAddImprovement.setOnClickListener {
            val dialogView =
                LayoutInflater.from(context).inflate(R.layout.dialog_improvement_add, null)

            val builder = AlertDialog.Builder(context)
            builder.setView(dialogView)
                .setTitle("고장신고 및 개선의견")
                .setPositiveButton("등록") { dialog, _ ->
                    val etTitle = dialogView.findViewById<EditText>(R.id.etTitle)
                    val etContent = dialogView.findViewById<EditText>(R.id.etContent)

                    val title = etTitle.text.toString()
                    val content = etContent.text.toString()

                    val service = createRetrofitService()

                    lifecycleScope.launch {
                        try {
                            val xmlData = service.addBoard("A", title, content)

                            getDataImprovement()

                            showMessageDialog(
                                requireActivity(),
                                "고장신고 및 개선의견",
                                "고장신고 및 개선의견이 등록 되었습니다."
                            )
                        } catch (e: Exception) {
                            showMessageDialog(
                                requireActivity(),
                                "오류",
                                "서버에 데이터를 전송하는데 실패했습니다."
                            )
                        }
                    }

                }
                .setNegativeButton("취소") { dialog, _ ->
                    dialog.cancel()
                }

            val alertDialog = builder.create()
            alertDialog.show()
        }

        val btnSignManager: MaterialButton = view.findViewById(R.id.btnSignManager)
        btnSignManager.setOnClickListener {
            val fragment = SignViewerFragment.newInstance(isLeft!!, parentTag ?: "")

            (activity as? MasterActivity)?.replaceFragment(
                isLeft!!,
                fragment,
                parentTag ?: ""
            )
        }
    }

    private fun getDataNotice() {
        val service = createRetrofitService()

        lifecycleScope.launch {
            try {
                val xmlData = service.getBoardList("C")

                val noticeItems =
                    parseBoardList(xmlData)

                if (noticeItems.isEmpty()) {
                    val noList: TextView = requireView().findViewById(R.id.no_notice)
                    noList.visibility = View.VISIBLE
                }
                val listNotice: RecyclerView =
                    requireView().findViewById(R.id.list_notice)
                listNotice.layoutManager = LinearLayoutManager(context)
                listNotice.adapter = BoardListItemAdapter(noticeItems) { item ->
                    val dialogView =
                        LayoutInflater.from(context).inflate(R.layout.dialog_improvement_view, null)

                    val tvTitle = dialogView.findViewById<TextView>(R.id.tvTitle)
                    val tvContent = dialogView.findViewById<TextView>(R.id.tvContent)

                    tvTitle.text = item.BLBR_TITL_NM
                    tvContent.text = item.BLBR_CTT

                    val builder = AlertDialog.Builder(context)
                    builder.setView(dialogView)
                        .setTitle("공지사항")
                        .setPositiveButton("닫기") { dialog, _ ->
                            dialog.dismiss()
                        }

                    val alertDialog = builder.create()
                    alertDialog.show()
                }


            } catch (e: Exception) {
                showMessageDialog(
                    requireActivity(),
                    "오류",
                    "서버에서 데이터를 불러오는데 실패했습니다."
                )
            }
        }
    }

    private fun getDataImprovement() {
        val service = createRetrofitService()

        lifecycleScope.launch {
            try {
                val xmlData = service.getBoardList("A")

                boardItems =
                    parseBoardList(xmlData)

                if (boardItems.isEmpty()) {
                    val noList: TextView = requireView().findViewById(R.id.no_improvement)
                    noList.visibility = View.VISIBLE
                }

                val listImprovement: RecyclerView =
                    requireView().findViewById(R.id.list_improvement)
                listImprovement.layoutManager = LinearLayoutManager(context)
                listImprovement.adapter = BoardListItemAdapter(boardItems) { item ->
                    val dialogView =
                        LayoutInflater.from(context).inflate(R.layout.dialog_improvement_view, null)

                    val tvTitle = dialogView.findViewById<TextView>(R.id.tvTitle)
                    val tvContent = dialogView.findViewById<TextView>(R.id.tvContent)

                    tvTitle.text = item.BLBR_TITL_NM
                    tvContent.text = item.BLBR_CTT

                    val builder = AlertDialog.Builder(context)
                    builder.setView(dialogView)
                        .setTitle("고장신고 및 개선의견")
                        .setPositiveButton("닫기") { dialog, _ ->
                            dialog.dismiss()
                        }

                    if (item.FIRST_INPPR_ID == UserInfo.USER_ID) {
                        builder.setNeutralButton("편집") { dialog, _ ->
                            dialog.dismiss()
                            modifyBoard(item)
                        }
                    }

                    val alertDialog = builder.create()
                    alertDialog.show()
                }
            } catch (e: Exception) {
                showMessageDialog(
                    requireActivity(),
                    "오류",
                    "서버에서 데이터를 불러오는데 실패했습니다."
                )
            }
        }
    }

    private fun modifyBoard(item: BoardListItem) {
        val dialogView =
            LayoutInflater.from(context).inflate(R.layout.dialog_improvement_add, null)

        val etTitle = dialogView.findViewById<TextView>(R.id.etTitle)
        val etContent = dialogView.findViewById<TextView>(R.id.etContent)

        etTitle.text = item.BLBR_TITL_NM
        etContent.text = item.BLBR_CTT

        val builder = AlertDialog.Builder(context)
        builder.setView(dialogView)
            .setTitle("고장신고 및 개선의견 (편집)")
            .setPositiveButton("저장") { dialog, _ ->
                dialog.dismiss()

                val title = etTitle.text.toString()
                val content = etContent.text.toString()

                val service = createRetrofitService()

                lifecycleScope.launch {
                    try {
                        val xmlData = service.updateBoard(
                            item.BLBR_UNQ_KY_VAL.toString(),
                            "A",
                            title,
                            content
                        )

                        getDataImprovement()

                        showMessageDialog(
                            requireActivity(),
                            "고장신고 및 개선의견",
                            "고장신고 및 개선의견이 저장 되었습니다."
                        )
                    } catch (e: Exception) {
                        showMessageDialog(
                            requireActivity(),
                            "오류",
                            "서버에 데이터를 전송하는데 실패했습니다."
                        )
                    }
                }
            }
            .setNegativeButton("닫기") { dialog, _ ->
                dialog.cancel()
            }

        val alertDialog = builder.create()
        alertDialog.show()
    }
}

class BoardListItemAdapter(
    private val items: List<BoardListItem>,
    private val onAccountSelected: (BoardListItem) -> Unit
) : RecyclerView.Adapter<BoardListItemAdapter.BoardListItemViewHolder>() {

    inner class BoardListItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(android.R.id.text1)

        init {
            itemView.setOnClickListener {
                onAccountSelected(items[adapterPosition])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoardListItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return BoardListItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: BoardListItemViewHolder, position: Int) {
        holder.title.text = items[position].BLBR_TITL_NM
    }

    override fun getItemCount(): Int = items.size
}
