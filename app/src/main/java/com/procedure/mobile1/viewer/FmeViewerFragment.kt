package com.procedure.mobile1.viewer

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import android.widget.ToggleButton
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.procedure.mobile1.MasterActivity
import com.procedure.mobile1.event.MasterButtonListener
import com.procedure.mobile1.PickerMode
import com.procedure.mobile1.R
import com.procedure.mobile1.UserInfo
import com.procedure.mobile1.webview.WebViewActivity
import com.procedure.mobile1.baseUrlLogIn
import com.procedure.mobile1.createRetrofitUploadService
import com.procedure.mobile1.getCallshimStr
import com.procedure.mobile1.isPhone
import com.procedure.mobile1.paramDefault
import com.procedure.mobile1.paramFont
import com.procedure.mobile1.saveComplete
import com.procedure.mobile1.saveFailed
import com.procedure.mobile1.setFormCallShim
import com.procedure.mobile1.showMessageDialog
import com.procedure.mobile1.showTimePickerDialog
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
import java.util.Locale

class FmeViewerFragment : Fragment(), MasterButtonListener {
    private lateinit var title: String
    lateinit var PRSTS_CFY: String
    lateinit var PRCDOC_NO: String
    lateinit var DOC_TYP: String
    lateinit var DOC_PART_NO: String


    private var eCapTitle: String = ""
    private var eCapContent: String = ""

    private var isLeft: Boolean = false

    private lateinit var txtPageNo: EditText

    private var topViewer: OZReportViewer? = null
    private var parent_layout: ViewGroup? = null
    private var listener: OZReportCommandListener? = null

    private var procedureFileList: MutableList<String> = mutableListOf()
    private var fmeFiles: MutableList<String> = mutableListOf()

    private var activityStartTime: Long = 0

    private var TST_UNQ_KY_VAL: Int = -1
    private var unqKyVal: Int = -1

    private var isInsert: Boolean = false
    var didChange = false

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

