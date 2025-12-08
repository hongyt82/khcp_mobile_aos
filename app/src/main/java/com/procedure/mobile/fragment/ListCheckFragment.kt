package com.procedure.mobile.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridView
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.procedure.mobile.data.CheckFormTypeItem
import com.procedure.mobile.data.DocItem
import com.procedure.mobile.adapter.DocListItemAdapter
import com.procedure.mobile.interface_class.OnReloadInterface
import com.procedure.mobile.R
import com.procedure.mobile.data.UserInfo
import com.procedure.mobile.data.parseJsonDocList
import com.procedure.mobile.dialog.NewCheckFormFragment
import com.procedure.mobile.fragment.ListOutcomeFragment
import com.procedure.mobile.interface_class.MasterButtonListener
import com.procedure.mobile.interface_class.SizableGridView
import com.procedure.mobile.network.baseUrl
import com.procedure.mobile.network.createRetrofitService
import com.procedure.mobile.saveFailed
import com.procedure.mobile.showMessageDialog
import kotlinx.coroutines.launch

class ListCheckFragment : Fragment(), OnReloadInterface, SizableGridView, MasterButtonListener {
    override var pendingColumns: Int? = null

    var activeCheckForm: CheckFormTypeItem? = null
    private var items = listOf<DocItem>()
    var parentTag: String? = null
    private var isLeft: Boolean? = null
    private var frmUnqKyVal: String? = null

    companion object {
        fun newInstance(
            tag: String,
            FRM_UNQ_KY_VAL: String,
            checkForm: CheckFormTypeItem
        ): ListCheckFragment {
            val fragment = ListCheckFragment()
            val args = Bundle()
            args.putString("tag", tag)
            args.putBoolean("isLeft", false)
            args.putString("FRM_UNQ_KY_VAL", FRM_UNQ_KY_VAL)
            fragment.arguments = args
            fragment.activeCheckForm = checkForm
            return fragment
        }
    }

