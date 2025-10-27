package com.procedure.mobile1.viewer

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.procedure.mobile1.MasterActivity
import com.procedure.mobile1.event.MasterButtonListener
import com.procedure.mobile1.R
import com.procedure.mobile1.SignItem
import com.procedure.mobile1.layout.TabStatusManager
import com.procedure.mobile1.UserInfo
import com.procedure.mobile1.baseUrl
import com.procedure.mobile1.createRetrofitService
import com.procedure.mobile1.downloadFiles2
import com.procedure.mobile1.getCallshimStr
import com.procedure.mobile1.isPhone
import com.procedure.mobile1.setFormCallShim
import com.procedure.mobile1.paramDefault
import com.procedure.mobile1.paramFont
import com.procedure.mobile1.parseSignList
import com.procedure.mobile1.saveComplete
import com.procedure.mobile1.saveFailed
import com.procedure.mobile1.showMessageDialog
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import oz.api.OZReportAPI
import oz.api.OZReportCommandListener
import oz.api.OZReportViewer

class SignViewerFragment : Fragment(), MasterButtonListener {
    private var parentTag: String? = null
    private var isLeft: Boolean = false

    private var topViewer: OZReportViewer? = null

    private var parent_layout: ViewGroup? = null
    private var listener: OZReportCommandListener? = null

    private var sign: SignItem? = null
    private var inputSignData: String = ""

