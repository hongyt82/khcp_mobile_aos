package com.procedure.mobile1.viewer

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import android.widget.ToggleButton
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.procedure.mobile1.MasterActivity
import com.procedure.mobile1.event.MasterButtonListener
import com.procedure.mobile1.dialog.OutcomeWordsFragment
import com.procedure.mobile1.R
import com.procedure.mobile1.UserInfo
import com.procedure.mobile1.createRetrofitUploadService
import com.procedure.mobile1.getCallshimStr
import com.procedure.mobile1.isPhone
import com.procedure.mobile1.paramDefault
import com.procedure.mobile1.paramFont
import com.procedure.mobile1.saveComplete
import com.procedure.mobile1.saveFailed
import com.procedure.mobile1.setFormCallShimDocIndex
import com.procedure.mobile1.showMessageDialog
import com.procedure.mobile1.updateMemoDataUrlReverse
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import oz.api.OZReportAPI
import oz.api.OZReportCommandListener
import oz.api.OZReportViewer
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date

class OutcomeViewerFragment : Fragment(), MasterButtonListener {
    val pictureTitleFormId = "7102_tbx_4"
    var readOnly: Boolean = false

    private lateinit var title: String
    lateinit var PRSTS_CFY: String
    lateinit var PRCDOC_NO: String
    lateinit var DOC_TYP: String
    lateinit var DOC_PART_NO: String

    private var parentTag: String? = null
    private var isLeft: Boolean = false

    private lateinit var txtPageNo: EditText

    private var topViewer: OZReportViewer? = null

    private var parent_layout: ViewGroup? = null
    private var listener: OZReportCommandListener? = null

    private var procedureFileList: MutableList<String> = mutableListOf()

    private var UNQ_KY_VAL: Int = -1
    private var TST_UNQ_KY_VAL: Int = -1
    private var FRM_UNQ_KY_VAL: Int = -1
    private var ATCT_CFY: String = ""
    private var UNQ_ID: String = ""
    private var OUTCOME1_FILE: String = ""
    private var OUTCOME2_FILE: String = ""
    private var CHCK_YN_NM: String = ""
    private var RMK_NM: String = ""
    private var PRCDOC_UNQ_KY_VAL: Int = -1

    private var isInsert: Boolean = false

    var didChange = false

    private var eCapTitle: String = ""
    private var eCapContent: String = ""

