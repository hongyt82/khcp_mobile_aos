package com.procedure.mobile.list

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.procedure.mobile.DocItem
import com.procedure.mobile.MasterActivity
import com.procedure.mobile.event.OnReloadInterface
import com.procedure.mobile.PeriodListItemAdapter
import com.procedure.mobile.event.PeriodListItemListener
import com.procedure.mobile.R
import com.procedure.mobile.layout.SizableGridView
import com.procedure.mobile.createRetrofitService
import com.procedure.mobile.disconnectMode
import com.procedure.mobile.model.DocItemData
import com.procedure.mobile.parseJsonDocList
import com.procedure.mobile.showMessageDialog
import com.procedure.mobile.viewer.PeriodViewerFragment
import com.procedure.mobile.viewer.PjbViewerFragment
import kotlinx.coroutines.launch

class PeriodListFragment : Fragment(), PeriodListItemListener, OnReloadInterface, SizableGridView {
    private var items = listOf<DocItem>()
    private var parentTag: String? = null
    private var isLeft: Boolean? = null

    companion object {
        fun newInstance(isLeft: Boolean, tag: String): PeriodListFragment {
            val fragment = PeriodListFragment()
            val args = Bundle()
            args.putString("tag", tag)
            args.putBoolean("isLeft", isLeft)
            fragment.arguments = args
            return fragment
        }
    }

    override fun setGridViewColumns(columns: Int) {
        val gridView: GridView = requireView().findViewById(R.id.gridView)
        gridView.numColumns = columns
    }

