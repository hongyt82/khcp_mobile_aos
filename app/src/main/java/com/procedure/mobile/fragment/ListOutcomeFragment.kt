package com.procedure.mobile.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridView
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.google.zxing.integration.android.IntentIntegrator
import com.google.zxing.integration.android.IntentResult
import com.procedure.mobile.R
import com.procedure.mobile.adapter.OutcomeListItemAdapter
import com.procedure.mobile.data.OutcomeItem
import com.procedure.mobile.data.parseJsonOutcomeList
import com.procedure.mobile.interface_class.OnReloadInterface
import com.procedure.mobile.interface_class.SizableGridView
import com.procedure.mobile.network.baseUrl
import com.procedure.mobile.network.createRetrofitService
import com.procedure.mobile.showMessageDialog
import kotlinx.coroutines.launch

class ListOutcomeFragment : Fragment(), OnReloadInterface, SizableGridView {
    override var pendingColumns: Int? = null
    override var eventOpenDocument: MutableLiveData<Unit>? = null


    private var items = listOf<OutcomeItem>()

    var parentTag: String? = null
    private var isLeft: Boolean? = null
    private var FRM_UNQ_KY_VAL: Int? = null
    private var TST_UNQ_KY_VAL: Int? = null
    private var UNQ_KY_VAL: Int? = null
    private var ATCT_CFY: String? = null
    private var PRCDOC_UNQ_KY_VAL: Int? = null

    private lateinit var btnQrScan: ImageButton
    private lateinit var btnQrScanX: ImageButton

    private val activityResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val data = result.data

            val intentResult: IntentResult? =
                IntentIntegrator.parseActivityResult(result.resultCode, data)