    override fun onDestroyView() {
        super.onDestroyView()

        try {
            topViewer?.dispose()
            parent_layout?.removeAllViews()
        } catch (e: Exception) {
            Log.e("DAON ", "onDestroyView 에서 자원해제 실패: ${e.message}")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        parentTag = arguments?.getString("tag")
        isLeft = arguments?.getBoolean("isLeft") ?: false

        UNQ_KY_VAL = arguments?.getInt("UNQ_KY_VAL") ?: -1
        TST_UNQ_KY_VAL = arguments?.getInt("TST_UNQ_KY_VAL") ?: -1
        FRM_UNQ_KY_VAL = arguments?.getInt("FRM_UNQ_KY_VAL") ?: -1
        ATCT_CFY = arguments?.getString("ATCT_CFY") ?: ""
        UNQ_ID = arguments?.getString("UNQ_ID") ?: ""
        isInsert = arguments?.getBoolean("IS_INSERT") ?: false
        OUTCOME1_FILE = arguments?.getString("OUTCOME1_FILE") ?: ""
        OUTCOME2_FILE = arguments?.getString("OUTCOME2_FILE") ?: ""
        CHCK_YN_NM = arguments?.getString("CHCK_YN_NM") ?: ""
        RMK_NM = arguments?.getString("RMK_NM") ?: ""
        PRCDOC_UNQ_KY_VAL = arguments?.getInt("PRCDOC_UNQ_KY_VAL") ?: -1

        readOnly = arguments?.getBoolean("readOnly") ?: false

        title = arguments?.getString("title") ?: ""
        PRSTS_CFY = arguments?.getString("PRSTS_CFY") ?: ""
        procedureFileList =
            arguments?.getStringArrayList("OZ_FILES")?.toMutableList() ?: mutableListOf()

        PRCDOC_NO = arguments?.getString("PRCDOC_NO") ?: ""
        DOC_TYP = arguments?.getString("DOC_TYP") ?: ""
        DOC_PART_NO = arguments?.getString("DOC_PART_NO") ?: ""

        (activity as? MasterActivity)?.setMasterButtonListener(this)

        return inflater.inflate(
            if (isPhone) R.layout.fragment_viewer_outcome_phone else R.layout.fragment_viewer_outcome,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        txtPageNo = view.findViewById(R.id.txtPageNo)

        showDocument()

        if (PRSTS_CFY == "C") {
            (activity as? MasterActivity)?.setMenuOff(isLeft)
        }

        val thumbnailBtn = view.findViewById<View>(R.id.thumbnailBtn) as ImageView
        thumbnailBtn.setOnClickListener {
            topViewer!!.Script("showthumbnail")
        }
        val btnHomePage = view.findViewById<View>(R.id.btnHomePage) as ImageView
        btnHomePage.setOnClickListener {
            topViewer?.Script("home")
        }
        val btnLastPage = view.findViewById<View>(R.id.btnLastPage) as ImageView
        btnLastPage.setOnClickListener {
            topViewer?.Script("end")
        }
        val btnPrevPage = view.findViewById<View>(R.id.btnPrevPage) as ImageView
        btnPrevPage.setOnClickListener {
            topViewer?.Script("prev")
        }
        val btnNextPage = view.findViewById<View>(R.id.btnNextPage) as ImageView
        btnNextPage.setOnClickListener {
            topViewer?.Script("next")
        }
        txtPageNo.setOnEditorActionListener { v, actionId, event ->
            topViewer?.Script("movepage=${v.text}")

            val imm =
                requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(v.windowToken, 0)

            v.clearFocus()
            true
        }

        val toggleMode = view.findViewById<View>(R.id.toggleMode) as ToggleButton
        toggleMode.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                topViewer?.Script("mode_comment_all")
            } else {
                topViewer?.Script("mode_input_all")
            }
        }

        val spinner: Spinner = view.findViewById(R.id.spinnerResult)
        val items = arrayOf("양호", "보완필요")
        val adapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, items)
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                didChange = true
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        if (CHCK_YN_NM.isNotEmpty()) {
            val spinnerPosition = adapter.getPosition(CHCK_YN_NM)
            spinner.setSelection(spinnerPosition)
        }

        val txtRmkNm: EditText = view.findViewById(R.id.txtRmkNm)
        txtRmkNm.setText(RMK_NM)
        txtRmkNm.doAfterTextChanged {
            didChange = true
        }

        val btnWordsList = view.findViewById<View>(R.id.btnWordsList) as ImageButton

        btnWordsList.setOnClickListener {
            val bundle = Bundle()
            bundle.putInt("PRCDOC_UNQ_KY_VAL", PRCDOC_UNQ_KY_VAL)
            bundle.putString("WORDS", txtRmkNm.text.toString())
            bundle.putString("RequestKey", "OutcomeWordsKey")
            bundle.putBoolean("mergeValue", true)

            val fragment = OutcomeWordsFragment()
            fragment.arguments = bundle

            fragment.show(parentFragmentManager, "wordsList")
        }

        parentFragmentManager.setFragmentResultListener(
            "OutcomeWordsKey",
            this
        ) { key, bundle ->
            val value = bundle.getString("value")?.trim() ?: return@setFragmentResultListener
            val currentText = txtRmkNm.text.toString().trim()

            val updatedText =
                listOf(currentText, value).filter { it.isNotEmpty() }.joinToString(", ")

            val uniqueWords = updatedText.split(", ")
                .distinct()
                .joinToString(", ")

            txtRmkNm.setText(uniqueWords)
            txtRmkNm.setSelection(uniqueWords.length)
        }

