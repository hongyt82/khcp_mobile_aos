package com.procedure.mobile.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.procedure.mobile.interface_class.OnReloadInterface
import com.procedure.mobile.interface_class.PeriodListItemListener
import com.procedure.mobile.R
import com.procedure.mobile.adapter.PeriodListItemAdapter
import com.procedure.mobile.data.DocItem
import com.procedure.mobile.data.DocItemData
import com.procedure.mobile.data.parseJsonDocList
import com.procedure.mobile.disconnectMode
import com.procedure.mobile.fragment.PeriodViewerFragment
import com.procedure.mobile.fragment.PjbViewerFragment
import com.procedure.mobile.interface_class.SizableGridView
import com.procedure.mobile.network.createRetrofitService
import com.procedure.mobile.showMessageDialog
import kotlinx.coroutines.launch

class PeriodListCompleteFragment : Fragment(), PeriodListItemListener, OnReloadInterface,
    SizableGridView {
    private var items = listOf<DocItem>()
    private var parentTag: String? = null
    private var isLeft: Boolean? = null

    companion object {
        fun newInstance(tag: String): PeriodListCompleteFragment {
            val fragment = PeriodListCompleteFragment()
            val args = Bundle()
            args.putString("tag", tag)
            args.putBoolean("isLeft", false)
            fragment.arguments = args
            return fragment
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

//        (activity as? MasterActivity)?.replaceFragment(
//            isLeft!!,
//            fragment,
//            parentTag ?: ""
//        )
    }

    override fun onTestButtonClick(item: DocItem, data: DocItemData) {
        val fragment = PeriodViewerFragment()
        fragment.arguments = Bundle().apply {
            putBoolean("isLeft", isLeft!!)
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
        }

//        (activity as? MasterActivity)?.replaceFragment(
//            isLeft!!,
//            fragment,
//            parentTag ?: ""
//        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        parentTag = arguments?.getString("tag")
        isLeft = arguments?.getBoolean("isLeft") ?: true

        return inflater.inflate(R.layout.fragment_list_period, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        getData()
    }

    fun getData() {
        if (disconnectMode) {
            lifecycleScope.launch {
                val xmlData =
                    "{\"examList\":[{\"ATCT_CFY\":\"\",\"ATCT_NM\":\"\",\"ATWT_FNM\":\"\",\"ATWT_ID\":\"\",\"ATWT_PPL_CNT\":0,\"ATWT_RQST_YN\":\"N\",\"CHCK_DT\":\"2024-07-03 ~ 2024-07-03\",\"CHCK_END_DT\":\"20240703\",\"CHCK_STRT_DT\":\"20240703\",\"CHKPR_FNM\":\"이상현\",\"CHKPR_ID\":\"12290489\",\"CNMR_FNM\":\"이현덕\",\"CNMR_ID\":\"12194471\",\"DOC_PART_NO\":\"000\",\"DOC_TYP\":\"KP0\",\"FM_RG_DT\":\"2024-07-04\",\"FNAME1\":\"GE_MP_FRM_M/20240702173631286_정기-3462_1.ozr\",\"FNAME2\":\"GE_MP_FRM_M/20240702173631489_정기-3462_2.ozr\",\"FNAME3\":\"GE_MP_FRM_M/20240702173631693_정기-3462_3.ozr\",\"FNAME4\":\"GE_MP_FRM_M/20240702173631927_정기-3462_4.ozr\",\"FNAME5\":\"\",\"FRM_UNQ_KY_VAL\":15,\"JOB_FNAME1\":\"GE_MP_JOB_S/20240703160508712_20240703160508_077.ozd\",\"OZD_FNAME1\":\"GE_MP_CHECK_S/20240704113841566_20240704113839_643.ozd\",\"PRCDOC_CFY\":\"P\",\"PRCDOC_NM\":\"1차기기냉각해수 펌프 및 안전관련 밸브 시험\",\"PRCDOC_NO\":\"정기-3462\",\"PRSTS_CFY\":\"C\",\"PRSTS_CFY_NM\":\"완료\",\"REGPR_ID\":\"11290825\",\"REGPR_NM\":\"이수희\",\"RG_DT\":\"2024-07-04 11:38:41.0\",\"TITL_NM\":\"테스트용(태블릿에 뜨나요?)\",\"TST_UNQ_KY_VAL\":150,\"UNQ_KY_VAL\":125,\"WRKOR_NO\":\"\"},{\"ATCT_CFY\":\"\",\"ATCT_NM\":\"\",\"ATWT_FNM\":\"이현덕\",\"ATWT_ID\":\"12194471\",\"ATWT_PPL_CNT\":0,\"ATWT_RQST_YN\":\"N\",\"CHCK_DT\":\"2024-07-03 ~ 2024-07-03\",\"CHCK_END_DT\":\"20240703\",\"CHCK_STRT_DT\":\"20240703\",\"CHKPR_FNM\":\"이상현\",\"CHKPR_ID\":\"12290489\",\"CNMR_FNM\":\"최승천\",\"CNMR_ID\":\"97114153\",\"DOC_PART_NO\":\"000\",\"DOC_TYP\":\"KP0\",\"FM_RG_DT\":\"2024-07-03\",\"FNAME1\":\"GE_MP_FRM_M/20240702173631286_정기-3462_1.ozr\",\"FNAME2\":\"GE_MP_FRM_M/20240702173631489_정기-3462_2.ozr\",\"FNAME3\":\"GE_MP_FRM_M/20240702173631693_정기-3462_3.ozr\",\"FNAME4\":\"GE_MP_FRM_M/20240702173631927_정기-3462_4.ozr\",\"FNAME5\":\"\",\"FRM_UNQ_KY_VAL\":15,\"JOB_FNAME1\":\"GE_MP_JOB_S/20240703151533642_20240703151532_398.ozd\",\"OZD_FNAME1\":\"GE_MP_CHECK_S/20240703153635382_20240703153634_311.ozd\",\"PRCDOC_CFY\":\"P\",\"PRCDOC_NM\":\"1차기기냉각해수 펌프 및 안전관련 밸브 시험\",\"PRCDOC_NO\":\"정기-3462\",\"PRSTS_CFY\":\"C\",\"PRSTS_CFY_NM\":\"완료\",\"REGPR_ID\":\"11193765\",\"REGPR_NM\":\"김남현\",\"RG_DT\":\"2024-07-03 15:36:34.0\",\"TITL_NM\":\"240704 테스트용 생성(이상현/최승천)\",\"TST_UNQ_KY_VAL\":147,\"UNQ_KY_VAL\":122,\"WRKOR_NO\":\"\"},{\"ATCT_CFY\":\"\",\"ATCT_NM\":\"\",\"ATWT_FNM\":\"\",\"ATWT_ID\":\"\",\"ATWT_PPL_CNT\":0,\"ATWT_RQST_YN\":\"N\",\"CHCK_DT\":\"2024-06-27 ~ 2024-06-27\",\"CHCK_END_DT\":\"20240627\",\"CHCK_STRT_DT\":\"20240627\",\"CHKPR_FNM\":\"0627_4\",\"CHKPR_ID\":\"\",\"CNMR_FNM\":\"\",\"CNMR_ID\":\"\",\"DOC_PART_NO\":\"000\",\"DOC_TYP\":\"KP0\",\"FM_RG_DT\":\"2024-07-02\",\"FNAME1\":\"GE_MP_FRM_M/20240510100843465_정기-3462_1.ozr\",\"FNAME2\":\"GE_MP_FRM_M/20240510100843794_정기-3462_2.ozr\",\"FNAME3\":\"GE_MP_FRM_M/20240510100843997_정기-3462_3.ozr\",\"FNAME4\":\"GE_MP_FRM_M/20240510100844200_정기-3462_4.ozr\",\"FNAME5\":\"\",\"FRM_UNQ_KY_VAL\":16,\"JOB_FNAME1\":\"\",\"OZD_FNAME1\":\"GE_MP_CHECK_S/20240702173846159_20240702173840_508.ozd\",\"PRCDOC_CFY\":\"P\",\"PRCDOC_NM\":\"1차기기냉각해수 펌프 및 안전관련 밸브 시험\",\"PRCDOC_NO\":\"정기-3462\",\"PRSTS_CFY\":\"C\",\"PRSTS_CFY_NM\":\"완료\",\"REGPR_ID\":\"17290908\",\"REGPR_NM\":\"조재은\",\"RG_DT\":\"2024-07-02 17:38:40.0\",\"TITL_NM\":\"0627_4\",\"TST_UNQ_KY_VAL\":101,\"UNQ_KY_VAL\":107,\"WRKOR_NO\":\"\"}]}"

                items =
                    parseJsonDocList(xmlData)

                val gridView: GridView = requireView().findViewById(R.id.gridView)
//                gridView.numColumns =
//                    if (isLeft == true) (activity as MasterActivity).leftGridColumns else (activity as MasterActivity).rightGridColumns

                val externalStorageVolumes = requireActivity().getExternalFilesDirs(null)
                val primaryExternalStorage = externalStorageVolumes[0]

                val adapter = PeriodListItemAdapter(
                    requireActivity(),
                    items,
                    this@PeriodListCompleteFragment,
                    primaryExternalStorage,
                    "시험결과"
                )

                gridView.adapter = adapter
            }
        } else {
            val service = createRetrofitService()

            lifecycleScope.launch {
                try {
                    val xmlData = service.getDocList("P", "C")

                    items =
                        parseJsonDocList(xmlData)

                    items =
                        items.filter { it.PRSTS_CFY == "C" }

                     val gson = Gson()
                     val json = gson.toJson(items)

                    val gridView: GridView = requireView().findViewById(R.id.gridView)
//                    gridView.numColumns =
//                        if (isLeft == true) (activity as MasterActivity).leftGridColumns else (activity as MasterActivity).rightGridColumns

                    val externalStorageVolumes = requireActivity().getExternalFilesDirs(null)
                    val primaryExternalStorage = externalStorageVolumes[0]

                    val adapter = PeriodListItemAdapter(
                        requireActivity(),
                        items,
                        this@PeriodListCompleteFragment,
                        primaryExternalStorage,
                        "시험결과"
                    )

                    gridView.adapter = adapter

                    if(items.isEmpty()) {
                        val noList: TextView = requireView().findViewById(R.id.no_data)
                        noList.visibility = View.VISIBLE
                        gridView.visibility = View.GONE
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
    }
}