    companion object {
        fun newInstance(isLeft: Boolean, tag: String): SignViewerFragment {
            val fragment = SignViewerFragment()
            val args = Bundle()
            args.putString("tag", tag)
            args.putBoolean("isLeft", isLeft)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()

        try {
            topViewer?.dispose()
            parent_layout?.removeAllViews()
        } catch (e: Exception) {}
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        parentTag = arguments?.getString("tag")
        isLeft = arguments?.getBoolean("isLeft") ?: false

        (activity as? MasterActivity)?.setMasterButtonListener(this)

        TabStatusManager.getElementByParentTag(parentTag ?: "")?.let { tabStatus ->
            TabStatusManager.setElement(
                parentTag ?: "",
                isLeft, null, tabStatus.formType
            )
        }

        return inflater.inflate(
            if (isPhone) R.layout.fragment_viewer_sign_phone else R.layout.fragment_viewer_sign,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        getData()
    }

    fun getData() {
        val service = createRetrofitService()

        lifecycleScope.launch {
            try {
                val xmlData = service.searchSign(UserInfo.PLANT!!, UserInfo.USER_ID!!)

                //Log.d("webservice", "searchSign(ppcd=${UserInfo.PLANT!!}, REGPR_ID=${UserInfo.USER_ID!!}), ${xmlData}")

                val items = parseSignList(xmlData)

                sign = items.firstOrNull()

                if (sign == null) {
                    showMessageDialog(
                        requireActivity(),
                        "오류",
                        "데이터를 불러오는데 실패했습니다."
                    )
                    return@launch
                }

                var fileNames = listOfNotNull(
                    sign?.OZR_SIGN ?: ""
                )

                fileNames = fileNames.filter { it.isNotEmpty() }
                fileNames = fileNames.map { it.replace(".ozr", ".ozd") }
                fileNames = fileNames.map { baseUrl + it }
                fileNames = fileNames.map { it.replace("//", "/") }

                val externalStorageVolumes =
                    requireActivity().getExternalFilesDirs(null)
                val primaryExternalStorage = externalStorageVolumes[0]

                downloadFiles2(
                    fileNames,
                    fileNames.map {
                        "$primaryExternalStorage/${
                            it.substringAfterLast(
                                "/"
                            )
                        }"
                    },
                    (activity as? MasterActivity)
                ) {
                    showDocument()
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

    override fun onSaveClickHandler(isLeft: Boolean) {
        super.onSaveClickHandler(isLeft)

        uploadSign()
    }

    private fun getFormDataById(formId: String?): String? {
        if (formId == null)
            return null

        val json = topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT") ?: return null

        val jsonArray = JSONArray(json)

        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            val inputObject = jsonObject.getJSONObject("Input")

            if (inputObject.has(formId)) {
                return inputObject.getString(formId)
            }
        }
        return null
    }

    private fun showDocument() {
        parent_layout =
            view?.findViewById<View>(R.id.ozLayout) as ViewGroup // 오즈 뷰를 표시할 부모 뷰를 넣으시면 됩니다

        parent_layout?.removeAllViews()

        listener = object : OZReportCommandListener() {
            override fun OZEFormInputEventCommand(s: String, s1: String, s2: String, s3: String) {
                super.OZEFormInputEventCommand(s, s1, s2, s3);

                if (s2 == "OnValueChanged" || s2 == "OnKillFocus") {
                    inputSignData = getFormDataById(s1) ?: ""
                }
            }
        } // 오즈 리포트에서 UserActionCommand와 같은 Command 발생시 처리할 내용을 overriding 하시면 됩니다.

        val externalStorageVolumes = ContextCompat.getExternalFilesDirs(requireContext(), null)
        val primaryExternalStorage = externalStorageVolumes[0]
        ///storage/emulated/0/Android/data/com.example.ozsampleproject/files
        //내컴퓨터에서 찾아가는 경로 - > 내 PC\Android\내부 공유 저장용량\Android\data\com.example.ozsampleproject\files

        var params = paramDefault
        params += paramFont

        val signOzr = sign!!.OZR_SIGN.substringAfterLast("/").replace(".ozr", ".ozd")

        params += "connection.reportname=$primaryExternalStorage/$signOzr\n"
        params += "connection.openfile=$primaryExternalStorage/$signOzr\n" //all_related_textbox.ozr
        params += "viewer.externaleventshim=" + getCallshimStr() + "\n"

        topViewer = OZReportAPI.createViewer(parent_layout, listener, params, "\n")

        inputSignData =
            "${sign?.SIGN_DATA1}${sign?.SIGN_DATA2}${sign?.SIGN_DATA3}${sign?.SIGN_DATA4}${sign?.SIGN_DATA5}${sign?.SIGN_DATA6}${sign?.SIGN_DATA7}${sign?.SIGN_DATA8}${sign?.SIGN_DATA9}${sign?.SIGN_DATA10}"
        setFormCallShim(topViewer!!, "A080700001_sgn_1", inputSignData)
    }

    fun uploadSign() {
        val service = createRetrofitService()

        (activity as? MasterActivity)?.showLoading()

        lifecycleScope.launch {
            try {
                var response = service.uploadSign(
                    UserInfo.PLANT!!.toRequestBody("text/plain".toMediaTypeOrNull()),
                    UserInfo.USER_ID!!.toRequestBody("text/plain".toMediaTypeOrNull()),
                    UserInfo.USER_NAME!!.toRequestBody("text/plain".toMediaTypeOrNull()),
                    inputSignData.toRequestBody("text/plain".toMediaTypeOrNull()),
                )

                //Log.d("webservice", "uploadSign(ppcd=${UserInfo.PLANT!!}, REGPR_ID=${UserInfo.USER_ID!!}, REGPR_NAME=${UserInfo.USER_NAME!!}, SIGN_DATA=${inputSignData}), ${response}")

                val responseString = response.string()

                if (responseString.contains("true")) {
                    showMessageDialog(
                        requireActivity(),
                        null,
                        saveComplete
                    )
                } else {
                    showMessageDialog(
                        requireActivity(),
                        null,
                        saveFailed
                    )
                }
            } catch (e: Exception) {
                showMessageDialog(
                    requireActivity(),
                    null,
                    saveFailed
                )
            }
            finally {
                (activity as? MasterActivity)?.hideLoading()
            }
        }
    }
}