    override fun onNewCheckHandler(isLeft: Boolean) {
        super.onNewCheckHandler(isLeft)

        if (isLeft != this.isLeft)
            return

        if (activeCheckForm == null) {
            Toast.makeText(requireContext(), "점검지 유형이 누락되었습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogFragment = NewCheckFormFragment()

        try {
            val bundle = Bundle()
            bundle.putString("FRM_UNQ_KY_VAL", activeCheckForm!!.FRM_UNQ_KY_VAL.toString())
            bundle.putString("PRCDOC_NO", activeCheckForm!!.PRCDOC_NO)
            bundle.putString("PRCDOC_NM", activeCheckForm!!.PRCDOC_NM)
            bundle.putString("DOC_TYP", activeCheckForm!!.DOC_TYP)
            bundle.putString("PRCDOC_RVSN_NO", activeCheckForm!!.PRCDOC_RVSN_NO)
            bundle.putString("ATCT_NM", activeCheckForm!!.ATCT_NM)

            dialogFragment.arguments = bundle

            dialogFragment.show(parentFragmentManager, "NewCheckFormDialog")
        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "데이터 직렬화를 실패하여 일일점검 화면을 호출할 수 없습니다.",
                Toast.LENGTH_SHORT
            ).show()
        }

        //(activity as? MasterActivity)?.hideLoading()

        parentFragmentManager.setFragmentResultListener(
            "NewCheckFormKey",
            this
        ) { key, bundle ->
            val FRM_UNQ_KY_VAL = bundle.getString("FRM_UNQ_KY_VAL")
            val PRCDOC_NO = bundle.getString("PRCDOC_NO")
            val PRCDOC_NM = bundle.getString("PRCDOC_NM")
            val DOC_TYP = bundle.getString("DOC_TYP")
            val PRCDOC_RVSN_NO = bundle.getString("PRCDOC_RVSN_NO")
            val ATCT_NM = bundle.getString("ATCT_NM")
            val RANGE_ST = bundle.getString("RANGE_ST")?.replace("-", "")
            val RANGE_ED = bundle.getString("RANGE_ED")?.replace("-", "")
            val CHECK_NM = bundle.getString("CHECK_NM")
            val CHECK_USER_ID = bundle.getString("CHECK_USER_ID")
            val CHECK_USER_NAME = bundle.getString("CHECK_USER_NAME")

            val service = createRetrofitService()

            lifecycleScope.launch {
                try {
                    val xmlData = service.createCheckForm(
                        FRM_UNQ_KY_VAL ?: "",
                        UserInfo.USER_ID ?: "",
                        UserInfo.USER_NAME ?: "",
                        RANGE_ST ?: "",
                        RANGE_ED ?: "",
                        CHECK_NM ?: "",
                        CHECK_USER_ID ?: "",
                        CHECK_USER_NAME ?: ""
                    )

                    val items = parseJsonDocList(xmlData)

                    if (items.size == 1) {
                        val item = items[0]

                        if (item.ATCT_CFY.trim() == "FRM_MNT") {
                            val fragment = ListOutcomeFragment()
                            fragment.arguments = Bundle().apply {
                                putString("tag", parentTag)
                                putBoolean("isLeft", isLeft!!)
                                putInt("TST_UNQ_KY_VAL", item.TST_UNQ_KY_VAL)
                                putInt("FRM_UNQ_KY_VAL", item.FRM_UNQ_KY_VAL)
                                putInt("UNQ_KY_VAL", item.UNQ_KY_VAL)
                                putString("ATCT_CFY", item.ATCT_CFY)
                                putInt("PRCDOC_UNQ_KY_VAL", activeCheckForm!!.PRCDOC_UNQ_KY_VAL)
                            }

//                            (activity as? MasterActivity)?.replaceFragment(
//                                isLeft!!,
//                                fragment,
//                                parentTag ?: ""
//                            )
                        } else {
                            showViewer(item)
                        }
                    } else {
                        Toast.makeText(
                            requireActivity(),
                            "예외 발생 ! 여러건의 점검지가 조회 되었습니다.",
                            Toast.LENGTH_SHORT
                        )
                            .show()
                    }
                } catch (e: Exception) {
                    showMessageDialog(
                        requireActivity(),
                        null,
                        saveFailed
                    )
                }
            }
        }
    }

    override fun setGridViewColumns(columns: Int) {
        val gridView: GridView = requireView().findViewById(R.id.gridView)
        gridView.numColumns = columns
    }

    override fun reload() {
        activity?.runOnUiThread {
            getData()
        }
    }

    fun getData() {
        val service = createRetrofitService()

        lifecycleScope.launch {
//            try {
//                var xmlData = service.getCheckFormList("M", frmUnqKyVal!!)
//                xmlData = xmlData.replace("허가", "수행")
//
//                items = parseJsonDocList(xmlData)
//
//                val gridView: GridView = requireView().findViewById(R.id.gridView)
//                gridView.numColumns =
//                    if (isLeft == true) (activity as MasterActivity).leftGridColumns else (activity as MasterActivity).rightGridColumns
//
//                val adapter = DocListItemAdapter(requireContext(), items)
//                gridView.adapter = adapter
//                gridView.setOnItemClickListener { _, _, position, _ ->
//                    if (items[position].ATCT_CFY == "FRM_MNT") {
//                        TabStatusManager.getElementByParentTag(parentTag ?: "")?.let { tabStatus ->
//                            TabStatusManager.setElement(
//                                parentTag ?: "",
//                                isLeft!!,
//                                tabStatus.tabPosition,
//                                tabStatus.formType,
//                                items[position].TST_UNQ_KY_VAL.toString()
//                            )
//                        }
//
//                        val fragment = ListOutcomeFragment()
//                        fragment.arguments = Bundle().apply {
//                            putString("tag", parentTag)
//                            putBoolean("isLeft", isLeft!!)
//                            putInt("TST_UNQ_KY_VAL", items[position].TST_UNQ_KY_VAL)
//                            putInt("FRM_UNQ_KY_VAL", items[position].FRM_UNQ_KY_VAL)
//                            putInt("UNQ_KY_VAL", items[position].UNQ_KY_VAL)
//                            putString("ATCT_CFY", items[position].ATCT_CFY)
//                            putInt("PRCDOC_UNQ_KY_VAL", activeCheckForm!!.PRCDOC_UNQ_KY_VAL)
//                        }
//
//                        (activity as? MasterActivity)?.replaceFragment(
//                            isLeft!!,
//                            fragment,
//                            parentTag ?: ""
//                        )
//                    } else {
//                        showViewer(items[position])
//                    }
//
//                    return@setOnItemClickListener
//                }
//
//                if (items.isEmpty()) {
//                    val noList: TextView = requireView().findViewById(R.id.no_data)
//                    noList.visibility = View.VISIBLE
//                    gridView.visibility = View.GONE
//                }
//
//                TabStatusManager.getElementByParentTag(parentTag ?: "")?.let { tabStatus ->
//                    if (tabStatus.outcomeUnqId != null) {
//                        val item =
//                            items.find { it.TST_UNQ_KY_VAL.toString() == tabStatus.outcomeUnqId.toString() }
//
//                        if (item == null) {
//                            return@launch
//                        }
//
//                        val fragment = ListOutcomeFragment()
//                        fragment.arguments = Bundle().apply {
//                            putString("tag", parentTag)
//                            putBoolean("isLeft", isLeft!!)
//                            putInt("TST_UNQ_KY_VAL", item.TST_UNQ_KY_VAL)
//                            putInt("FRM_UNQ_KY_VAL", item.FRM_UNQ_KY_VAL)
//                            putInt("UNQ_KY_VAL", item.UNQ_KY_VAL)
//                            putString("ATCT_CFY", item.ATCT_CFY)
//                            putInt("PRCDOC_UNQ_KY_VAL", activeCheckForm!!.PRCDOC_UNQ_KY_VAL)
//                        }
//
//                        (activity as? MasterActivity)?.replaceFragment(
//                            isLeft!!,
//                            fragment,
//                            parentTag ?: ""
//                        )
//
//                        return@launch
//                    }
//                }
//
//
//            } catch (e: Exception) {
//                showMessageDialog(
//                    requireActivity(),
//                    "오류",
//                    "데이터를 불러오는데 실패했습니다."
//                )
//            }
        }
    }

    fun showViewer(docItem: DocItem) {
        if (docItem.ATCT_CFY == "FME") {
            if (!docItem.OZD_FNAME1.isEmpty()) {
                var fileNames = listOfNotNull(
                    docItem.OZD_FNAME1
                )

                fileNames = fileNames.filter { it.isNotEmpty() }
                fileNames = fileNames.map { it.replace(".ozr", ".ozd") }
                fileNames = fileNames.map { baseUrl + "upload/" + it }

                val externalStorageVolumes =
                    requireActivity().getExternalFilesDirs(null)
                val primaryExternalStorage = externalStorageVolumes[0]

                var originFileNames = listOfNotNull(
                    docItem.FNAME1,
                    docItem.FNAME2,
                    docItem.FNAME3
                )

                originFileNames = originFileNames.filter { it.isNotEmpty() }
                originFileNames = originFileNames.map { it.replace(".ozr", ".ozd") }
                originFileNames = originFileNames.map { baseUrl + "ozd/" + it }

//                downloadFiles2(
//                    fileNames + originFileNames,
//                    (fileNames + originFileNames).map {
//                        "$primaryExternalStorage/${
//                            it.substringAfterLast(
//                                "/"
//                            )
//                        }"
//                    },
//                    (activity as? MasterActivity)
//                ) {
//                    val fragment = FmeViewerFragment()
//                    fragment.arguments = Bundle().apply {
//                        putBoolean("isLeft", isLeft!!)
//                        putInt("TST_UNQ_KY_VAL", docItem.TST_UNQ_KY_VAL)
//                        putString("atctCtfy", docItem.ATCT_CFY)
//                        putString("title", docItem.TITL_NM)
//                        putStringArrayList(
//                            "fileNames",
//                            fileNames.map { it.substringAfterLast("/") }
//                                .toMutableList() as ArrayList<String>
//                        )
//                        putStringArrayList(
//                            "fmeFileNames",
//                            originFileNames.map { it.substringAfterLast("/") }
//                                .toMutableList() as ArrayList<String>
//                        )
//                        putInt("originFileSize", -1)
//                        putInt("UNQ_KY_VAL", docItem.UNQ_KY_VAL)
//                        putString("PRSTS_CFY", docItem.PRSTS_CFY)
//                        putString("PRCDOC_NO", docItem.PRCDOC_NO)
//                        putString("DOC_TYP", docItem.DOC_TYP)
//                        putString("DOC_PART_NO", docItem.DOC_PART_NO)
//                    }
//
//                    (activity as? MasterActivity)?.replaceFragment(
//                        isLeft!!,
//                        fragment,
//                        parentTag ?: ""
//                    )
                }
            } else {
            var fileNames = listOfNotNull(
                docItem.FNAME1,
                docItem.FNAME2,
                docItem.FNAME3
            )

            fileNames = fileNames.filter { it.isNotEmpty() }
            fileNames = fileNames.map { it.replace(".ozr", ".ozd") }
            fileNames = fileNames.map { baseUrl + "ozd/" + it }

            val externalStorageVolumes =
                requireActivity().getExternalFilesDirs(null)
            val primaryExternalStorage = externalStorageVolumes[0]

//                downloadFiles2(
//                    fileNames,
//                    fileNames.map {
//                        "$primaryExternalStorage/${
//                            it.substringAfterLast(
//                                "/"
//                            )
//                        }"
//                    },
//                    (activity as? MasterActivity)
//                ) {
//
//                    val fragment = FmeViewerFragment()
//                    fragment.arguments = Bundle().apply {
//                        putBoolean("isLeft", isLeft!!)
//                        putInt("TST_UNQ_KY_VAL", docItem.TST_UNQ_KY_VAL)
//                        putString("atctCtfy", docItem.ATCT_CFY)
//                        putString("title", docItem.TITL_NM)
//                        putStringArrayList(
//                            "fileNames",
//                            fileNames.map { it.substringAfterLast("/") }
//                                .toMutableList() as ArrayList<String>
//                        )
//                        putStringArrayList(
//                            "fmeFileNames",
//                            fileNames.map { it.substringAfterLast("/") }
//                                .toMutableList() as ArrayList<String>
//                        )
//                        putInt("originFileSize", fileNames.size)
//                        putInt("UNQ_KY_VAL", docItem.UNQ_KY_VAL)
//                        putString("PRSTS_CFY", docItem.PRSTS_CFY)
//                        putString("PRCDOC_NO", docItem.PRCDOC_NO)
//                        putString("DOC_TYP", docItem.DOC_TYP)
//                        putString("DOC_PART_NO", docItem.DOC_PART_NO)
//                    }
//
//                    (activity as? MasterActivity)?.replaceFragment(
//                        isLeft!!,
//                        fragment,
//                        parentTag ?: ""
//                    )
//
                //}
           // }
//        } else {
//            var isFirst = true
//
//            var fileNames = listOfNotNull(
//                docItem.FNAME1,
//                docItem.FNAME2,
//                docItem.FNAME3,
//                docItem.FNAME4,
//                docItem.FNAME5
//            )
//
//            if (!docItem.OZD_FNAME1.isEmpty()) {
//                isFirst = false
//
//                fileNames = listOfNotNull(
//                    docItem.OZD_FNAME1
//                )
//
//                fileNames = fileNames.filter { it.isNotEmpty() }
//                fileNames = fileNames.map { it.replace(".ozr", ".ozd") }
//                fileNames = fileNames.map { baseUrl + "upload/" + it }
//            } else {
//                fileNames = fileNames.filter { it.isNotEmpty() }
//                fileNames = fileNames.map { it.replace(".ozr", ".ozd") }
//                fileNames = fileNames.map { baseUrl + "ozd/" + it }
//
//                if (docItem.PRCDOC_NO == "표준운영-9039") {
//                    fileNames = fileNames.dropLast(1)
//                }
//            }
//
//            var formFiles = listOfNotNull(
//                docItem.FNAME1,
//                docItem.FNAME2,
//                docItem.FNAME3,
//                docItem.FNAME4,
//                docItem.FNAME5,
//            )
//
//            formFiles = formFiles.filter { it.isNotEmpty() }
//            formFiles = formFiles.map { it.replace(".ozr", ".ozd") }
//            formFiles = formFiles.map { baseUrl + "ozd/" + it }
//
//            val externalStorageVolumes =
//                requireActivity().getExternalFilesDirs(null)
//            val primaryExternalStorage = externalStorageVolumes[0]

//            downloadFiles2(
//                fileNames + formFiles,
//                (fileNames + formFiles).map { "$primaryExternalStorage/${it.substringAfterLast("/")}" },
//                (activity as? MasterActivity)
//            ) {
//                var procedureFileList = fileNames.map { it.substringAfterLast("/") }
//                    .toMutableList() as ArrayList<String>
//
//                if (
//                    docItem.PRCDOC_NO == "안전보건-1313" || docItem.PRCDOC_NO == "안전보건-1315" || docItem.PRCDOC_NO == "안전보건-1304" || docItem.PRCDOC_NO == "안전보건-1102"
//                ) {
//                    if (procedureFileList.size > 1) {
//                        procedureFileList.subList(1, procedureFileList.size).clear()
//                    }
//                }
//
//                val fragment = CheckViewerFragment()
//
//                fragment.arguments = Bundle().apply {
//                    putString("tag", parentTag)
//                    putBoolean("isLeft", isLeft!!)
//                    putBoolean("isFirst", isFirst)
//                    putInt("TST_UNQ_KY_VAL", docItem.TST_UNQ_KY_VAL)
//                    putString("atctCtfy", docItem.ATCT_CFY)
//                    putString("title", docItem.PRCDOC_NM)
//                    putStringArrayList(
//                        "fileNames",
//                        procedureFileList
//                    )
//                    putStringArrayList(
//                        "formFiles",
//                        formFiles.map { it.substringAfterLast("/") }
//                            .toMutableList() as ArrayList<String>
//                    )
//                    putString("PRSTS_CFY", docItem.PRSTS_CFY)
//                    putString("PRCDOC_NO", docItem.PRCDOC_NO)
//                    putString("DOC_TYP", docItem.DOC_TYP)
//                    putString("DOC_PART_NO", docItem.DOC_PART_NO)
//                    putString("ATCT_NM", docItem.ATCT_NM)
//                }
//
//                (activity as? MasterActivity)?.replaceFragment(
//                    isLeft!!,
//                    fragment,
//                    parentTag ?: ""
//                )
//            }
        }

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
//        parentTag = arguments?.getString("tag")
//        isLeft = arguments?.getBoolean("isLeft") ?: true
//        frmUnqKyVal = arguments?.getString("FRM_UNQ_KY_VAL")

        return inflater.inflate(R.layout.fragment_list_check, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val step1: LinearLayout = view.findViewById(R.id.step1)
        step1.visibility = View.GONE

        val toggleButton: ImageButton = view.findViewById(R.id.toggleButton)
        toggleButton.visibility = View.GONE

        //getData()

        val txtCheckType: TextView = view.findViewById(R.id.txtCheckType)
        txtCheckType.setOnClickListener {
//            val currentFragment =
//                (activity as? MasterActivity)?.supportFragmentManager?.findFragmentByTag(parentTag)
//            val tag =
//                ((currentFragment as TabListFragment).activeFragment as ListCheckFragment).parentTag
//                    ?: ""
//
//            currentFragment.setFragment(ListCheckFormTypeFragment.newInstance(true, tag))
        }
    }
}


