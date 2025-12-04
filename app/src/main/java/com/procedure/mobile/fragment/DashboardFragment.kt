package com.procedure.mobile.fragment

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.GridView
import android.widget.ListAdapter
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.procedure.mobile.interface_class.OnReloadInterface
import com.procedure.mobile.R
import com.procedure.mobile.adapter.BoardListItemAdapter
import com.procedure.mobile.data.BoardListItem
import com.procedure.mobile.data.DocItem
import com.procedure.mobile.data.DocItemData
import com.procedure.mobile.data.UserInfo
import com.procedure.mobile.data.parseBoardList
import com.procedure.mobile.databinding.FragmentDashboardBinding
import com.procedure.mobile.interface_class.SizableGridView
import com.procedure.mobile.network.createRetrofitService
import com.procedure.mobile.showMessageDialog
import kotlinx.coroutines.launch

class DashboardFragment : Fragment(), OnReloadInterface, SizableGridView {
    private lateinit var binding : FragmentDashboardBinding
    private lateinit var viewModel: DashboardViewModel

    private var items = listOf<DocItem>()
    private var boardItems = listOf<BoardListItem>()
    private var parentTag: String? = null
    private var isLeft: Boolean? = null

    companion object {
        fun newInstance(tag: String): DashboardFragment {
            val fragment = DashboardFragment()
            val args = Bundle()
            args.putString("tag", tag)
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

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this).get(DashboardViewModel::class.java)
        viewModel.context = this.requireContext()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        parentTag = arguments?.getString("tag")
        isLeft = arguments?.getBoolean("isLeft") ?: true

        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_dashboard, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        getDataNotice()
        getDataImprovement()

//        setGridViewColumns(
//            if (isLeft == true) (activity as MasterActivity).leftGridColumns else (activity as MasterActivity).rightGridColumns
//        )

        binding.btnAddImprovement.visibility = View.VISIBLE

        binding.btnAddImprovement.setOnClickListener {
            showAddImprovementDialog()
        }

        binding.btnSignManager.setOnClickListener {
            val fragment = SignViewerFragment.newInstance(isLeft!!, parentTag ?: "")

//            (activity as? MasterActivity)?.replaceFragment(
//                isLeft!!,
//                fragment,
//                parentTag ?: ""
//            )
        }

        return view
    }

    private fun showAddImprovementDialog(){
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