            if (intentResult != null) {
                try {
                    if (intentResult.contents != null) {
                        val qrData = intentResult.contents

                        items = items.filter { it.UNQ_ID == qrData }

                        if (items.size == 1) {
                            showViewer(items[0])
                            return@registerForActivityResult
                        }

                        val gridView: GridView = requireView().findViewById(R.id.gridView)
//                        gridView.numColumns =
//                            if (isLeft == true) (activity as MasterActivity).leftGridColumns else (activity as MasterActivity).rightGridColumns

                        val adapter = OutcomeListItemAdapter(requireContext(), items)
                        gridView.adapter = adapter
                        gridView.setOnItemClickListener { _, _, position, _ ->
                            showViewer(items[position])

                            return@setOnItemClickListener
                        }

                        if (items.isEmpty()) {
                            val noList: TextView = requireView().findViewById(R.id.no_data)
                            noList.visibility = View.VISIBLE
                            gridView.visibility = View.GONE
                        }

                        btnQrScan.visibility = View.GONE
                        btnQrScanX.visibility = View.VISIBLE
                    } else {
                        Toast.makeText(requireActivity(), "인식된 QR 코드가 없습니다.", Toast.LENGTH_SHORT)
                            .show()
                    }
                } catch (e: Exception) {
                    showMessageDialog(
                        requireContext(),
                        "QR 코드 인식 오류",
                        "시스템 관리자에게 QR 코드 인식 오류를 문의하세요. 코드B : ${intentResult.contents}"
                    )
                }
            } else {
                Toast.makeText(requireActivity(), "QR 코드 인식을 실패했습니다.", Toast.LENGTH_SHORT).show()
            }
        }

    override fun setGridViewColumns(columns: Int) {
        val gridView: GridView = requireView().findViewById(R.id.gridView)
        gridView.numColumns = columns
    }

    override fun reload() {
    }

    private fun getData() {
        val service = createRetrofitService()

        lifecycleScope.launch {
            try {
                val xmlData = service.getOutcomeListData(TST_UNQ_KY_VAL!!, FRM_UNQ_KY_VAL!!)

                items = parseJsonOutcomeList(xmlData)
                items = items.sortedByDescending { it.RG_DT }

                val gridView: GridView = requireView().findViewById(R.id.gridView)
//                gridView.numColumns =
//                    if (isLeft == true) (activity as MasterActivity).leftGridColumns else (activity as MasterActivity).rightGridColumns

                val adapter = OutcomeListItemAdapter(requireContext(), items)
                gridView.adapter = adapter
                gridView.setOnItemClickListener { _, _, position, _ ->
                    showViewer(items[position])

                    return@setOnItemClickListener
                }

                val noList: TextView = requireView().findViewById(R.id.no_data)

                if (items.isEmpty()) {
                    noList.visibility = View.VISIBLE
                    gridView.visibility = View.GONE
                } else {
                    noList.visibility = View.GONE
                    gridView.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                showMessageDialog(
                    requireActivity(),
                    "오류",
                    "데이터를 불러오는데 실패했습니다."
                )
            }
        }
    }

    private fun showViewer(outcomeItem: OutcomeItem) {
        var isFirst = true

        var files = listOfNotNull(
            outcomeItem.FNAME1,
        )

        if (outcomeItem.OZD_FNAME1.isNotEmpty()) {
            isFirst = false

            files = listOfNotNull(
                outcomeItem.OZD_FNAME1
            )
            files = files.filter { it.isNotEmpty() }
            files = files.map { it.replace(".ozr", ".ozd") }
            files = files.map { baseUrl + "upload/" + it }
        } else {
            files = files.filter { it.isNotEmpty() }
            files = files.map { it.replace(".ozr", ".ozd") }
            files = files.map { baseUrl + "ozd/" + it }
        }

        val externalStorageVolumes =
            requireActivity().getExternalFilesDirs(null)
        val primaryExternalStorage = externalStorageVolumes[0]

        var outcomeFiles = listOfNotNull(
            outcomeItem.FNAME1,
            outcomeItem.FNAME2,
        )

        outcomeFiles = outcomeFiles.filter { it.isNotEmpty() }
        outcomeFiles = outcomeFiles.map { it.replace(".ozr", ".ozd") }
        outcomeFiles = outcomeFiles.map { baseUrl + "ozd/" + it }

        val downloadFiles = files + outcomeFiles

//        downloadFiles2(
//            downloadFiles,
//            downloadFiles.map { "$primaryExternalStorage/${it.substringAfterLast("/")}" },
//            (activity as? MasterActivity)
//        ) {
//            val fragment = OutcomeViewerFragment()
//            fragment.arguments = Bundle().apply {
//                putString("tag", parentTag)
//                putString("title", outcomeItem.UNQ_ID)
//                putBoolean("isLeft", isLeft!!)
//
//                putInt("UNQ_KY_VAL", outcomeItem.UNQ_KY_VAL)
//                putInt("TST_UNQ_KY_VAL", outcomeItem.TST_UNQ_KY_VAL)
//                putInt("FRM_UNQ_KY_VAL", outcomeItem.FRM_UNQ_KY_VAL)
//                putString("UNQ_ID", outcomeItem.UNQ_ID)
//                putString("TH1_ITM_NM", outcomeItem.TH1_ITM_NM)
//                putString("CHCK_YN_NM", outcomeItem.CHCK_YN_NM)
//                putString("RMK_NM", outcomeItem.RMK_NM)
//                putString("ATCT_CFY", ATCT_CFY)
//                putBoolean("IS_INSERT", isFirst)
//
//                putInt("PRCDOC_UNQ_KY_VAL", PRCDOC_UNQ_KY_VAL!!)
//
//                putStringArrayList(
//                    "OZ_FILES",
//                    files.map { it.substringAfterLast("/") }
//                        .toMutableList() as ArrayList<String>
//                )
//
//                var outcome1File = outcomeItem.FNAME1
//                outcome1File = outcome1File!!.replace(".ozr", ".ozd")
//
//                if (outcome1File.contains("/")) {
//                    outcome1File = outcome1File.substringAfterLast("/")
//                }
//
//                putString("OUTCOME1_FILE", outcome1File)
//
//                var outcome2File = outcomeItem.FNAME2
//                outcome2File = outcome2File!!.replace(".ozr", ".ozd")
//
//                if (outcome2File.contains("/")) {
//                    outcome2File = outcome2File.substringAfterLast("/")
//                }
//
//                putString("OUTCOME2_FILE", outcome2File)
//            }
//
//            (activity as? MasterActivity)?.replaceFragment(
//                isLeft!!,
//                fragment,
//                parentTag ?: ""
//            )
//        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        parentTag = arguments?.getString("tag")
        isLeft = arguments?.getBoolean("isLeft") ?: true
        TST_UNQ_KY_VAL = arguments?.getInt("TST_UNQ_KY_VAL")
        FRM_UNQ_KY_VAL = arguments?.getInt("FRM_UNQ_KY_VAL")
        ATCT_CFY = arguments?.getString("ATCT_CFY")
        PRCDOC_UNQ_KY_VAL = arguments?.getInt("PRCDOC_UNQ_KY_VAL")

        return inflater.inflate(R.layout.fragment_list_outcome, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        getData()

        btnQrScan = view.findViewById(R.id.btnQrScan)
        btnQrScanX = view.findViewById(R.id.btnQrScanX)

        btnQrScan.setOnClickListener {
            val intentIntegrator = IntentIntegrator(requireActivity())

            intentIntegrator.setPrompt("QR코드 자동 인식 10초간 대기중")
            intentIntegrator.setOrientationLocked(false)
            intentIntegrator.setBeepEnabled(true)
            intentIntegrator.setTimeout(10000)
            activityResult.launch(intentIntegrator.createScanIntent())
        }

        btnQrScanX.setOnClickListener {
            getData()

            btnQrScan.visibility = View.VISIBLE
            btnQrScanX.visibility = View.GONE
        }
    }
}