        parentFragmentManager.setFragmentResultListener(
            "PictureWordsKey",
            this
        ) { key, bundle ->
            val value = bundle.getString("value")?.trim() ?: return@setFragmentResultListener
            val docIndex = bundle.getInt("docIndex", -1)

            setFormCallShimDocIndex(docIndex, topViewer!!, pictureTitleFormId, value)
        }
    }


    override fun onECapHandler(isLeft: Boolean) {
        super.onECapHandler(isLeft)

        val dialogView =
            LayoutInflater.from(context).inflate(R.layout.dialog_improvement_add, null)

        val etTitle = dialogView.findViewById<EditText>(R.id.etTitle)
        val etContent = dialogView.findViewById<EditText>(R.id.etContent)

        if (eCapContent == "") {
            eCapContent = """1. 발견일시 :
2. 현황 및 문제점 :
3. 조치(요청)사항 :
4. 대상기기위치 :
5. 정비이력 :
6. 조치부서 :
7. 기타
- 운영기술지침서 적용대상 여부
- 도면위치"""
        }

        etTitle.setText(eCapTitle)
        etContent.setText(eCapContent)

        val builder = AlertDialog.Builder(context)
        builder.setView(dialogView)
            .setTitle("e-Cap")
            .setPositiveButton("입력") { dialog, _ ->
                eCapTitle = etTitle.text.toString().trim()
                eCapContent = etContent.text.toString().trim()

                if (eCapTitle.isEmpty() || eCapContent.isEmpty()) {
                    Toast.makeText(requireContext(), "제목과 내용을 입력해주세요.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (eCapTitle.length > 0) {
                    val btn =
                        (activity as MasterActivity).findViewById<MaterialButton>(R.id.l_btnECap)
                    btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.daon_red))
                }
            }
            .setNeutralButton("e-CAP 취소") { dialog, _ ->
                eCapTitle = ""
                eCapContent = ""
                val btn = (activity as MasterActivity).findViewById<MaterialButton>(R.id.l_btnECap)
                btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
            }
            .setNegativeButton("취소") { dialog, _ ->
                dialog.cancel()
            }

        val alertDialog = builder.create()
        alertDialog.show()
    }

    override fun onSaveClickHandler(isLeft: Boolean) {
        super.onSaveClickHandler(isLeft)

        if (isLeft != this.isLeft) {
            return
        }

        val builder = AlertDialog.Builder(requireContext())
        builder.setMessage("저장 하시겠습니까?")
        builder.setPositiveButton("예") { dialog, which ->
            dialog.dismiss()

            (activity as? MasterActivity)?.showLoading();

            val now = SimpleDateFormat("yyyyMMddHHmmss_SSS").format(Date())

            val externalStorageVolumes =
                ContextCompat.getExternalFilesDirs(requireContext(), null)
            val primaryExternalStorage = externalStorageVolumes[0]

            val paramSep = ";OZ;" //구분자

            val toSvrMemo = updateMemoDataUrlReverse(topViewer!!.GetInformation("MEMO_DATA"))
            topViewer?.Script("memo_data=${toSvrMemo}")

//                    topViewer?.Script("movereport=0") //0번째 ozr로 이동
            topViewer?.ScriptEx(
                "save",
                "export.format=ozd" + paramSep +
                        "export.mode=silent" + paramSep +
                        "export.confirmsave=false" + paramSep +
                        "export.path=${primaryExternalStorage}" + paramSep +
                        "export.filename=" + "${now}.ozd" + paramSep,
                paramSep
            )


            // 업로드
            val service = createRetrofitUploadService()

            val file = File("${primaryExternalStorage}/${now}.ozd")

            val requestFile = file.asRequestBody("multipart/form-data".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("file", file.name, requestFile)

            val unqKyValRequestBody =
                UNQ_KY_VAL.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val tstUnqKyValRequestBody =
                TST_UNQ_KY_VAL.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            var divRequestBody = "INSERT".toRequestBody("text/plain".toMediaTypeOrNull())

            if (!isInsert) {
                divRequestBody = "UPDATE".toRequestBody("text/plain".toMediaTypeOrNull())
            }

            val classRequestBody = "FRM_MNT".toRequestBody("text/plain".toMediaTypeOrNull())
            val unqIdRequestBody = UNQ_ID.toRequestBody("text/plain".toMediaTypeOrNull())

            val regPrIdRequestBody =
                UserInfo.USER_ID!!.toRequestBody("text/plain".toMediaTypeOrNull())
            val regPrNmRequestBody =
                UserInfo.USER_NAME!!.toRequestBody("text/plain".toMediaTypeOrNull())
            val userIdRequestBody =
                UserInfo.USER_ID!!.toRequestBody("text/plain".toMediaTypeOrNull())

            val spinner: Spinner = view?.findViewById(R.id.spinnerResult) as Spinner
            val chckYnRequestBody =
                spinner.selectedItem.toString().toRequestBody("text/plain".toMediaTypeOrNull())

            val txtRmkNm: EditText = view?.findViewById(R.id.txtRmkNm) as EditText

            val rmkNmRequestBody =
                txtRmkNm.text.toString().trim().toRequestBody("text/plain".toMediaTypeOrNull())

            lifecycleScope.launch {
                try {
                    // 서비스 호출
                    val response = service.uploadFileOutcome(
                        unqKyValRequestBody,
                        tstUnqKyValRequestBody,
                        divRequestBody,
                        classRequestBody,
                        regPrIdRequestBody,
                        regPrNmRequestBody,
                        unqIdRequestBody,
                        eCapTitle.toRequestBody("text/plain".toMediaTypeOrNull()),
                        eCapContent.toRequestBody("text/plain".toMediaTypeOrNull()),
                        userIdRequestBody,
                        chckYnRequestBody,
                        rmkNmRequestBody,
                        body
                    )

                    if (response.isSuccessful) {
                        response.body()?.let { data ->
                            val responseString = data.string() // 한 번만 호출하여 변수에 저장

                            val jsonObject = JSONObject(responseString)
                            val resultCd = jsonObject.getString("resultCd")

                            if (resultCd.equals("true")) {
                                didChange = false
                                isInsert = false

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
                        }
                    }
                } catch (e: Exception) {
                    showMessageDialog(
                        requireActivity(),
                        "오류",
                        "오류가 발생하였습니다. [코드:10]"
                    )
                } finally {
                    (activity as? MasterActivity)?.hideLoading()
                }
            }
        }

        builder.setNegativeButton("아니오") { dialog, which ->
            dialog.dismiss()
        }

        builder.show()
    }

    private fun getFormDataByIdDocIndex(docIndex: Int, formId: String?): String? {
        if (formId == null)
            return null

        try {
            val json = topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT") ?: return null

            val jsonArray = JSONArray(json)
            val jsonObject = jsonArray.getJSONObject(docIndex)
            val inputObject = jsonObject.getJSONObject("Input")

            if (inputObject.has(formId)) {
                return inputObject.getString(formId)
            }
        } catch (e: Exception) {
            Log.e("DAON text:error", "getFormDataByIdDocIndex 에러: ${e.message}")
        }

        return ""
    }

    override fun onOutcome1ClickHandler(isLeft: Boolean) {
        super.onOutcome1ClickHandler(isLeft)

        if (isLeft != this.isLeft) {
            return
        }

        val now = SimpleDateFormat("yyyyMMddHHmmss_SSS").format(Date())

        val externalStorageVolumes =
            ContextCompat.getExternalFilesDirs(requireContext(), null)
        val primaryExternalStorage = externalStorageVolumes[0]

        val paramSep = ";OZ;" //구분자

        val toSvrMemo = updateMemoDataUrlReverse(topViewer!!.GetInformation("MEMO_DATA"))
        topViewer?.Script("memo_data=${toSvrMemo}")

        topViewer?.ScriptEx(
            "save",
            "export.format=ozd" + paramSep +
                    "export.mode=silent" + paramSep +
                    "export.confirmsave=false" + paramSep +
                    "export.path=${primaryExternalStorage}" + paramSep +
                    "export.filename=" + "${now}.ozd" + paramSep,
            paramSep
        )

        procedureFileList.clear()
        procedureFileList.add("${now}.ozd")
        procedureFileList.add(OUTCOME2_FILE)

        showDocument()
    }

    private fun showDocument() {
        parent_layout =
            view?.findViewById<View>(R.id.ozLayout) as ViewGroup // 오즈 뷰를 표시할 부모 뷰를 넣으시면 됩니다

        parent_layout?.removeAllViews()

        listener = object : OZReportCommandListener() {
            override fun OZProgressCommand(step: String, state: String, reportname: String) {
                if (step == "4" && state == "2") {
                    //System.out.println("===========GetInformation  : " +  mViewer.GetInformation("TOTAL_PAGE"));
                    //mViewer.Document_TriggerExternalEvent("test");
                }
                println("===========OZProgressCommand $step $state $reportname")
            }

            override fun OZExportCommand(
                code: String,
                path: String,
                filename: String,
                pagecount: String,
                filepaths: String
            ) {
                println("===========OZExportCommand $code $path $filename $pagecount $filepaths")
            }

            override fun OZUserActionCommand(type: String, attr: String) {
                Log.d("DAON OZUserActionCommand", "$type $attr")

                try {
                    val json = JSONObject(attr)
                    val screentool = json.optString("screentool")

                    if (type == "CommentDraw" || type == "CommentErase" || type == "MoveComp" || (type == "ScreenTool" && screentool == "comment")) {
                        didChange = true
                    }

                    if (type == "ScreenTool" && screentool == "hand") {
                        val toggleMode = view?.findViewById<View>(R.id.toggleMode) as ToggleButton
                        if (toggleMode.isChecked) {
                            toggleMode.isChecked = false
                        }
                    }

                    if (type == "ScreenTool" && screentool == "comment") {
                        val toggleMode = view?.findViewById<View>(R.id.toggleMode) as ToggleButton
                        if (!toggleMode.isChecked) {
                            toggleMode.isChecked = true
                        }
                    }
                } catch (e: Exception) {
                    Log.e("DAON command : Exp.OZUserAction", e.toString())
                }
            }

            override fun OZPageChangeCommand(s: String) {
                println("===========OZPageChangeCommand $s")

                val currentPage =
                    topViewer?.GetInformation("CURRENT_PAGE")?.toIntOrNull() ?: 1

                txtPageNo.setText(currentPage.toString())
            }

            override fun OZReportChangeCommand(s: String) {
                println("===========OZReportChangeCommand $s")
            }

            override fun OZErrorCommand(
                code: String,
                message: String,
                detailmessage: String,
                reportname: String
            ) {
                Log.e(
                    "DAON command : OZError",
                    "code:$code message:$message detailmessage:$detailmessage reportname:$reportname"
                )
            }

            override fun OZUserEvent(s: String, s1: String, s2: String, docIndex: String): String {
                Log.e("DAON command : OZUserEvent", "$s $s1 $s2 $docIndex")

                return super.OZUserEvent(s, s1, s2, docIndex)
            }

            override fun OZEFormInputEventCommand(s: String, s1: String, s2: String, s3: String) {
                super.OZEFormInputEventCommand(s, s1, s2, s3);

                Log.d("DAON OZEFormInputEvent", "$s $s1 $s2 $s3")

                if (s2 == "OnFocus" && s1 == pictureTitleFormId) {
                    val inputText = getFormDataByIdDocIndex(s.toInt(), s1)

                    val bundle = Bundle()
                    bundle.putInt("PRCDOC_UNQ_KY_VAL", PRCDOC_UNQ_KY_VAL)
                    bundle.putString("WORDS", inputText)
                    bundle.putInt("docIndex", s.toInt())
                    bundle.putBoolean("mergeValue", true)
                    bundle.putString("RequestKey", "PictureWordsKey")

                    val fragment = OutcomeWordsFragment()
                    fragment.arguments = bundle
                    fragment.show(parentFragmentManager, "wordsList")
                }

                if (s2 == "OnValueChanged" || s2 == "OnClick") {
                    didChange = true
                }

                if (s2 == "OnValueChanged" || s2 == "OnKillFocus") {
                    Log.d("DAON ws command : OZEForm", "${TST_UNQ_KY_VAL}, ${s1}, ${s2}")
                }

            }
        }

        val externalStorageVolumes = ContextCompat.getExternalFilesDirs(requireContext(), null)
        val primaryExternalStorage = externalStorageVolumes[0]

        var params = paramDefault
        params += paramFont

        if (procedureFileList.size > 1) {
            params += "viewer.childcount=${procedureFileList.size - 1}\n" // 멀티보고서의 child 개수 (전체개수-1)
        }

        params += "connection.reportname=$primaryExternalStorage/${procedureFileList[0]}\n";  //all_related_textbox.ozr
        params += "connection.openfile=$primaryExternalStorage/${procedureFileList[0]}\n" //all_related_textbox.ozr
        params += "viewer.external_functions_path=$primaryExternalStorage/gfn.js\n" //gfn.js
        params += "viewer.externaleventshim=" + getCallshimStr() + "\n"

        var openfile = ""

        if (procedureFileList.size > 1) {
            var i = 1

            for (file in procedureFileList.subList(1, procedureFileList.size)) {
                params += "child${i}.connection.reportname=$primaryExternalStorage/$file\n";  //all_related_textbox.ozr
                params += "child${i}.connection.openfile=$primaryExternalStorage/$file\n" //all_related_textbox.ozr

                openfile += "child${i}.connection.reportname=$primaryExternalStorage/$file\n";  //all_related_textbox.ozr
                openfile += "child${i}.connection.openfile=$primaryExternalStorage/$file\n" //all_related_textbox.ozr
                openfile += "child${i}.ozd.saveall=true\n"
                i++
            }
        }

        topViewer = OZReportAPI.createViewer(parent_layout, listener, params, "\n")

        if (PRSTS_CFY == "C") {
            topViewer?.Script("DISABLE_INPUT_ALL")
        }
    }
}