        if (eCapTitle == "") {
            eCapTitle = "[FME]"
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

    override fun onOriginViewHandler(isLeft: Boolean) {
        super.onOriginViewHandler(isLeft)

        if (isLeft != this.isLeft) {
            return
        }

        val intent = Intent(requireContext(), WebViewActivity::class.java)
        intent.putExtra("TITLE", "절차서/도면")
        intent.putExtra(
            "URL",
            "${baseUrlLogIn}DocViewer_MPPS.do?DOC_UNQ_ID=${PRCDOC_NO}&DOC_TYP=${DOC_TYP}&DOC_PART_CD=${DOC_PART_NO}"
        )
        startActivity(intent)
    }

    override fun onSaveClickHandler(isLeft: Boolean) {
        super.onSaveClickHandler(isLeft)

        if (isLeft != this.isLeft) {
            return
        }

        (activity as? MasterActivity)?.showLoading()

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

        // 업로드
        val service = createRetrofitUploadService()
        val file = File("${primaryExternalStorage}/${now}.ozd")

        val requestFile = file.asRequestBody("multipart/form-data".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("file", file.name, requestFile)

        val tstUnqKyValRequestBody =
            TST_UNQ_KY_VAL.toString().toRequestBody("text/plain".toMediaTypeOrNull())

        var divRequestBody = "INSERT".toRequestBody("text/plain".toMediaTypeOrNull())

        if (!isInsert) {
            divRequestBody = "UPDATE".toRequestBody("text/plain".toMediaTypeOrNull())
        }

        divRequestBody = "UPDATE".toRequestBody("text/plain".toMediaTypeOrNull())

        val classRequestBody = "FRM".toRequestBody("text/plain".toMediaTypeOrNull())
        val unqIdRequestBody = "".toRequestBody("text/plain".toMediaTypeOrNull())
        val unqKyValRequestBody =
            unqKyVal.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val regPrIdRequestBody =
            UserInfo.USER_ID!!.toRequestBody("text/plain".toMediaTypeOrNull())
        val regPrNmRequestBody =
            UserInfo.USER_NAME!!.toRequestBody("text/plain".toMediaTypeOrNull())
        val userIdRequestBody =
            UserInfo.USER_ID!!.toRequestBody("text/plain".toMediaTypeOrNull())

        lifecycleScope.launch {
            try {
                // 서비스 호출
                val response = service.uploadFMEFile(
                    tstUnqKyValRequestBody,
                    divRequestBody,
                    classRequestBody,
                    regPrIdRequestBody,
                    regPrNmRequestBody,
                    unqIdRequestBody,
                    unqKyValRequestBody,
                    eCapTitle.toRequestBody("text/plain".toMediaTypeOrNull()),
                    eCapContent.toRequestBody("text/plain".toMediaTypeOrNull()),
                    userIdRequestBody,
                    body
                )

                if (response.isSuccessful) {
                    val responseString = response.body()!!.string()

                    val jsonObject = JSONObject(responseString)

                    val resultCd = jsonObject.getString("resultCd")

                    if (resultCd == "true") {
                        didChange = false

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
            } catch (e: Exception) {
                showMessageDialog(
                    requireActivity(),
                    null,
                    saveFailed
                )
            } finally {
                (activity as? MasterActivity)?.hideLoading()
            }
        }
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

    private fun fmeCount(formId: String) {
        val value = getFormDataById(formId)

        var count = 0

        try {
            count = value?.toInt() ?: 0
        } catch (e: Exception) {
            count = 0
        }

        setFormCallShim(topViewer!!, formId, (count + 1).toString())
    }

    override fun onFme1ClickHandler(isLeft: Boolean) {
        super.onFme1ClickHandler(isLeft)

        if (isLeft != this.isLeft) {
            return
        }

        val now = SimpleDateFormat("yyyyMMddHHmmss_SSS").format(Date())

        val externalStorageVolumes =
            ContextCompat.getExternalFilesDirs(requireContext(), null)
        val primaryExternalStorage = externalStorageVolumes[0]

        val paramSep = ";OZ;" //구분자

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
        procedureFileList.add(fmeFiles[1])

        showDocument()

        fmeCount("A020000001_tbx_DB_9")
    }

    override fun onFme2ClickHandler(isLeft: Boolean) {
        super.onFme2ClickHandler(isLeft)

        if (isLeft != this.isLeft) {
            return
        }

        val now = SimpleDateFormat("yyyyMMddHHmmss_SSS").format(Date())

        val externalStorageVolumes =
            ContextCompat.getExternalFilesDirs(requireContext(), null)
        val primaryExternalStorage = externalStorageVolumes[0]

        val paramSep = ";OZ;" //구분자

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
        procedureFileList.add(fmeFiles[2])

        showDocument()

        fmeCount("A020000001_tbx_DB_10")
    }

    override fun onDestroyView() {
        super.onDestroyView()

        topViewer?.dispose()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        activityStartTime = SystemClock.elapsedRealtime()

        isLeft = arguments?.getBoolean("isLeft") ?: false
        TST_UNQ_KY_VAL = arguments?.getInt("TST_UNQ_KY_VAL") ?: -1

        title = arguments?.getString("title") ?: ""
        PRSTS_CFY = arguments?.getString("PRSTS_CFY") ?: ""
        unqKyVal = arguments?.getInt("UNQ_KY_VAL") ?: 0

        isInsert = arguments?.getInt("originFileSize") != -1
        fmeFiles = arguments?.getStringArrayList("fmeFileNames")?.toMutableList() ?: mutableListOf()

        if (isInsert)
            procedureFileList.add(fmeFiles[0])
        else
            procedureFileList =
                arguments?.getStringArrayList("fileNames")?.toMutableList() ?: mutableListOf()

        PRCDOC_NO = arguments?.getString("PRCDOC_NO") ?: ""
        DOC_TYP = arguments?.getString("DOC_TYP") ?: ""
        DOC_PART_NO = arguments?.getString("DOC_PART_NO") ?: ""

        (activity as? MasterActivity)?.setMasterButtonListener(this)

        return inflater.inflate(
            if (isPhone) R.layout.fragment_viewer_fme_phone else R.layout.fragment_viewer_fme,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        activityStartTime = SystemClock.elapsedRealtime()

        txtPageNo = view.findViewById(R.id.txtPageNo)

        showDocument()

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


    }

    private fun showDocument() {

        parent_layout =
            view?.findViewById<View>(R.id.ozLayout) as ViewGroup

        parent_layout?.removeAllViews()

        listener = object : OZReportCommandListener() {
            override fun OZProgressCommand(step: String, state: String, reportname: String) {}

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
                } catch (e: Exception) {}
            }

            override fun OZPageChangeCommand(s: String) {
                println("===========OZPageChangeCommand $s")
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
                    "command : OZError",
                    "code:$code message:$message detailmessage:$detailmessage reportname:$reportname"
                )
            }

            override fun OZUserEvent(s: String, s1: String, s2: String, docIndex: String): String {
                Log.e("DAON command : OZUserEvent", "$s $s1 $s2 $docIndex")

                if (s == "searchDoc") {
                    Toast.makeText(
                        requireActivity(),
                        "연계 보고서를 열 수 없습니다.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else if (s == "movePage") {
                    topViewer?.Script("movepage=1")
                    topViewer?.Script("movepage=${s1}")
                } else if (s == "HHPicker") {
                    val pickerMode = PickerMode.HOUR_ONLY
                    val is24ShowView = true

                    showTimePickerDialog(
                        requireContext(),
                        pickerMode,
                        is24ShowView
                    ) { hour, minute ->
                        setTime(hour, minute, pickerMode, is24ShowView, s1)
                    }
                } else if (s == "hhPicker") {
                    val pickerMode = PickerMode.HOUR_ONLY
                    val is24ShowView = false

                    showTimePickerDialog(
                        requireContext(),
                        pickerMode,
                        is24ShowView
                    ) { hour, minute ->
                        setTime(hour, minute, pickerMode, is24ShowView, s1)
                    }
                } else if (s == "hPicker") {
                    val pickerMode = PickerMode.HOUR_ONLY_NO_AMPM
                    val is24ShowView = false

                    showTimePickerDialog(
                        requireContext(),
                        pickerMode,
                        is24ShowView
                    ) { hour, minute ->
                        setTime(hour, minute, pickerMode, is24ShowView, s1)
                    }
                } else if (s == "mmPicker") {
                    val pickerMode = PickerMode.MINUTE_ONLY
                    val is24ShowView = false

                    showTimePickerDialog(
                        requireContext(),
                        pickerMode,
                        is24ShowView
                    ) { hour, minute ->
                        setTime(hour, minute, pickerMode, is24ShowView, s1)
                    }
                } else if (s == "HHmmPicker") {
                    val pickerMode = PickerMode.TIME_MINUTE
                    val is24ShowView = true

                    showTimePickerDialog(
                        requireContext(),
                        pickerMode,
                        is24ShowView
                    ) { hour, minute ->
                        setTime(hour, minute, pickerMode, is24ShowView, s1)
                    }
                } else if (s == "hhmmPicker") {
                    val pickerMode = PickerMode.TIME_MINUTE
                    val is24ShowView = false

                    showTimePickerDialog(
                        requireContext(),
                        pickerMode,
                        is24ShowView
                    ) { hour, minute ->
                        setTime(hour, minute, pickerMode, is24ShowView, s1)
                    }
                }

                return super.OZUserEvent(s, s1, s2, docIndex)
            }


            override fun OZEFormInputEventCommand(s: String, s1: String, s2: String, s3: String) {

                super.OZEFormInputEventCommand(s, s1, s2, s3);

                Log.e("DAON command : OZEForm", "$s $s1 $s2 $s3")

                if (s2 == "OnValueChanged" || s2 == "OnClick") {
                    didChange = true
                } else if (s2 == "OnKillGuideFocus") {
                    return;
                }
            }
        }

        val externalStorageVolumes = ContextCompat.getExternalFilesDirs(requireContext(), null)
        val primaryExternalStorage = externalStorageVolumes[0]

        var params = paramDefault
        params += paramFont

        if (procedureFileList.size > 1) {
            params += "viewer.childcount=${procedureFileList.size - 1}\n"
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

        Log.d("DAON", PRSTS_CFY)

        if (PRSTS_CFY == "C") {
            topViewer?.Script("disable_input_all")
            (activity as? MasterActivity)?.setMenuOff(isLeft)
        }
    }

    private fun setTime(
        hour: Int,
        minute: Int,
        pickerMode: PickerMode,
        is24ShowView: Boolean,
        formId: String
    ) {
        if (pickerMode == PickerMode.HOUR_ONLY) {
            if (is24ShowView) {
                val formattedTime =
                    String.format(Locale.getDefault(), "%02d", hour)
                setFormCallShim(topViewer!!, formId, formattedTime)
            } else {
                val amPm = if (hour < 12) "AM" else "PM"
                val formattedTime = String.format(
                    Locale.getDefault(),
                    "%s %02d",
                    amPm,
                    if (hour > 12) hour - 12 else hour
                )
                setFormCallShim(topViewer!!, formId, formattedTime)
            }
        } else if (pickerMode == PickerMode.HOUR_ONLY_NO_AMPM) {
            val formattedTime = String.format(
                Locale.getDefault(),
                "%02d",
                if (hour > 12) hour - 12 else hour
            )
            setFormCallShim(topViewer!!, formId, formattedTime)
        } else if (pickerMode == PickerMode.MINUTE_ONLY) {
            val formattedTime = String.format(Locale.getDefault(), "%02d", minute)
            setFormCallShim(topViewer!!, formId, formattedTime)
        } else if (pickerMode == PickerMode.TIME_MINUTE) {
            if (is24ShowView) {
                val formattedTime =
                    String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
                setFormCallShim(topViewer!!, formId, formattedTime)
            } else {
                val amPm = if (hour < 12) "AM" else "PM"
                val formattedTime = String.format(
                    Locale.getDefault(),
                    "%s %02d:%02d",
                    amPm,
                    if (hour > 12) hour - 12 else hour,
                    minute
                )
                setFormCallShim(topViewer!!, formId, formattedTime)
            }
        }

        didChange = true
    }
}