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
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import android.widget.ToggleButton
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.zxing.integration.android.IntentIntegrator
import com.google.zxing.integration.android.IntentResult
import com.procedure.mobile1.mirror.AndornotWebSocketListener
import com.procedure.mobile1.dialog.Check1304OXFragment
import com.procedure.mobile1.dialog.Check1313OXFragment
import com.procedure.mobile1.dialog.Check1315OXFragment
import com.procedure.mobile1.dialog.Check3691OFragment
import com.procedure.mobile1.dialog.Check7103Fragment
import com.procedure.mobile1.dialog.Check7105Fragment
import com.procedure.mobile1.dialog.Check7581S01Fragment
import com.procedure.mobile1.dialog.Element
import com.procedure.mobile1.MasterActivity
import com.procedure.mobile1.event.MasterButtonListener
import com.procedure.mobile1.PickerMode
import com.procedure.mobile1.R
import com.procedure.mobile1.model.SocketUser
import com.procedure.mobile1.layout.TabStatusManager
import com.procedure.mobile1.adapter.UserAdapter
import com.procedure.mobile1.UserInfo
import com.procedure.mobile1.event.WebSocketEventHandler
import com.procedure.mobile1.webview.WebViewActivity
import com.procedure.mobile1.baseUrlLogIn
import com.procedure.mobile1.createRetrofitService
import com.procedure.mobile1.createRetrofitUploadService
import com.procedure.mobile1.getCallshimStr
import com.procedure.mobile1.getTagCallShim
import com.procedure.mobile1.isPhone
import com.procedure.mobile1.setFormCallShim
import com.procedure.mobile1.paramDefault
import com.procedure.mobile1.paramFont
import com.procedure.mobile1.period.ChatMessage
import com.procedure.mobile1.period.MessageBottomSheet
import com.procedure.mobile1.period.MessageCommunicator
import com.procedure.mobile1.period.MessageType
import com.procedure.mobile1.period.MessageViewModel
import com.procedure.mobile1.saveComplete
import com.procedure.mobile1.saveFailed
import com.procedure.mobile1.setFocusMode
import com.procedure.mobile1.showMessageDialog
import com.procedure.mobile1.showTimePickerDialog
import com.procedure.mobile1.updateMemoDataUrl
import com.procedure.mobile1.updateMemoDataUrlReverse
import com.procedure.mobile1.wsUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.WebSocket
import org.json.JSONArray
import org.json.JSONObject
import oz.api.OZReportAPI
import oz.api.OZReportCommandListener
import oz.api.OZReportViewer
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CheckViewerFragment : Fragment(), WebSocketEventHandler, MessageCommunicator,
    MasterButtonListener {
    private var roomId: String = ""
    var readOnly: Boolean = false
    private var masterId: String = ""
    private var userCount = 0
    private var userList = mutableListOf<SocketUser>()
    private var followPage: MaterialCheckBox? = null
    private var webSocket: WebSocket? = null
    private val viewModel: MessageViewModel by activityViewModels()

    private lateinit var userRecyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter

    private lateinit var badgeUser: TextView
    private lateinit var badgeChat: TextView

    private var didShowChatSheet = false

    private var eCapTitle: String = ""
    private var eCapContent: String = ""

    private lateinit var title: String

    lateinit var PRSTS_CFY: String
    lateinit var PRCDOC_NO: String
    lateinit var DOC_TYP: String
    lateinit var DOC_PART_NO: String
    lateinit var ATCT_NM: String

    private var parentTag: String? = null
    private var isLeft: Boolean = false
    private var isFirst: Boolean = false

    private lateinit var txtPageNo: EditText
    private lateinit var btnQrScan: ImageButton

    private var topViewer: OZReportViewer? = null

    private var parent_layout: ViewGroup? = null
    private var listener: OZReportCommandListener? = null

    private var procedureFileList: MutableList<String> = mutableListOf()
    private var formFileList: MutableList<String> = mutableListOf()

    private var activityStartTime: Long = 0

    private var TST_UNQ_KY_VAL: Int = -1
    private var atctCfy: String = ""

    var didChange = false

    val disable7105Items = mutableMapOf<Int, Array<Int>>()

    private val activityResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val data = result.data

            val intentResult: IntentResult? =
                IntentIntegrator.parseActivityResult(result.resultCode, data)
            if (intentResult != null) {
                try {
                    if (intentResult.contents != null) {
                        var qrData = intentResult.contents
                        val commaIndex =
                            qrData.mapIndexedNotNull { index, c -> if (c == ',') index else null }

                        if (commaIndex.isNotEmpty()) {
                            val docNo = qrData.substring(0, qrData.indexOf(","))

                            if (docNo == "주기-3691D") {
                                // 주기-3691D,윤활유 저장 탱크 서쪽,A-6.5,Y-01,N/A
                                val positionName =
                                    qrData.substring(commaIndex[0] + 1, commaIndex[1])
                                val typeNo = qrData.substring(commaIndex[1] + 1, commaIndex[2])
                                var no1 = qrData.substring(commaIndex[2] + 1, commaIndex[3])
                                var no2 =
                                    if (commaIndex.size == 4) qrData.substring(commaIndex[3] + 1) else ""

                                if (no1 == "N/A")
                                    no1 = "NA"

                                if (no2 == "N/A")
                                    no2 = "NA"

                                var formTag = "$typeNo,$no1,$no2"
                                if (formTag.endsWith(","))
                                    formTag = formTag.substring(0, formTag.length - 1)

                                val formId = getFormIdByDataWithTag(positionName, formTag)

                                if (formId != null) {
                                    sendToViewer("setHighlight", formId)
                                    setFocusMode(topViewer!!, "${formId}_rdo_DB_1")

                                    lifecycleScope.launch {
                                        delay(5000)
                                        sendToViewer("removeHighlight", formId)
                                    }
                                }
                            } else if (docNo == "화학지침-7581-01") {
                                qrData = qrData.substring(qrData.indexOf(",") + 1)

                                val formId = getFormIdByData(qrData)

                                if (formId != null) {
                                    sendToViewer("setHighlight", formId)
                                    setFocusMode(topViewer!!, "${formId}_rdo_DB_1")
                                    setFocusMode(topViewer!!, "${formId}_rdo_DB_2")
                                    setFocusMode(topViewer!!, "${formId}_rdo_DB_3")
                                    setFocusMode(topViewer!!, "${formId}_rdo_DB_4")
                                    setFocusMode(topViewer!!, "${formId}_rdo_DB_5")

                                    var value1 = getFormDataById("${formId}_rdo_DB_1")
                                    var value2 = getFormDataById("${formId}_rdo_DB_2")
                                    var value3 = getFormDataById("${formId}_rdo_DB_3")
                                    var value4 = getFormDataById("${formId}_rdo_DB_4")
                                    var value5 = getFormDataById("${formId}_rdo_DB_5")

                                    if (value1 == "0") {
                                        value1 = "불량"
                                    } else if (value1 == "1") {
                                        value1 = "양호"
                                    }

                                    if (value2 == "0") {
                                        value2 = "유"
                                    } else if (value2 == "1") {
                                        value2 = "무"
                                    }

                                    if (value3 == "0") {
                                        value3 = "불량"
                                    } else if (value3 == "1") {
                                        value3 = "양호"
                                    }

                                    if (value4 == "0") {
                                        value4 = "불량"
                                    } else if (value4 == "1") {
                                        value4 = "양호"
                                    }

                                    if (value5 == "0") {
                                        value5 = "불만족"
                                    } else if (value5 == "1") {
                                        value5 = "만족"
                                    }

                                    lifecycleScope.launch {
                                        delay(5000)
                                        sendToViewer("removeHighlight", formId)
                                    }

                                    val dialogFragment = Check7581S01Fragment()

                                    val bundle = Bundle().apply {
                                        putString("location", qrData)
                                        putString("value1", value1)
                                        putString("value2", value2)
                                        putString("value3", value3)
                                        putString("value4", value4)
                                        putString("value5", value5)
                                    }

                                    dialogFragment.arguments = bundle

                                    dialogFragment.show(parentFragmentManager, "7581_01_Dialog")

                                    parentFragmentManager.setFragmentResultListener(
                                        "7581_01_Dialog",
                                        this
                                    ) { requestKey, bundle ->
                                        var appearance = bundle.getString("appearance", "")
                                        var obstacle = bundle.getString("obstacle", "")
                                        var operation = bundle.getString("operation", "")
                                        var water = bundle.getString("water", "")
                                        var judgement = bundle.getString("judgement", "")

                                        if (appearance == "불량") {
                                            appearance = "0"
                                        } else if (appearance == "양호") {
                                            appearance = "1"
                                        }

                                        if (obstacle == "유") {
                                            obstacle = "0"
                                        } else if (obstacle == "무") {
                                            obstacle = "1"
                                        }

                                        if (operation == "불량") {
                                            operation = "0"
                                        } else if (operation == "양호") {
                                            operation = "1"
                                        }

                                        if (water == "불량") {
                                            water = "0"
                                        } else if (water == "양호") {
                                            water = "1"
                                        }

                                        if (judgement == "불만족") {
                                            judgement = "0"
                                        } else if (judgement == "만족") {
                                            judgement = "1"
                                        }

                                        setFormCallShim(
                                            topViewer!!,
                                            "${formId}_rdo_DB_1",
                                            appearance
                                        )
                                        setFormCallShim(topViewer!!, "${formId}_rdo_DB_2", obstacle)
                                        setFormCallShim(
                                            topViewer!!,
                                            "${formId}_rdo_DB_3",
                                            operation
                                        )
                                        setFormCallShim(topViewer!!, "${formId}_rdo_DB_4", water)
                                        setFormCallShim(
                                            topViewer!!,
                                            "${formId}_rdo_DB_5",
                                            judgement
                                        )

                                        lifecycleScope.launch {
                                            delay(200)
                                            rdoToDb(
                                                "${formId}_rdo_DB_1",
                                                if (appearance == "") null else appearance,
                                                UserInfo.USER_ID!!,
                                                UserInfo.USER_NAME!!
                                            )
                                        }

                                        lifecycleScope.launch {
                                            delay(400)
                                            rdoToDb(
                                                "${formId}_rdo_DB_2",
                                                if (obstacle == "") null else obstacle,
                                                UserInfo.USER_ID!!,
                                                UserInfo.USER_NAME!!
                                            )
                                        }

                                        lifecycleScope.launch {
                                            delay(600)
                                            rdoToDb(
                                                "${formId}_rdo_DB_3",
                                                if (operation == "") null else operation,
                                                UserInfo.USER_ID!!,
                                                UserInfo.USER_NAME!!
                                            )
                                        }

                                        lifecycleScope.launch {
                                            delay(700)
                                            rdoToDb(
                                                "${formId}_rdo_DB_4",
                                                if (water == "") null else water,
                                                UserInfo.USER_ID!!,
                                                UserInfo.USER_NAME!!
                                            )
                                        }

                                        lifecycleScope.launch {
                                            delay(1000)
                                            rdoToDb(
                                                "${formId}_rdo_DB_5",
                                                if (judgement == "") null else judgement,
                                                UserInfo.USER_ID!!,
                                                UserInfo.USER_NAME!!
                                            )
                                        }
                                    }
                                }
                            } else if (docNo == "표준화학-7105") {
                                qrData = qrData.substring(qrData.indexOf(",") + 1)
                                var formId = getFormIdByData("($qrData)")

                                if (formId == null) {
                                    formId = getFormIdByData(qrData)
                                }

                                if (formId != null) {
                                    sendToViewer("setHighlight", formId)

                                    setEnableByTag(formId)

                                    val regex = Regex("_lab_(\\d+)")

                                    val matchResult = regex.find(formId)
                                    if (matchResult != null) {
                                        val (pageNumber) = matchResult.destructured

                                        val pageItems = mutableMapOf<Int, String>()

                                        for (itemNumber in 1..12) {
                                            if (disable7105Items.containsKey(pageNumber.toInt()) && disable7105Items[pageNumber.toInt()]!!.contains(
                                                    itemNumber
                                                )
                                            ) {
                                                continue
                                            }

                                            val key = "${formId}_$itemNumber"
                                            val value = getFormDataById(key)

                                            if (value?.isNotEmpty() == true) {
                                                pageItems[itemNumber] = value
                                            }
                                        }

                                        val dialogFragment = Check7105Fragment(
                                            formId,
                                            pageNumber.toInt(),
                                            disable7105Items,
                                            pageItems
                                        )
                                        dialogFragment.show(
                                            parentFragmentManager,
                                            "7105DialogFragment"
                                        )

                                        (activity as? MasterActivity)?.hideLoading()

                                        parentFragmentManager.setFragmentResultListener(
                                            "7105Key",
                                            this
                                        ) { key, bundle ->
                                            val formId = bundle.getString("form_id")
                                            val value = bundle.getString("value")

                                            if (formId != null && value != null) {
                                                setFormCallShim(topViewer!!, formId, value)
                                                didChange = true
                                            }
                                        }
                                    } else {
                                        showMessageDialog(
                                            requireContext(),
                                            "QR 코드 오류",
                                            "규칙 위배된 QR 코드입니다."
                                        )
                                    }

                                    lifecycleScope.launch {
                                        delay(5000)
                                        sendToViewer("removeHighlight", formId)
                                    }
                                }
                            } else {
                                Toast.makeText(
                                    requireActivity(),
                                    "등록되지 않은 QR 코드 체계 입니다.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } else {
                        Toast.makeText(requireActivity(), "인식된 QR 코드가 없습니다.", Toast.LENGTH_SHORT)
                            .show()
                    }
                } catch (e: Exception) {
                    showMessageDialog(
                        requireContext(),
                        "QR 코드 인식 오류",
                        "시스템 관리자에게 QR 코드 인식 오류를 문의하세요. 코드A : ${intentResult.contents}"
                    )
                }
            } else {
                Toast.makeText(requireActivity(), "QR 코드 인식을 실패했습니다.", Toast.LENGTH_SHORT).show()
            }
        }

    private fun showChatSheet() {
        val fragmentManager = parentFragmentManager
        val existingFragment = fragmentManager.findFragmentByTag("MessageBottomSheet")
        if (existingFragment == null) {
            viewModel.clearUnreadCount(roomId)
            val messageBottomSheet = MessageBottomSheet.newInstance(roomId)
            messageBottomSheet.setCommunicator(this)
            didShowChatSheet = true
            messageBottomSheet.show(fragmentManager, "MessageBottomSheet")
        }
    }

    private fun syncMode(isSync: Boolean) {
        try {
            requireActivity().runOnUiThread {
                val progressBar = view?.findViewById<ProgressBar>(R.id.progressBar)
                val btnSync = view?.findViewById<ImageButton>(R.id.btnSync)
                val btnUser = view?.findViewById<ImageButton>(R.id.btnUser)
                val btnFabChat = view?.findViewById<RelativeLayout>(R.id.btnFabChat)

                if (isSync) {
                    val badgeUserCount = badgeUser.text.toString().toIntOrNull()

                    if (badgeUserCount != null && badgeUserCount > 0) {
                        badgeUser.visibility = View.VISIBLE
                    }

                    progressBar?.visibility = View.GONE
                    btnUser?.visibility = View.VISIBLE
                    btnFabChat?.visibility = View.VISIBLE

                    if (UserInfo.USER_ID == masterId) {
                        btnSync?.visibility = View.GONE
                    } else {
                        btnSync?.visibility = View.VISIBLE
                    }
                } else {
                    badgeUser.visibility = View.GONE
                    userRecyclerView.visibility = View.GONE

                    progressBar?.visibility = View.VISIBLE
                    btnSync?.visibility = View.GONE
                    btnUser?.visibility = View.GONE
                    btnFabChat?.visibility = View.GONE
                }
            }
        } catch (e: Exception) {
            Log.d("DAON ws", "syncMode: ${e.message}")
        }
    }

    fun addMessage(message: ChatMessage) {
        requireActivity().runOnUiThread {
            viewModel.addMessage(roomId, message, didShowChatSheet)
        }
    }

    override fun dismiss() {
        didShowChatSheet = false
    }

    override fun sendMessage(message: String) {
        Log.e("DAON ws", "sendMessage: $message")

        try {
            val currentTime =
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

            val data = """
                            {
                                "roomId": "$roomId",
                                "type": "chat",
                                "value": {
                                    "senderDept": "${UserInfo.DEPT_NM}",
                                    "senderId": "${UserInfo.USER_ID}",
                                    "senderName": "${UserInfo.USER_NAME}",
                                    "message": "${message.replace("\n", "<br>")}",
                                    "createdAt": "$currentTime"
                                }
                            }
                        """.trimIndent()
            Log.d("websocket", data)
            webSocket?.send(data)
        } catch (e: Exception) {
            Log.e("DAON ws", "sendMessage: ${e.message}")
        }
    }

    override fun onMessageReceived(message: String) {
        try {
            Log.e("DAON ws", "onMessageReceived: $message")

            if (message == "PING") {
                return
            }

            val json = JSONObject(message)

            if (json.getString("roomId") == roomId) {
                requireActivity().runOnUiThread {
                    val msgType = json.getString("type")

                    Log.e("DAON ws", "msgType: $msgType")

                    if (msgType == "chat") {
                        try {
                            val msgData = json.getJSONObject("value")

                            val senderDept = msgData.getString("senderDept")
                            val senderId = msgData.getString("senderId")
                            val senderName = msgData.getString("senderName")
                            val chatMessage = msgData.getString("message").replace("<br>", "\n")
                            val createdAt = msgData.getString("createdAt")

                            addMessage(
                                ChatMessage(
                                    chatMessage,
                                    MessageType.USER,
                                    createdAt,
                                    senderDept,
                                    senderId,
                                    senderName
                                )
                            )
                        } catch (ee: Exception) {
                            Log.e("DAON ws", "chat error : ${ee.toString()}")
                        }
                    } else if (msgType == "request") {
                        Log.e("DAON ws", "USER_ID: ${UserInfo.USER_ID}")

                        if (UserInfo.USER_ID == masterId) {
                            try {
                                val msgData = json.getJSONObject("value")

                                val ip = msgData.getString("ip")
                                val port = msgData.getString("port")


                                val jsonReport =
                                    topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT")

                                val jsonArray = JSONArray(jsonReport)

                                val newObject = JSONObject()

                                for (i in 0 until jsonArray.length()) {
                                    val jsonObject = jsonArray.getJSONObject(i)
                                    val inputObject = jsonObject.getJSONObject("Input")

                                    for (key in inputObject.keys()) {
                                        val value = inputObject.getString(key)
                                        newObject.put(key, value)
                                    }
                                }

                                val inputJson = newObject.toString()

                                val memo = topViewer?.GetInformation("MEMO_DATA")
                                val page =
                                    topViewer?.GetInformation("CURRENT_PAGE")?.toIntOrNull() ?: 1

                                val data = """
                                {
                                    "roomId": "$roomId",
                                    "type": "response",
                                    "value": {
                                        "ip": "$ip",
                                        "port": $port,
                                        "data": {
                                            "document": $inputJson,
                                            "draw": "$memo",
                                            "page": "$page"
                                        }
                                    }
                                }
                            """.trimIndent()
                                Log.d("websocket", data)
                                webSocket?.send(data)

                                Toast.makeText(
                                    requireContext(),
                                    "최신 데이터 요청을 처리했습니다.",
                                    Toast.LENGTH_SHORT
                                )
                                    .show()

                            } catch (e: Exception) {
                                Toast.makeText(
                                    requireContext(),
                                    "최신 데이터 요청 응답 실패",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                    } else if (msgType == "response") {
                        try {
                            val msgData = json.getJSONObject("value")
                            val document = msgData.getJSONObject("document")
                            val draw = msgData.getString("draw")
                            val page = msgData.getString("page")

                            for (key in document.keys()) {
                                val value = document.getString(key)
                                val reportCount =
                                    (topViewer?.GetInformation("REPORT_COUNT"))?.toIntOrNull() ?: 0

                                val jsonData = "{ \"${key}\": \"${value}\" }"

                                for (i in 0 until reportCount) {
                                    topViewer?.Document()
                                        ?.TriggerExternalEventByDocIndex(
                                            i,
                                            "call_shim_f_setvalues",
                                            jsonData,
                                            ""
                                        )
                                }
                            }

                            topViewer?.Script("memo_data=${draw}")
                            topViewer?.Script("movepage=${page}")

                            Toast.makeText(
                                requireContext(),
                                "최신 데이터를 반영 하였습니다.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } catch (e: Exception) {
                            Toast.makeText(requireContext(), "최신 데이터 반영 실패", Toast.LENGTH_SHORT)
                                .show()
                        }
                    } else if (msgType == "broadcast" || msgType == "broadcastAll") {
                        val msgData = json.getJSONObject("value")

                        val event = msgData.getString("event")

                        if (followPage?.isChecked == true && event == "movePage") {
                            val page = msgData.getString("page")
                            topViewer?.Script("movepage=${page}")
                        } else if (event == "setForm") {

                            val formId = msgData.getString("formId")
                            val value = msgData.getString("value")

                            val reportCount =
                                (topViewer?.GetInformation("REPORT_COUNT"))?.toIntOrNull() ?: 0

                            val jsonData = "{ \"${formId}\": \"${value}\" }"

                            for (i in 0 until reportCount) {
                                topViewer?.Document()
                                    ?.TriggerExternalEventByDocIndex(
                                        i,
                                        "call_shim_f_setvalues",
                                        jsonData,
                                        ""
                                    )
                            }
                        } else if (event == "commentDraw") {
                            var memo = msgData.getString("memo")
                            memo = updateMemoDataUrl(memo)

                            val page = topViewer?.GetInformation("CURRENT_PAGE")?.toIntOrNull() ?: 1
                            topViewer?.Script("memo_data=${memo}")
                            topViewer?.Script("movepage=${page}")
                        }
                    } else if (msgType == "clientList") {
                        val users = json.getJSONArray("users")

                        userList.clear()

                        for (i in 0 until users.length()) {
                            val user = users.getJSONObject(i)

                            val userId = user.getString("USER_ID")

                            val ty = ""

                            userList.add(
                                SocketUser(
                                    userId,
                                    user.getString("USER_NAME"),
                                    user.getString("DEPT_NM"),
                                    ty
                                )
                            )
                        }

                        badgeUser.visibility = View.VISIBLE
                        badgeUser.text = userList.size.toString()

                        userCount = userList.size

                        userAdapter = UserAdapter(userList)
                        userRecyclerView.adapter = userAdapter
                    }
                }
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "웹소켓 예외 발생 - ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupBadges() {
        badgeChat.text = (viewModel.getUnreadCountForRoom(roomId).value ?: 0).toString()
        badgeChat.visibility = if ((viewModel.getUnreadCountForRoom(roomId).value
                ?: 0) > 0
        ) View.VISIBLE else View.GONE

        badgeUser.text = userCount.toString()
        badgeUser.visibility = View.VISIBLE
    }

    private fun startWebSocket() {
        if (readOnly) {
            return
        }

        val fullUrl = "ws://$wsUrl"

        try {
            val client = OkHttpClient()
            val request = Request.Builder().url(fullUrl).build()
            val listener = AndornotWebSocketListener(
                eventHandler = this,
                coroutineScope = CoroutineScope(Dispatchers.IO),
                createWebSocket = { startWebSocket() },
                tstUnqKyVal = roomId,
                syncMode = { syncMode(it) }
            )
            webSocket = client.newWebSocket(request, listener)
        } catch (_: Exception) {
        }
    }

    fun sendToViewer(arg1: String = "", arg2: String = "", arg3: String = "", arg4: String = "") {
        topViewer?.Document()?.TriggerExternalEvent(arg1, arg2, arg3, arg4)
    }

    private fun setDisable7105Items() {
        disable7105Items.clear()
        disable7105Items[1] = arrayOf(1, 5, 9, 12)
        disable7105Items[2] = arrayOf(1, 5, 9, 12)
        disable7105Items[3] = arrayOf(1, 5, 9, 12)
        disable7105Items[4] = arrayOf(1, 5, 9, 12)
        disable7105Items[5] = arrayOf(2, 4, 5)
        disable7105Items[6] = arrayOf(2, 4, 5)
        disable7105Items[7] = arrayOf(2, 4, 5)
        disable7105Items[8] = arrayOf(2, 4, 5)
        disable7105Items[9] = arrayOf(2, 4, 5)
        disable7105Items[10] = arrayOf(2, 4, 5)
        disable7105Items[11] = arrayOf(2, 4, 5)
        disable7105Items[12] = arrayOf(2, 4, 5)
        disable7105Items[13] = arrayOf(2, 4, 5)
        disable7105Items[14] = arrayOf(2, 4, 5)
        disable7105Items[15] = arrayOf(2, 4, 5)
        disable7105Items[16] = arrayOf(2, 4, 5)
        disable7105Items[17] = arrayOf(2, 4, 5)
        disable7105Items[18] = arrayOf(2, 4, 5)
        disable7105Items[19] = arrayOf(2, 4, 5)
        disable7105Items[20] = arrayOf(2, 4, 5)
        disable7105Items[21] = arrayOf(2, 4, 5)
        disable7105Items[22] = arrayOf(2, 4, 5)
        disable7105Items[23] = arrayOf(2, 4, 5)
        disable7105Items[24] = arrayOf(2, 3, 4, 5, 9)
        disable7105Items[25] = arrayOf(2, 3, 4, 5, 9)
        disable7105Items[26] = arrayOf(2, 4, 5)
        disable7105Items[27] = arrayOf(2, 4, 5)
        disable7105Items[28] = arrayOf(2, 4, 5)
        disable7105Items[29] = arrayOf(2, 4, 5)
        disable7105Items[30] = arrayOf(2, 4, 5)
        disable7105Items[31] = arrayOf(2, 4, 5)
        disable7105Items[32] = arrayOf(2, 4, 5)
        disable7105Items[33] = arrayOf(2, 4, 5)
        disable7105Items[34] = arrayOf(1, 5, 6, 8, 9, 12)
    }

    override fun onDestroyView() {
        super.onDestroyView()

        try {
            topViewer?.dispose()
            parent_layout?.removeAllViews()

            if (webSocket != null) {
                webSocket?.close(1000, null)
            }
        } catch (e: Exception) {
            Log.e("DAON ", "onDestroyView 에서 자원해제 실패: ${e.message}")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        activityStartTime = SystemClock.elapsedRealtime()

        parentTag = arguments?.getString("tag")
        isLeft = arguments?.getBoolean("isLeft") ?: false
        isFirst = arguments?.getBoolean("isFirst") ?: false
        TST_UNQ_KY_VAL = arguments?.getInt("TST_UNQ_KY_VAL") ?: -1

        readOnly = arguments?.getBoolean("readOnly") ?: false
        roomId = "DOC$TST_UNQ_KY_VAL"
        masterId = UserInfo.USER_ID ?: ""

        title = arguments?.getString("title") ?: ""

        PRSTS_CFY = arguments?.getString("PRSTS_CFY") ?: ""
        atctCfy = arguments?.getString("atctCtfy") ?: ""
        procedureFileList =
            arguments?.getStringArrayList("fileNames")?.toMutableList() ?: mutableListOf()
        formFileList =
            arguments?.getStringArrayList("formFiles")?.toMutableList() ?: mutableListOf()

        PRCDOC_NO = arguments?.getString("PRCDOC_NO") ?: ""
        DOC_TYP = arguments?.getString("DOC_TYP") ?: ""
        DOC_PART_NO = arguments?.getString("DOC_PART_NO") ?: ""
        ATCT_NM = arguments?.getString("ATCT_NM") ?: ""

        (activity as? MasterActivity)?.setMasterButtonListener(this)

        setDisable7105Items()

        TabStatusManager.getElementByParentTag(parentTag ?: "")?.let { tabStatus ->
            TabStatusManager.setElement(
                parentTag ?: "",
                isLeft, null, tabStatus.formType
            )
        }

        lifecycleScope.launch {
            viewModel.refreshChat(roomId)
        }

        return inflater.inflate(
            if (isPhone) R.layout.fragment_viewer_check_phone else R.layout.fragment_viewer_check,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        badgeUser = view.findViewById(R.id.badgeUser)
        badgeChat = view.findViewById(R.id.badgeChat)

        val btnFabChat: RelativeLayout = view.findViewById(R.id.btnFabChat)
        val btnUser: ImageButton = view.findViewById(R.id.btnUser)
        val btnSync = view.findViewById<View>(R.id.btnSync) as ImageButton
        val btnFollowPage = view.findViewById<View>(R.id.btnFollowPage) as ImageView

        followPage = view.findViewById<View>(R.id.followPage) as MaterialCheckBox

        if (followPage?.visibility == View.VISIBLE) {
            followPage?.setOnCheckedChangeListener { buttonView, isChecked ->
                if (isChecked) {
                    Toast.makeText(requireContext(), "페이지 동기화 활성화", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "페이지 동기화 비활성화", Toast.LENGTH_SHORT).show()
                }
            }
        }

        activityStartTime = SystemClock.elapsedRealtime()

        txtPageNo = view.findViewById(R.id.txtPageNo)
        btnQrScan = view.findViewById(R.id.btnQrScan)

        if (atctCfy == "SHOWER" || PRCDOC_NO == "주기-3691D" || PRCDOC_NO == "화학지침-7581-01" || PRCDOC_NO == "표준화학-7105") {
            btnQrScan.visibility = View.VISIBLE
        } else {
            btnQrScan.visibility = View.GONE
        }

        showDocument()

        if (PRSTS_CFY == "C") {
            btnFabChat.visibility = View.GONE
            btnUser.visibility = View.GONE
            btnSync.visibility = View.GONE

            badgeUser.visibility = View.GONE
            badgeChat.visibility = View.GONE

            followPage?.visibility = View.GONE
            btnFollowPage.visibility = View.GONE

            val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
            progressBar.visibility = View.GONE

            (activity as? MasterActivity)?.setMenuOff(isLeft)

        } else {
            setupBadges()

            btnFabChat.setOnClickListener {
                showChatSheet()
            }

            viewModel.getUnreadCountForRoom(roomId).observe(viewLifecycleOwner, Observer { count ->
                requireActivity().runOnUiThread {
                    badgeChat.text = count.toString()
                    badgeChat.visibility = if (count > 0) View.VISIBLE else View.GONE
                }
            })

            userRecyclerView = view.findViewById(R.id.userRecyclerView)
            userRecyclerView.layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)

            userAdapter = UserAdapter(userList)
            userRecyclerView.adapter = userAdapter

            btnUser.setOnClickListener { v: View? ->
                if (userRecyclerView.visibility == View.GONE) {
                    userRecyclerView.visibility = View.VISIBLE
                } else {
                    userRecyclerView.visibility = View.GONE
                }
            }

            btnSync.setOnClickListener {
                val message = """
                            {
                                "roomId": "$roomId",
                                "type": "request"
                            }
                        """.trimIndent()

                try {
                    Log.d("websocket", message)
                    webSocket?.send(message)
                    Log.d("DAON ws", message)
                } catch (e: Exception) {
                    Log.e("DAON ws", "error: ${e.message}")
                }
            }

            if (UserInfo.USER_ID == masterId) {
                followPage?.visibility = View.GONE
                btnFollowPage.visibility = View.GONE
            }

            btnFollowPage.setOnClickListener {
                followPage?.isChecked = !(followPage?.isChecked ?: false)
            }

            startWebSocket()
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

        btnQrScan.setOnClickListener {
            val intentIntegrator = IntentIntegrator(requireActivity())

            intentIntegrator.setPrompt("QR코드 자동 인식 10초간 대기중")
            intentIntegrator.setOrientationLocked(false)
            intentIntegrator.setBeepEnabled(true)
            intentIntegrator.setTimeout(10000)
            activityResult.launch(intentIntegrator.createScanIntent())
        }

        val btnTodayCheck = view.findViewById<View>(R.id.btnTodayCheck) as ImageButton

        if (PRCDOC_NO == "주기-3691O") {
            btnTodayCheck.visibility = View.VISIBLE
            btnTodayCheck.setOnClickListener {
                (activity as? MasterActivity)?.showLoading()

                val json = topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT") ?: ""

                val dialogFragment = Check3691OFragment(json)
                dialogFragment.show(parentFragmentManager, "CustomDialogFragment")

                (activity as? MasterActivity)?.hideLoading()

                parentFragmentManager.setFragmentResultListener(
                    "3691OKey",
                    this
                ) { key, bundle ->
                    val classification = bundle.getString("classification")
                    val subcategory = bundle.getString("subcategory")
                    val itemName = bundle.getString("item_name")
                    val formId = bundle.getString("form_id")
                    val value = bundle.getString("value")

                    if (formId != null && value != null) {
                        setFormCallShim(topViewer!!, formId, value)
                        didChange = true
                    }
                }
            }
        } else if (PRCDOC_NO == "표준화학-7103") {
            btnTodayCheck.visibility = View.VISIBLE
            btnTodayCheck.setOnClickListener {
                val items = mutableListOf<MutableList<Element>>()

                (activity as? MasterActivity)?.showLoading()

                for (i in 0..30) {
                    items.add(get7103Items(i))
                }

                try {
                    val json = topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT") ?: "[]"

                    val jsonArray = JSONArray(json)

                    for (i in 0 until jsonArray.length()) {
                        val jsonObject = jsonArray.getJSONObject(i)
                        val inputObject = jsonObject.getJSONObject("Input")

                        items.forEachIndexed { index, element ->
                            element.forEach { e ->
                                if (inputObject.has(e.formId)) {
                                    e.value = inputObject.getString(e.formId)
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("DAON ", "get7103Items error: ${e.message}")
                }

                val dialogFragment = Check7103Fragment()

                try {
                    val bundle = Bundle()
                    bundle.putSerializable("items", items as ArrayList<MutableList<Element>>)
                    dialogFragment.arguments = bundle

                    dialogFragment.show(parentFragmentManager, "7103Dialog")
                } catch (e: Exception) {
                    Log.e("DAON ", "7103Dialog error: ${e.message}")
                    Toast.makeText(
                        requireContext(),
                        "데이터 직렬화를 실패하여 일일점검 화면을 호출할 수 없습니다.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                (activity as? MasterActivity)?.hideLoading()

                parentFragmentManager.setFragmentResultListener(
                    "7103Key",
                    this
                ) { key, bundle ->
                    val formId = bundle.getString("form_id")
                    val value = bundle.getString("value")

                    if (formId != null && value != null) {
                        setFormCallShim(topViewer!!, formId, value)
                        didChange = true
                    }

                }
            }
        } else if (PRCDOC_NO == "안전보건-1304" && ATCT_NM.contains("가스시설 일상점검표")) {
            btnTodayCheck.visibility = View.VISIBLE
            btnTodayCheck.setOnClickListener {
                val items = mutableListOf<MutableList<Element>>()

                (activity as? MasterActivity)?.showLoading()

                for (i in 0..30) {
                    items.add(get1304OXItems(i))
                }

                try {
                    val json = topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT") ?: "[]"

                    val jsonArray = JSONArray(json)

                    for (i in 0 until jsonArray.length()) {
                        val jsonObject = jsonArray.getJSONObject(i)
                        val inputObject = jsonObject.getJSONObject("Input")

                        items.forEachIndexed { index, element ->
                            element.forEach { e ->
                                if (inputObject.has(e.formId)) {
                                    e.value = inputObject.getString(e.formId)
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("DAON ", "get1304OXItems error: ${e.message}")
                }

                val dialogFragment = Check1304OXFragment()

                try {
                    val bundle = Bundle()
                    bundle.putSerializable("items", items as ArrayList<MutableList<Element>>)
                    dialogFragment.arguments = bundle

                    dialogFragment.show(parentFragmentManager, "1304OXDialog")
                } catch (e: Exception) {
                    Log.e("DAON ", "1304OXDialog error: ${e.message}")
                    Toast.makeText(
                        requireContext(),
                        "데이터 직렬화를 실패하여 일일점검 화면을 호출할 수 없습니다.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                (activity as? MasterActivity)?.hideLoading()

                parentFragmentManager.setFragmentResultListener(
                    "1304OXKey",
                    this
                ) { key, bundle ->
                    val formId = bundle.getString("form_id")
                    val value = bundle.getString("value")

                    if (formId != null && value != null) {
                        setFormCallShim(topViewer!!, formId, value)
                        didChange = true
                    }

                }
            }
        } else if (PRCDOC_NO == "안전보건-1313" && (
                    ATCT_NM.contains("다빈도 지적사항") ||
                            ATCT_NM.contains("수력/양수") ||
                            ATCT_NM.contains("자재운반") ||
                            ATCT_NM.contains("정리정돈") ||
                            ATCT_NM.contains("통로")
                    )
        ) {
            btnTodayCheck.visibility = View.VISIBLE
            btnTodayCheck.setOnClickListener {
                (activity as? MasterActivity)?.showLoading()

                var keyType = ""
                var prefixFormId = ""
                var startNumber = 1
                var endNumber = 1

                if (ATCT_NM.contains("다빈도 지적사항")) {
                    keyType = "다빈도 지적사항"
                    prefixFormId = "A080100010_lab_"
                    endNumber = 8
                } else if (ATCT_NM.contains("수력/양수")) {
                    keyType = "수력/양수"
                    prefixFormId = "A080100010_lab_"
                    endNumber = 10
                } else if (ATCT_NM.contains("자재운반")) {
                    keyType = "자재운반"
                    prefixFormId = "A080100009_lab_"
                    endNumber = 10
                } else if (ATCT_NM.contains("정리정돈")) {
                    keyType = "정리정돈"
                    prefixFormId = "A080100001_lab_"
                    endNumber = 19
                } else if (ATCT_NM.contains("통로")) {
                    keyType = "통로"
                    prefixFormId = "A080100002_lab_"
                    endNumber = 13
                }

                val dialogFragment =
                    Check1313OXFragment(
                        keyType,
                        get1313OXItems(prefixFormId, startNumber, endNumber)
                    )

                dialogFragment.show(parentFragmentManager, "1313OXDialog")

                (activity as? MasterActivity)?.hideLoading()

                parentFragmentManager.setFragmentResultListener(
                    "1313OXKey",
                    this
                ) { key, bundle ->
                    val formId = bundle.getString("form_id")
                    val value = bundle.getString("value")

                    if (formId != null && value != null) {
                        setFormCallShim(topViewer!!, formId, value)
                        didChange = true
                    }

                }
            }
        } else if (PRCDOC_NO == "안전보건-1315" && (
                    ATCT_NM.contains("가스용접장치") ||
                            ATCT_NM.contains("고소작업대(시저형)") ||
                            ATCT_NM.contains("고속절단기") ||
                            ATCT_NM.contains("공기압축기") ||
                            ATCT_NM.contains("공작기계(드릴)") ||
                            ATCT_NM.contains("공작기계(선반)") ||
                            ATCT_NM.contains("공작기계(평삭_형삭_밀링기)") ||
                            ATCT_NM.contains("목재가공용기계(둥근톱)") ||
                            ATCT_NM.contains("보일러") ||
                            ATCT_NM.contains("연삭기") ||
                            ATCT_NM.contains("예초기") ||
                            ATCT_NM.contains("컨베이어") ||
                            ATCT_NM.contains("크레인/호이스트")
                    )
        ) {
            // 가스용접장치 : A080900013_tbx_1 ~ A080900013_tbx_17
            // 고소작업대(시저형) : A080900001_tbx_1 ~ A080900001_tbx_11
            // 고속절단기 : A080900009_tbx_1 ~ A080900009_tbx_7
            // 공기압축기 : A080900010_tbx_1 ~ A080900010_tbx_15
            // 공작기계(드릴) : A080900004_tbx_1 ~ A080900004_tbx_12
            // 공작기계(선반) :  A080900003_tbx_1 ~ A080900003_tbx_9
            // 공작기계(평삭_형삭_밀링기) : A080900005_tbx_1 ~ A080900005_tbx_11
            // 목재가공용기계(둥근톱) : A080900007_tbx_1 ~ A080900007_tbx_11
            // 보일러 : A080900011_lab_1 ~ A080900011_lab_17 (***)
            // 연삭기 : A080900006_tbx_1 ~ A080900006_tbx_11
            // 예초기 : A080900012_tbx_1 ~ A080900012_tbx_10
            // 컨베이어 : A080900008_tbx_1 ~ A080900008_tbx_12
            // 크레인/호이스트 : A080900002_tbx_1 ~ A080900002_tbx_13
            btnTodayCheck.visibility = View.VISIBLE
            btnTodayCheck.setOnClickListener {
                (activity as? MasterActivity)?.showLoading()

                var keyType = ""
                var prefixFormId = ""
                var startNumber = 1
                var endNumber = 1

                if (ATCT_NM.contains("가스용접장치")) {
                    keyType = "가스용접장치"
                    prefixFormId = "A080900013_tbx_"
                    endNumber = 17
                } else if (ATCT_NM.contains("고소작업대(시저형)")) {
                    keyType = "고소작업대(시저형)"
                    prefixFormId = "A080900001_tbx_"
                    endNumber = 11
                } else if (ATCT_NM.contains("고속절단기")) {
                    keyType = "고속절단기"
                    prefixFormId = "A080900009_tbx_"
                    endNumber = 7
                } else if (ATCT_NM.contains("공기압축기")) {
                    keyType = "공기압축기"
                    prefixFormId = "A080900010_tbx_"
                    endNumber = 15
                } else if (ATCT_NM.contains("공작기계(드릴)")) {
                    keyType = "공작기계(드릴)"
                    prefixFormId = "A080900004_tbx_"
                    endNumber = 12
                } else if (ATCT_NM.contains("공작기계(선반)")) {
                    keyType = "공작기계(선반)"
                    prefixFormId = "A080900003_tbx_"
                    endNumber = 9
                } else if (ATCT_NM.contains("공작기계(평삭_형삭_밀링기)")) {
                    keyType = "공작기계(평삭_형삭_밀링기)"
                    prefixFormId = "A080900005_tbx_"
                    endNumber = 11
                } else if (ATCT_NM.contains("목재가공용기계(둥근톱)")) {
                    keyType = "목재가공용기계(둥근톱)"
                    prefixFormId = "A080900007_tbx_"
                    endNumber = 11
                } else if (ATCT_NM.contains("보일러")) {
                    keyType = "보일러"
                    prefixFormId = "A080900011_lab_"
                    endNumber = 17
                } else if (ATCT_NM.contains("연삭기")) {
                    keyType = "연삭기"
                    prefixFormId = "A080900006_tbx_"
                    endNumber = 11
                } else if (ATCT_NM.contains("예초기")) {
                    keyType = "예초기"
                    prefixFormId = "A080900012_tbx_"
                    endNumber = 10
                } else if (ATCT_NM.contains("컨베이어")) {
                    keyType = "컨베이어"
                    prefixFormId = "A080900008_tbx_"
                    endNumber = 12
                } else if (ATCT_NM.contains("크레인/호이스트")) {
                    keyType = "크레인/호이스트"
                    prefixFormId = "A080900002_tbx_"
                    endNumber = 13
                }

                val dialogFragment =
                    Check1315OXFragment(
                        keyType,
                        get1315OXItems(prefixFormId, startNumber, endNumber)
                    )

                dialogFragment.show(parentFragmentManager, "1315OXDialog")

                (activity as? MasterActivity)?.hideLoading()

                parentFragmentManager.setFragmentResultListener(
                    "1315OXKey",
                    this
                ) { key, bundle ->
                    val formId = bundle.getString("form_id")
                    val value = bundle.getString("value")

                    if (formId != null && value != null) {
                        setFormCallShim(topViewer!!, formId, value)
                        didChange = true
                    }

                }
            }
        }
    }

    private fun get7103Items(index: Int): MutableList<Element> {
        // A080800_001_tbx_4 ~ A080800_001_tbx_10은 헤더
        // A080800_001_lab_1 ~ A080800_001_lab_63은 값
        val labType = getFormDataById("A080900001_lab_TYPE") ?: ""

        val items = mutableListOf<Element>()

        if (labType == "교대근무용") {
            for (i in 0..11) {
                if (i == 7 || i == 8) {
                    continue
                }

                var title = "";

                when (i) {
                    0 -> title = "출입구"
                    1 -> title = "보호장구"
                    2 -> title = "온도"
                    3 -> title = "습도"
                    4 -> title = "세안/샤워"
                    5 -> title = "후드"
                    6 -> title = "시약장"
                    9 -> title = "전기/소방"
                    10 -> title = "가스"
                    11 -> title = "퇴실점검"
                }

                val formId = "A080900001_lab_${index + 1 + (i * 31)}"

                items.add(
                    Element(
                        title,
                        formId,
                        ""
                    )
                )
            }
        } else {
            for (i in 0..10) {
                if (i == 7) {
                    continue
                }

                var title = "";

                when (i) {
                    0 -> title = "출입구"
                    1 -> title = "보호장구"
                    2 -> title = "온도"
                    3 -> title = "습도"
                    4 -> title = "세안/샤워"
                    5 -> title = "후드"
                    6 -> title = "시약장"
                    8 -> title = "전기/소방"
                    9 -> title = "가스"
                    10 -> title = "퇴실점검"
                }

                val formId = "A080900001_lab_${index + 1 + (i * 31)}"

                items.add(
                    Element(
                        title,
                        formId,
                        ""
                    )
                )
            }
        }


        return items
    }

    private fun get1313OXItems(
        prefixFormId: String,
        startNumber: Int,
        endNumber: Int
    ): Map<Int, String> {
        val items: MutableMap<Int, String> = mutableMapOf()

        val json = topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT") ?: "[]"
        val jsonArray = JSONArray(json)

        for (no in startNumber..endNumber) {
            val formId = "${prefixFormId}${no}"

            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val inputObject = jsonObject.getJSONObject("Input")

                if (inputObject.has(formId)) {
                    items[no] = inputObject.optString(formId, "")
                } else {
                    items[no] = ""
                }
            }
        }

        return items
    }

    private fun get1315OXItems(
        prefixFormId: String,
        startNumber: Int,
        endNumber: Int
    ): Map<Int, String> {
        val items: MutableMap<Int, String> = mutableMapOf()

        val json = topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT") ?: "[]"
        val jsonArray = JSONArray(json)

        for (no in startNumber..endNumber) {
            val formId = "${prefixFormId}${no}"

            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val inputObject = jsonObject.getJSONObject("Input")

                if (inputObject.has(formId)) {
                    items[no] = inputObject.optString(formId, "")
                } else {
                    items[no] = ""
                }
            }
        }

        return items
    }

    private fun get1304OXItems(index: Int): MutableList<Element> {
        // A080100001_tbx_7, A080100001_tbx_16, A080100001_tbx_25, A080100001_tbx_34, ..., A080100001_tbx_277
        val items = mutableListOf<Element>()

        for (i in 7..14) {

            var title = "";

            when (i) {
                7 -> title = "누설"
                8 -> title = "부식"
                9 -> title = "안전캡 사용"
                10 -> title = "통상상태"
                11 -> title = "소화기 비치"
                12 -> title = "전도방지"
                13 -> title = "작업중 안전조치"
                14 -> title = "인화물질 존재"
            }

            val formId = "A080100001_tbx_${i + (index * 9)}"

            items.add(
                Element(
                    title,
                    formId,
                    ""
                )
            )
        }

        return items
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

    override fun onFme1ClickHandler(isLeft: Boolean) {
        super.onFme1ClickHandler(isLeft)

        // 표준운영-9039에서 사용하는 기능
        if (PRCDOC_NO == "표준운영-9039") {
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

            // 총 페이지 수
            val pageCount = topViewer?.GetInformation("TOTAL_PAGE")?.toIntOrNull() ?: 0

            Log.d("DAON pageCount", pageCount.toString())

            procedureFileList.clear()
            procedureFileList.add("${now}.ozd")

            if (pageCount == 1)
                procedureFileList.add(formFileList[1])
            else if (pageCount > 1) {
                procedureFileList.add(formFileList[2])
            }

            showDocument()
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
        builder.setView(dialogView)  // 커스텀 뷰 설정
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
            Log.d("DAON isLeft", "different")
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
        val divRequestBody = "UPDATE".toRequestBody("text/plain".toMediaTypeOrNull())
        val classRequestBody = "FRM".toRequestBody("text/plain".toMediaTypeOrNull())
        val unqIdRequestBody = "".toRequestBody("text/plain".toMediaTypeOrNull())
        val regPrIdRequestBody =
            UserInfo.USER_ID!!.toRequestBody("text/plain".toMediaTypeOrNull())
        val regPrNmRequestBody =
            UserInfo.USER_NAME!!.toRequestBody("text/plain".toMediaTypeOrNull())
        val userIdRequestBody =
            UserInfo.USER_ID!!.toRequestBody("text/plain".toMediaTypeOrNull())

        lifecycleScope.launch {
            try {
                // 서비스 호출
                if (PRCDOC_NO == "표준운영-9039") {
                    val response = service.uploadFile9039(
                        tstUnqKyValRequestBody,
                        divRequestBody,
                        classRequestBody,
                        regPrIdRequestBody,
                        regPrNmRequestBody,
                        unqIdRequestBody,
                        eCapTitle.toRequestBody("text/plain".toMediaTypeOrNull()),
                        eCapContent.toRequestBody("text/plain".toMediaTypeOrNull()),
                        userIdRequestBody,
                        body
                    )

                    didChange = false

                    showMessageDialog(
                        requireActivity(),
                        null,
                        saveComplete
                    )
                } else {
                    val response = service.uploadFile(
                        tstUnqKyValRequestBody,
                        divRequestBody,
                        classRequestBody,
                        regPrIdRequestBody,
                        regPrNmRequestBody,
                        unqIdRequestBody,
                        eCapTitle.toRequestBody("text/plain".toMediaTypeOrNull()),
                        eCapContent.toRequestBody("text/plain".toMediaTypeOrNull()),
                        userIdRequestBody,
                        body
                    )

                    didChange = false

                    showMessageDialog(
                        requireActivity(),
                        null,
                        saveComplete
                    )

                }
            } catch (e: Exception) {
                Log.e("DAON file . exception", e.toString())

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

    override fun onOutcome1ClickHandler(isLeft: Boolean) {
        super.onOutcome1ClickHandler(isLeft)

        if (isLeft != this.isLeft) {
            return
        }

        if (formFileList.size < 2 || formFileList[1].isEmpty()) {
            showMessageDialog(
                requireActivity(),
                "오류",
                "등록된 사진 추가 양식이 없습니다."
            )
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

        Log.d("DAON 추가 ozd", "${formFileList[1]}")

        procedureFileList.clear()
        procedureFileList.add("${now}.ozd")
        procedureFileList.add(formFileList[1])

        showDocument()

        lifecycleScope.launch {
            delay(1000)
            val pageCount = topViewer?.GetInformation("TOTAL_PAGE")?.toIntOrNull() ?: 0
            topViewer?.Script("movepage=${pageCount}")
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

    private fun getFormIdByData(data: String?): String? {
        if (data == null)
            return null

        val json = topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT") ?: return null

        val jsonArray = JSONArray(json)

        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            val inputObject = jsonObject.getJSONObject("Input")

            for (key in inputObject.keys()) {
                val findData =
                    inputObject.getString(key).replace("\n", " ").replace("\\s+".toRegex(), " ")
                        .trim()

                if (findData == data) {
                    return key
                }
            }
        }
        return null
    }

    private fun getFormIdByDataWithTag(data: String?, tag: String?): String? {
        if (data == null)
            return null

        Log.e("DAON data", data)

        val json = topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT") ?: return null

        val jsonArray = JSONArray(json)

        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            val inputObject = jsonObject.getJSONObject("Input")

            for (key in inputObject.keys()) {
                val findData =
                    inputObject.getString(key).replace("\n", " ").replace("\\s+".toRegex(), " ")
                        .trim()

                Log.e("DAON searching", "[$findData, $key, $tag]")

                if (findData == data && tag == getTagCallShim(topViewer!!, key)) {
                    Log.e("DAON found !!!", findData)
                    return key
                }
            }
        }
        return null
    }

    private fun setEnableByTag(tag: String?) {
        val json = topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT") ?: return

        val jsonArray = JSONArray(json)

        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            val inputObject = jsonObject.getJSONObject("Input")

            for (key in inputObject.keys()) {
                val findTag = getTagCallShim(topViewer!!, key)
                if (tag == findTag) {
                    setFocusMode(topViewer!!, key)
                }
            }
        }
    }

    private fun getChildFormIdByParentId(parentFormId: String): List<String> {
        val json = topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT") ?: ""

        val jsonArray = JSONArray(json)
        val childFormId = mutableListOf<String>()

        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            val inputObject = jsonObject.getJSONObject("Input")

            for (key in inputObject.keys()) {
                if (key.startsWith(parentFormId) && key.endsWith("_blank")) {
                    childFormId.add(key)
                }
            }
        }

        return childFormId
    }

    private fun setTodayOnce() {
        val json = topViewer?.GetInformation("INPUT_JSON_ALL_GROUP_BY_REPORT") ?: return

        val jsonArray = JSONArray(json)

        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            val inputObject = jsonObject.getJSONObject("Input")

            for (key in inputObject.keys()) {
                val findTag = getTagCallShim(topViewer!!, key)

                if (findTag.startsWith("ONCE_")) {
                    when (findTag) {
                        "ONCE_yyyy-MM-dd" -> {
                            //오늘 날짜
                            val today = SimpleDateFormat("yyyy-MM-dd").format(Date())
                            setFormCallShim(topViewer!!, key, today)
                        }

                        "ONCE_yyyy.MM.dd" -> {
                            //오늘 날짜
                            val today = SimpleDateFormat("yyyy.MM.dd").format(Date())
                            setFormCallShim(topViewer!!, key, today)
                        }

                        "ONCE_yyyy년MM월dd일" -> {
                            //오늘 날짜
                            val today = SimpleDateFormat("yyyy년MM월dd일").format(Date())
                            setFormCallShim(topViewer!!, key, today)
                        }

                        "ONCE_yyyy-MM" -> {
                            //오늘 날짜
                            val today = SimpleDateFormat("yyyy-MM").format(Date())
                            setFormCallShim(topViewer!!, key, today)
                        }
                    }

                    didChange = true
                }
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
                Log.e("DAON command : OZUserAction", "$type $attr")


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

                if (type == "CommentDraw" || type == "CommentErase" || type == "MoveComp") {
                    val memo = topViewer?.GetInformation("MEMO_DATA");

                    val message = """
                            {
                                "roomId": "$roomId",
                                "type": "broadcast",
                                "value": {
                                    "event": "commentDraw",
                                    "memo": "$memo"
                                }
                            }
                        """.trimIndent()
                    try {
                        Log.d("websocket", message)
                        webSocket?.send(message)
                    } catch (e: Exception) {
                        Log.e("DAON ws", e.toString())
                    }
                }
            }

            override fun OZPageChangeCommand(s: String) {
                println("===========OZPageChangeCommand $s")

                val currentPage =
                    topViewer?.GetInformation("CURRENT_PAGE")?.toIntOrNull() ?: 1

                txtPageNo.setText(currentPage.toString())

                try {
                    if (UserInfo.USER_ID == masterId) {
                        val message = """
                            {
                                "roomId": "$roomId",
                                "type": "broadcast",
                                "value": {
                                    "event": "movePage",
                                    "page": "$currentPage"
                                }
                            }
                        """.trimIndent()
                        Log.d("websocket", message)
                        webSocket?.send(message)
                        Log.d("DAON ws", message)
                    }
                } catch (e: Exception) {
                    Log.e("DAON ws", "error: ${e.message}")
                }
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
                } else if (s == "hierarchy") {
                    val childFormIds = getChildFormIdByParentId(s1)

                    childFormIds.forEach {
                        setFormCallShim(topViewer!!, it, s2)

                        didChange = true
                    }
                } else if (s == "movePage") {
                    topViewer?.Script("movepage=1")
                    topViewer?.Script("movepage=${s1}")
                } else if (s == "setValue") {
                    txtToDb(s1, s2, UserInfo.USER_ID!!, UserInfo.USER_NAME!!)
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
                } else if (s == "Selector1102") {
                    showCircleTriangleX(
                        requireContext(),
                        s1
                    )
                } else if (s == "resultSave") {
                    Log.d("and81", "result Save : $s1, $s2")
                    txtToDb(s1, s2, UserInfo.USER_ID!!, UserInfo.USER_NAME!!)
                }

                return super.OZUserEvent(s, s1, s2, docIndex)
            }

            override fun OZEFormInputEventCommand(s: String, s1: String, s2: String, s3: String) {
                super.OZEFormInputEventCommand(s, s1, s2, s3);
                if (s2 == "OnValueChanged") {
                    didChange = true
                } else if (s2 == "OnClick") {
                    didChange = true
                }

                if (s2 == "OnValueChanged" || s2 == "OnKillFocus") {
                    val message = """
                            {
                                "roomId": "$roomId",
                                "type": "broadcast",
                                "value": {
                                    "event": "setForm",
                                    "formId": "$s1",
                                    "value": "${getFormDataById(s1) ?: ""}"
                                }
                            }
                        """.trimIndent()

                    try {
                        Log.d("websocket", message)
                        webSocket?.send(message)
                        Log.d("DAON ws", message)
                    } catch (e: Exception) {
                        Log.e("DAON ws", "error: ${e.message}")
                    }
                }

                if (atctCfy == "SHOWER" && s2 == "OnValueChanged") {
                    if (s1.contains("_rdo_")) {
                        val value = getFormDataById(s1)

                        if (value == "0" || value == "1") {
                            rdoToDb(s1, value, UserInfo.USER_ID!!, UserInfo.USER_NAME!!)
                        } else {
                            rdoToDb(s1, null, UserInfo.USER_ID!!, UserInfo.USER_NAME!!)
                        }
                    }
                }

                if (atctCfy != "SHOWER" && s2 == "OnKillFocus") {
                    if (s1.contains("sgn_")) {
                        Log.d("DAON", "서명 1 전송, $s1")
                        signToDb(s1, "1", UserInfo.USER_ID!!, UserInfo.USER_NAME!!)
                    }
                    if (!s1.contains("sgn_DB") && s1.contains("_DB")) {
                        val value = getFormDataById(s1)
                        txtToDb(s1, value, UserInfo.USER_ID!!, UserInfo.USER_NAME!!)
                    }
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

        var memo = topViewer?.GetInformation("MEMO_DATA") ?: "";
        memo = updateMemoDataUrl(memo)

        topViewer?.Script("memo_data=${memo}")


        if (isFirst) {
            setTodayOnce()
            isFirst = false
        }

        if (PRSTS_CFY == "C") {
            topViewer?.Script("DISABLE_INPUT_ALL")
            btnQrScan.visibility = View.GONE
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

    fun txtToDb(s1: String, value: String?, regPrId: String, regPrNm: String) {
        val service = createRetrofitService()

        lifecycleScope.launch {
            try {
                val xmlData = service.setToDb(
                    TST_UNQ_KY_VAL,
                    s1,
                    "",
                    value ?: "",
                    regPrId,
                    regPrNm
                )
                Log.e("DAON web - setDbTxt-insert", xmlData)

                val jsonObject = JSONObject(xmlData)
                val resultCd = jsonObject.getString("resultCd")

                if (resultCd != "true") {
                    showMessageDialog(
                        requireActivity(),
                        null,
                        saveFailed
                    )
                }
            } catch (e: Exception) {
                Log.e("DAON  --- s1 exception", e.message ?: "db error")
                showMessageDialog(
                    requireActivity(),
                    null,
                    saveFailed
                )
            }
        }
    }

    fun signToDb(s1: String, value: String?, regPrId: String, regPrNm: String) {
        Log.d("DAON", "008-> ${s1}, ${TST_UNQ_KY_VAL}, ${atctCfy}")

        val service = createRetrofitService()

        lifecycleScope.launch {
            try {
                var xmlData = service.setToDb(
                    TST_UNQ_KY_VAL,
                    s1,
                    atctCfy,
                    value ?: "",
                    regPrId,
                    regPrNm
                )

                val jsonObject = JSONObject(xmlData)
                val resultCd = jsonObject.getString("resultCd")

                if (resultCd != "true") {
                    showMessageDialog(
                        requireActivity(),
                        null,
                        saveFailed
                    )
                }
            } catch (e: Exception) {
                Log.e("DAON  --- s1 exception", e.message ?: "db error")
                showMessageDialog(
                    requireActivity(),
                    null,
                    saveFailed
                )
            }
        }
    }

    fun rdoToDb(s1: String, value: String?, regPrId: String, regPrNm: String) {
        val service = createRetrofitService()

        lifecycleScope.launch {
            try {
                var xmlData = service.setToDb(
                    TST_UNQ_KY_VAL,
                    s1,
                    atctCfy,
                    value,
                    regPrId,
                    regPrNm
                )
                Log.e("DAON web - setRdo-insert", "$s1 -> $xmlData")

                val jsonObject = JSONObject(xmlData)
                val resultCd = jsonObject.getString("resultCd")

                if (resultCd != "true") {
                    showMessageDialog(
                        requireActivity(),
                        null,
                        saveFailed
                    )
                }
            } catch (e: Exception) {
                Log.e("DAON  --- s1 exception", e.message ?: "db error")
                showMessageDialog(
                    requireActivity(),
                    null,
                    saveFailed
                )
            }
        }
    }

    fun showCircleTriangleX(
        context: Context,
        formId: String
    ) {
        val dialogView =
            LayoutInflater.from(context).inflate(R.layout.dialog_1102_selection, null)

        val btnCircle = dialogView.findViewById<ImageButton>(R.id.btnCircle)
        val btnTriangle = dialogView.findViewById<ImageButton>(R.id.btnTriangle)
        val btnX = dialogView.findViewById<ImageButton>(R.id.btnX)

        val dialog = androidx.appcompat.app.AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        dialog.setOnShowListener {
            val window = dialog.window
            window?.setLayout(800, WindowManager.LayoutParams.WRAP_CONTENT)
        }

        btnCircle.setOnClickListener {
            dialog.dismiss()

            Log.d("DAON", "circle, $formId")
            setFormCallShim(topViewer!!, formId, "○")
            didChange = true
        }

        btnTriangle.setOnClickListener {
            dialog.dismiss()

            setFormCallShim(topViewer!!, formId, "△")
            didChange = true
        }

        btnX.setOnClickListener {
            dialog.dismiss()

            Log.d("DAON", "x, $formId")
            setFormCallShim(topViewer!!, formId, "X")
            didChange = true
        }

        dialog.show()
    }
}