    override fun reload() {
        if (isAdded) {
            requireActivity().runOnUiThread {
                getData()
                Toast.makeText(activity, "목록을 새로고침 하였습니다.", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(activity, "목록을 새로고침 할 수 없습니다.", Toast.LENGTH_SHORT).show()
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

        (activity as? MasterActivity)?.replaceFragment(
            isLeft!!,
            fragment,
            parentTag ?: ""
        )
    }

    override fun onTestButtonClick(item: DocItem, data: DocItemData) {
        if ((activity as? MasterActivity)?.isTstUnqKyValListContains(data.TST_UNQ_KY_VAL) != true) {
            (activity as? MasterActivity)?.addTstUnqKyValList(data.TST_UNQ_KY_VAL)
        }

        val fragment = PeriodViewerFragment()
        fragment.arguments = Bundle().apply {
            putBoolean("isLeft", isLeft!!)
            putBoolean("IS_INSERT", data.isFirst)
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
                    "{\"examList\":[{\"PRCDOC_NM\":\"1차기기냉각해수 펌프 및 안전관련 밸브 시험\",\"PRCDOC_RVSN_NO\":\"24\",\"PRSTS_CFY_NM\":\"수행\",\"CHKPR_ID\":\"12290489\",\"DOC_PART_NO\":\"000\",\"REGPR_NM\":\"이상현\",\"WRKOR_NO\":\"55555555\",\"PRCDOC_NO\":\"정기-3462\",\"UNQ_KY_VAL\":127,\"JOB_OZR\":\"GE_MP_ETCFRM_M/20240702174804005_표준운영-2035C_붙임8-2.ozr\",\"JOB_FNAME1\":\"GE_MP_JOB_S/20240704103026367_20240704103025_766.ozd\",\"OZD_FNAME1\":\"GE_MP_CHECK_S/20240709194415506_20240709194413_200.ozd\",\"CNMR_ID\":\"11193765\",\"FRM_UNQ_KY_VAL\":15,\"DOC_TYP\":\"KP0\",\"PRSTS_CFY\":\"F\",\"PRCDOC_CFY_NM\":\"정주기\",\"FNAME2\":\"GE_MP_FRM_M/20240702173631489_정기-3462_2.ozr\",\"FNAME1\":\"GE_MP_FRM_M/20240702173631286_정기-3462_1.ozr\",\"FNAME4\":\"GE_MP_FRM_M/20240702173631927_정기-3462_4.ozr\",\"FNAME3\":\"GE_MP_FRM_M/20240702173631693_정기-3462_3.ozr\",\"REGPR_ID\":\"12290489\",\"TST_UNQ_KY_VAL\":164,\"CHKPR_FNM\":\"이상현\",\"ATWT_RQST_YN\":\"N\",\"LISTNUM\":1,\"PRCDOC_CFY\":\"P\",\"CHCK_DT\":\"2024-07-04 ~ 2024-07-04\",\"MNTRG_YN\":\"N\",\"TITL_NM\":\"로직 테스트용 \",\"FM_RG_DT\":\"2024-07-09\",\"CHCK_STRT_DT\":\"20240704\",\"CHCK_END_DT\":\"20240704\",\"CNMR_FNM\":\"김남현\",\"RG_DT\":\"2024-07-09 19:44:14.0\"},{\"PRCDOC_NM\":\"1차기기냉각해수 펌프 및 안전관련 밸브 시험\",\"PRCDOC_RVSN_NO\":\"24\",\"PRSTS_CFY_NM\":\"허가\",\"CHKPR_ID\":\"M1D90005\",\"DOC_PART_NO\":\"000\",\"REGPR_NM\":\"이상우\",\"PRCDOC_NO\":\"정기-3462\",\"UNQ_KY_VAL\":130,\"JOB_OZR\":\"GE_MP_ETCFRM_M/20240702174804005_표준운영-2035C_붙임8-2.ozr\",\"JOB_FNAME1\":\"GE_MP_JOB_S/20240709143558190_20240709143521_704.ozd\",\"OZD_FNAME1\":\"GE_MP_CHECK_S/20240709142850402.ozd\",\"CNMR_ID\":\"12290489\",\"FRM_UNQ_KY_VAL\":15,\"DOC_TYP\":\"KP0\",\"PRSTS_CFY\":\"A\",\"PRCDOC_CFY_NM\":\"정주기\",\"FNAME2\":\"GE_MP_FRM_M/20240702173631489_정기-3462_2.ozr\",\"FNAME1\":\"GE_MP_FRM_M/20240702173631286_정기-3462_1.ozr\",\"FNAME4\":\"GE_MP_FRM_M/20240702173631927_정기-3462_4.ozr\",\"FNAME3\":\"GE_MP_FRM_M/20240702173631693_정기-3462_3.ozr\",\"REGPR_ID\":\"M1D90005\",\"TST_UNQ_KY_VAL\":175,\"CHKPR_FNM\":\"이상우\",\"ATWT_RQST_YN\":\"N\",\"LISTNUM\":2,\"PRCDOC_CFY\":\"P\",\"CHCK_DT\":\"2024-07-09 ~ 2024-07-09\",\"MNTRG_YN\":\"N\",\"TITL_NM\":\"0709정주기테스트\",\"FM_RG_DT\":\"2024-07-09\",\"CHCK_STRT_DT\":\"20240709\",\"CHCK_END_DT\":\"20240709\",\"CNMR_FNM\":\"이상현\",\"RG_DT\":\"2024-07-09 14:27:28.0\"},{\"PRCDOC_NM\":\"정지냉각 펌프 차단기 점검\",\"PRCDOC_RVSN_NO\":\"07\",\"PRSTS_CFY_NM\":\"허가\",\"CHKPR_ID\":\"12290489\",\"DOC_PART_NO\":\"000\",\"REGPR_NM\":\"이상현\",\"PRCDOC_NO\":\"정기-3441H\",\"UNQ_KY_VAL\":129,\"JOB_OZR\":\"GE_MP_ETCFRM_M/20240702174804005_표준운영-2035C_붙임8-2.ozr\",\"JOB_FNAME1\":\"GE_MP_JOB_S/20240709104207374_20240709104136_922.ozd\",\"OZD_FNAME1\":\"GE_MP_CHECK_S/20240709103705907.ozd\",\"CNMR_ID\":\"11193765\",\"FRM_UNQ_KY_VAL\":35,\"DOC_TYP\":\"KP0\",\"ATWT_ID\":\"20192640\",\"PRSTS_CFY\":\"A\",\"PRCDOC_CFY_NM\":\"정주기\",\"FNAME2\":\"GE_MP_FRM_M/20240602180301632_정기-3441D_2.ozr\",\"FNAME1\":\"GE_MP_FRM_M/20240602180301414_정기-3441D_1.ozr\",\"FNAME4\":\"GE_MP_FRM_M/20240602180302054_정기-3441D_4.ozr\",\"FNAME3\":\"GE_MP_FRM_M/20240602180301804_정기-3441D_3.ozr\",\"REGPR_ID\":\"12290489\",\"TST_UNQ_KY_VAL\":172,\"CHKPR_FNM\":\"이상현\",\"ATWT_RQST_YN\":\"Y\",\"LISTNUM\":3,\"PRCDOC_CFY\":\"P\",\"ATWT_FNM\":\"지진규\",\"CHCK_DT\":\"2024-07-09 ~ 2024-07-09\",\"MNTRG_YN\":\"N\",\"TITL_NM\":\"20240709 테스트용\",\"FM_RG_DT\":\"2024-07-09\",\"CHCK_STRT_DT\":\"20240709\",\"CHCK_END_DT\":\"20240709\",\"CNMR_FNM\":\"김남현\",\"RG_DT\":\"2024-07-09 10:35:59.0\"}]}"

                items =
                    parseJsonDocList(xmlData)
                items =
                    items.filter { it.PRSTS_CFY == "F" || it.PRSTS_CFY == "S" || it.PRSTS_CFY == "A" }

                val gridView: GridView = requireView().findViewById(R.id.gridView)
                gridView.numColumns =
                    if (isLeft == true) (activity as MasterActivity).leftGridColumns else (activity as MasterActivity).rightGridColumns

                val externalStorageVolumes = requireActivity().getExternalFilesDirs(null)
                val primaryExternalStorage = externalStorageVolumes[0]

                val adapter = PeriodListItemAdapter(
                    requireActivity(),
                    items,
                    this@PeriodListFragment,
                    primaryExternalStorage
                )

                gridView.adapter = adapter
            }
        } else {
            val service = createRetrofitService()

            lifecycleScope.launch {
                try {
                    var xmlData = service.getDocList("P", "F,S,A")

                    items =
                        parseJsonDocList(xmlData)

                    val gridView: GridView = requireView().findViewById(R.id.gridView)
                    gridView.numColumns =
                        if (isLeft == true) (activity as MasterActivity).leftGridColumns else (activity as MasterActivity).rightGridColumns

                    val externalStorageVolumes = requireActivity().getExternalFilesDirs(null)
                    val primaryExternalStorage = externalStorageVolumes[0]

                    val adapter = PeriodListItemAdapter(
                        requireActivity(),
                        items,
                        this@PeriodListFragment,
                        primaryExternalStorage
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
