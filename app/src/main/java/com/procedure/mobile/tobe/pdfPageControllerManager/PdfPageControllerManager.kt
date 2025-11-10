package com.procedure.mobile.tobe.pdfPageControllerManager

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.util.DisplayMetrics
import android.util.Log
import android.util.Size
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.children
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.findViewTreeLifecycleOwner
import com.procedure.mobile.R
import com.procedure.mobile.tobe.api.CtrlInfo
import com.procedure.mobile.tobe.api.CtrlLog
import com.procedure.mobile.tobe.api.DocInfo
import com.procedure.mobile.tobe.controller.DO_Checkbox
import com.procedure.mobile.tobe.controller.DO_CircleSlash
import com.procedure.mobile.tobe.controller.SatisfactionBox
import com.procedure.mobile.tobe.controller.SignatureBox
import com.procedure.mobile.tobe.instance.ConstraintsManager
import com.procedure.mobile.tobe.instance.TemplateManager
import com.procedure.mobile.tobe.instance.model.Attachment
import com.procedure.mobile.tobe.instance.model.ConstraintInfo
import com.procedure.mobile.tobe.instance.model.ConstraintsInComponent
import com.procedure.mobile.tobe.instance.model.Field
import com.procedure.mobile.tobe.instance.model.PageTpl
import com.procedure.mobile.tobe.instance.model.ResultInfo
import com.procedure.mobile.tobe.pdfPageControllerManager.model.ControllerType
import com.procedure.mobile.tobe.pdfPageControllerManager.model.PdfPageController
import com.procedure.mobile.tobe.proto.dummy.SizePt
import java.util.Calendar

object PdfPageControllerManager {
    private var ppcManager = ArrayList<PdfPageController>()
    val ppcEvent = MutableLiveData<CtrlLog>()
    var sizeContainer:Size = Size(0,0)
    val pointEvent = MutableLiveData<Pair<Float, Float>>()
    val scrollingEvent = MutableLiveData<Pair<Int, Int>>()
    val ctrlChangeStateEvent = MutableLiveData<Pair<Boolean, List<ResultInfo>>>()
    var docId:String = "5455n"

    fun loadControlleresOnPage(context: Context, overlayContainer: FrameLayout, pageNo: Int, containerSize:Size?=null){
        overlayContainer.removeAllViews()
        remove(pageNo)
        if (!TemplateManager.isInitialized) return
        val template = TemplateManager.require()

        var pageTpl: PageTpl? = null

        for(tpt in template.pages) {
            if (tpt.page-1 == pageNo) {
                pageTpl = tpt
                break
            }
        }

        val constraintsCtrlInPage = ConstraintsManager.getPageInfo(pageNo+1)

        if (pageTpl == null) return

        val listCtrl = pageTpl.components
        val pagesize = SizePt(pageTpl.width, pageTpl.height)

        //if((sizeContainer.width == 0 || sizeContainer.height == 0)) {
            sizeContainer = if(containerSize!=null && containerSize.width>0) {
                Size(containerSize.width, containerSize.height)
            }else{
                Size(overlayContainer.width, overlayContainer.height)
            }

       // }



        for (ctrlInfo in listCtrl) {
            var constraints : ConstraintsInComponent?=null
            if(constraintsCtrlInPage != null) {
                constraints = constraintsCtrlInPage.components.find { it.id == ctrlInfo.id }
            }

            when(ctrlInfo.type){
                "textbox" -> addTextboxOnOverlay(context, ctrlInfo, pageNo, pagesize,overlayContainer, constraints)
                "checkbox" -> addCheckboxOnOverlay(context, ctrlInfo, pageNo, pagesize, overlayContainer, constraints)
                "circleslash" -> addCircleSlashOnOverlay(context, ctrlInfo, pageNo, pagesize, overlayContainer, constraints)
                "calendar" -> addCalendarOnOverlay(context, ctrlInfo, pageNo, pagesize, overlayContainer,constraints)
                "signature" -> addSignatureboxOnOverlay(context, ctrlInfo, pageNo, pagesize, overlayContainer, constraints)
                "satisfactionbox" -> addSatisfactionBoxOnOverlay(context, ctrlInfo, pageNo, pagesize, overlayContainer, constraints)
                else -> continue
            }
        }

        pageTpl.attachments?.let {
            for(attachment in it) {
                when (attachment.type) {
                    "text" -> addTextboxOnOverlay(context, attachment, pageNo, pagesize,overlayContainer)
                }
            }
        }
    }

    fun updateControls(overlayContainer: FrameLayout, matrix: Matrix) {
        for (control in overlayContainer.children) {
            val info = control.tag as ControlInfo
            val src = floatArrayOf(
                info.x, info.y,
                info.x + info.width, info.y + info.height
            )
            matrix.mapPoints(src)

            val lp = control.layoutParams as FrameLayout.LayoutParams
            lp.leftMargin = src[0].toInt()
            lp.topMargin = src[1].toInt()
            lp.width = (src[2] - src[0]).toInt()
            lp.height = (src[3] - src[1]).toInt()
            control.layoutParams = lp
        }
        //requestLayout()
        overlayContainer.invalidate()
    }



    private fun addCheckboxOnOverlay(context: Context,
                                     field: Field,
                                     pageNo: Int,
                                     pageSize:SizePt,
                                     overlayContainer: FrameLayout,
                                     constraintsInfo : ConstraintsInComponent?=null){
        val ctrl = DO_Checkbox(context).apply {
            //setBackgroundColor(Color.YELLOW)
            setCheckedDrawable(ContextCompat.getDrawable(context, R.drawable.checkbox_checked))
            setUncheckedDrawable(ContextCompat.getDrawable(context, R.drawable.checkbox_unchecked))

            isChecked = (field.value == "y")

            val lifecycleOwner = overlayContainer.findViewTreeLifecycleOwner()
            lifecycleOwner?.let { owner ->
                checkedLiveData.observe(owner) { newChecked ->
                    isChecked = newChecked
                }
            }
        }
        add(field, pageNo, pageSize, ControllerType.checkbox, ctrl, overlayContainer)
        ctrl.setOnClickListener {
            val ctrlInfo = ctrl.tag as ControlInfo
            val value = if(ctrl.isChecked) "y" else "n"
            val ctrlLog = CtrlLog(
                DocInfo(
                    docId,
                    "20250930",
                    ctrlInfo.pageNo
                ),
                CtrlInfo(
                    ctrlInfo.id,
                    "checkbox"
                ),
                "dide",
                value
            )
            ppcEvent.postValue(ctrlLog)
        }
    }

    private fun addTextboxOnOverlay(context: Context,
                                    attachment: Attachment,
                                    pageNo: Int,
                                    pageSize:SizePt,
                                    overlayContainer: FrameLayout){
        val ctrl = TextView(context).apply {
            //setBackgroundColor(Color.GREEN)
            setBackgroundResource(R.drawable.border_textview)
            gravity = Gravity.CENTER
            text = attachment.text

            val containerWidth = sizeContainer.width.toDouble()
            val containerHeight = sizeContainer.width.toDouble()*pageSize.h/pageSize.w

            val xpos = comSizeScreen(pageSize.w, containerWidth, attachment.x.toDouble())
            val ypos = comSizeScreen(pageSize.h, containerHeight, attachment.y.toDouble())
            val width = comSizeScreen(pageSize.w, containerWidth, attachment.width.toDouble())
            val height = comSizeScreen(pageSize.h, containerHeight, attachment.height.toDouble())

            val params = FrameLayout.LayoutParams(
                width, // width(px)
                height  // height(px)
            )

            params.marginStart = xpos
            params.topMargin = ypos

            layoutParams = params

            tag = ControlInfo("${pageNo}0000", xpos.toFloat(), ypos.toFloat(), width.toFloat(), height.toFloat(), pageNo)
        }

        overlayContainer.addView(ctrl)

    }

    private fun addTextboxOnOverlay(context: Context,
                                    field: Field,
                                    pageNo: Int,
                                    pageSize:SizePt,
                                    overlayContainer: FrameLayout,
                                    constraintsInfo : ConstraintsInComponent?=null){
        val ctrl = TextView(context).apply {
            //setBackgroundColor(Color.GREEN)
            setBackgroundResource(R.drawable.border_textview)
            gravity = Gravity.CENTER
            text = field.value
        }
        add(field, pageNo, pageSize, ControllerType.textbox, ctrl, overlayContainer)

        ctrl.setOnClickListener {
            showInputDialog(context, ctrl.text.toString(), field.option) { enteredText ->
                ctrl.text = enteredText

                val ctrlInfo = ctrl.tag as ControlInfo
                val ctrlLog = CtrlLog(
                    DocInfo(
                        docId,
                        "20250930",
                        ctrlInfo.pageNo
                    ),
                    CtrlInfo(
                        ctrlInfo.id,
                        "textbox"
                    ),
                    "dide",
                    enteredText
                )
                ppcEvent.postValue(ctrlLog)

                var resultCheck:Boolean? = null
                if (constraintsInfo != null) {
                    resultCheck = checkConstraints(enteredText, constraintsInfo.constraints)
                    if(resultCheck != null) {
                        when(resultCheck){
                            true -> {
                                ctrl.setBackgroundResource(R.drawable.border_textview)
                            }
                            false -> {
                                ctrl.setBackgroundResource(R.drawable.border_textview_red)
                            }
                        }

                        //sendResultTargetCtrl(resultCheck, constraintsInfo.results)
                        ctrlChangeStateEvent.postValue(Pair(resultCheck, constraintsInfo.results))
                    }
                }
            }
        }

//        ctrl.viewTreeObserver.addOnGlobalLayoutListener {
//            val height = ctrl.height
//            if (height > 0) {
//                // 높이에 비례해서 글자 크기 지정 (예: 높이의 40%)
//                val textSize = height * 0.4f
//                ctrl.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize)
//            }
//        }
    }

    private fun addCircleSlashOnOverlay(context: Context,
                                        field: Field,
                                        pageNo: Int,
                                        pageSize:SizePt,
                                        overlayContainer: FrameLayout,
                                        constraintsInfo : ConstraintsInComponent?=null){
        val ctrl = DO_CircleSlash(context).apply {
            when(field.value) {
                "c" -> state = DO_CircleSlash.State.Cirecle
                "cs" -> state = DO_CircleSlash.State.CircleSliash
                "na" -> state = DO_CircleSlash.State.NA
                else -> state = DO_CircleSlash.State.None
            }
        }
        add(field, pageNo, pageSize, ControllerType.circleSlash, ctrl, overlayContainer)
        ctrl.stateChangeListener = { state ->
            val ctrlInfo = ctrl.tag as ControlInfo
            var value = "none"

            when(state) {
                DO_CircleSlash.State.Cirecle -> value = "c"
                DO_CircleSlash.State.CircleSliash -> value = "cs"
                DO_CircleSlash.State.NA -> value = "na"
                else -> value = "none"
            }

            val ctrlLog = CtrlLog(
                DocInfo(
                    docId,
                    "20250930",
                    ctrlInfo.pageNo
                ),
                CtrlInfo(
                    ctrlInfo.id,
                    "circleslash"
                ),
                "dide",
                value
            )

            ppcEvent.postValue(ctrlLog)
        }
    }

    private fun addCalendarOnOverlay(context: Context,
                                     field: Field,
                                     pageNo: Int,
                                     pageSize:SizePt,
                                     overlayContainer: FrameLayout,
                                     constraintsInfo : ConstraintsInComponent?=null){
        val ctrl = TextView(context).apply {
            setBackgroundResource(R.drawable.border_textview)
            gravity = Gravity.CENTER
            hint = "0000.00.00 00:00"
            text = field.value
            //setBackgroundColor(Color.YELLOW)
        }
        add(field, pageNo, pageSize, ControllerType.calendar, ctrl, overlayContainer)
        ctrl.setOnClickListener {

            DateTimePickerDialog(
                context,
                mode = DateTimePickerDialog.Mode.DATE_TIME,
                listener = { calendar: Calendar ->
                    val year = calendar.get(Calendar.YEAR)
                    val month = calendar.get(Calendar.MONTH) + 1
                    val day = calendar.get(Calendar.DAY_OF_MONTH)
                    val hour = calendar.get(Calendar.HOUR_OF_DAY)
                    val minute = calendar.get(Calendar.MINUTE)

                    val value = "$year.${"%02d".format(month)}.${"%02d".format(day)} ${"%02d".format(hour)}:${"%02d".format(minute)}"
                    ctrl.text = value

                    val ctrlInfo = ctrl.tag as ControlInfo

                    val ctrlLog = CtrlLog(
                        DocInfo(
                            docId,
                            "20250930",
                            ctrlInfo.pageNo
                        ),
                        CtrlInfo(
                            ctrlInfo.id,
                            "calenda"
                        ),
                        "dide",
                        value
                    )

                    ppcEvent.postValue(ctrlLog)
                }
            ).show()
        }

//        ctrl.viewTreeObserver.addOnGlobalLayoutListener {
//            val height = ctrl.height
//            if (height > 0) {
//                // 높이에 비례해서 글자 크기 지정 (예: 높이의 40%)
//                val textSize = height * 0.4f
//                ctrl.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize)
//            }
//        }
    }

    private fun addSignatureboxOnOverlay(context: Context,
                                         field: Field,
                                         pageNo: Int,
                                         pageSize:SizePt,
                                         overlayContainer: FrameLayout,
                                         constraintsInfo : ConstraintsInComponent?=null){
        val ctrl = SignatureBox(context).apply {
            //setBackgroundColor(Color.CYAN)
            if (field.value.contains("data:image/png;base64,")) {
                val bitmap: Bitmap? = decodeBase64ToBitmap(field.value)
                if (bitmap != null) {
                    setImage(bitmap)
                }
            }
        }
        add(field, pageNo, pageSize, ControllerType.signaturebox, ctrl, overlayContainer)
        ctrl.onSignatureSaved = { bitmap ->
            val value = "signature"
            val ctrlInfo = ctrl.tag as ControlInfo
            val ctrlLog = CtrlLog(
                DocInfo(
                    docId,
                    "20250930",
                    ctrlInfo.pageNo
                ),
                CtrlInfo(
                    ctrlInfo.id,
                    "signature"
                ),
                "dide",
                value
            )
            ppcEvent.postValue(ctrlLog)
        }
    }

    private fun addSatisfactionBoxOnOverlay(context: Context,
                                            field: Field,
                                            pageNo: Int,
                                            pageSize:SizePt,
                                            overlayContainer: FrameLayout,
                                            constraintsInfo : ConstraintsInComponent?=null){
        val ctrl = SatisfactionBox(context).apply {
            when(field.value){
                "good" -> state = SatisfactionBox.State.SATISFIED
                "bad" -> state = SatisfactionBox.State.DISSATISFIED
                else -> state = SatisfactionBox.State.NONE
            }

            val lifecycleOwner = overlayContainer.findViewTreeLifecycleOwner()
            lifecycleOwner?.let { owner ->
                stateLiveData.observe(owner) { newState ->
                    state = newState
                }
            }
        }

        add(field, pageNo, pageSize, ControllerType.satisfactionbox, ctrl, overlayContainer)

        ctrl.stateChangeListener = { state ->
            val ctrlInfo = ctrl.tag as ControlInfo
            var value = ""

            when(state) {
                SatisfactionBox.State.SATISFIED -> value = "good"
                SatisfactionBox.State.DISSATISFIED -> value = "bad"
                else -> value = ""
            }

            val ctrlLog = CtrlLog(
                DocInfo(
                    docId,
                    "20250930",
                    ctrlInfo.pageNo
                ),
                CtrlInfo(
                    ctrlInfo.id,
                    "satisfactionbox"
                ),
                "dide",
                value
            )
            ppcEvent.postValue(ctrlLog)
        }
    }

    fun sendDrawingEvent(pageNo: Int, jsonUndoRedo: String){
        val ctrlLog = CtrlLog(
            DocInfo(
                docId,
                "20250930",
                pageNo
            ),
            CtrlInfo(
                "${pageNo}0000",
                "drawing"
            ),
            "dide",
            jsonUndoRedo
        )
        ppcEvent.postValue(ctrlLog)
    }

    private fun add(field: Field,
                    pageNo: Int,
                    pageSize:SizePt,
                    type: ControllerType,
                    controller: View,
                    overlayContainer: FrameLayout):PdfPageController {
        controller.apply {

            val containerWidth = sizeContainer.width.toDouble()
            val containerHeight = sizeContainer.width.toDouble()*pageSize.h/pageSize.w

            val xpos = comSizeScreen(pageSize.w, containerWidth, field.x)
            val ypos = comSizeScreen(pageSize.h, containerHeight, field.y)
            val width = comSizeScreen(pageSize.w, containerWidth, field.width)
            val height = comSizeScreen(pageSize.h, containerHeight, field.height)

            val params = FrameLayout.LayoutParams(
                width, // width(px)
                height  // height(px)
            )

            params.marginStart = xpos
            params.topMargin = ypos

            layoutParams = params
            tag = ControlInfo(field.id, xpos.toFloat(), ypos.toFloat(), width.toFloat(), height.toFloat(), pageNo)
        }
        overlayContainer.addView(controller)
        val ppc = PdfPageController(pageNo, field.id, type, controller);
        ppcManager.add(ppc)
        return ppc
    }

    private fun checkConstraints(value:String, constraints:List<ConstraintInfo>):Boolean?{
        if (constraints.isEmpty()) return null

        for(constraint in constraints) {
            when(constraint.type) {
                ">" -> if(value.toDouble() <= constraint.value.toDouble()) return false
                ">=" -> if(value.toDouble() < constraint.value.toDouble()) return false
                "<" -> if(value.toDouble() >= constraint.value.toDouble()) return false
                "<=" -> if(value.toDouble() > constraint.value.toDouble()) return false
                "==" -> if(value != constraint.value) return false
                "true" -> return true
                "false" -> return false
                else -> return null
            }
        }

        return true
    }

    fun sendResultTargetCtrl(result:Boolean, resultInfos:List<ResultInfo>) {
        for (resultInfo in resultInfos) {
            val tempctrl = findController(resultInfo.sendId)
            if(tempctrl == null) continue
            when(tempctrl.type) {
                ControllerType.satisfactionbox -> {
                    val ctrl:SatisfactionBox = tempctrl.controller as SatisfactionBox
                        if (result && resultInfo.result == "true") {
                            ctrl.stateLiveData.postValue(SatisfactionBox.State.SATISFIED)
                        } else if (!result && resultInfo.result == "false") {
                            ctrl.stateLiveData.postValue(SatisfactionBox.State.DISSATISFIED)
                        }
                }
                ControllerType.textbox -> {
                }
                ControllerType.checkbox -> {
                    val ctrl:DO_Checkbox = tempctrl.controller as DO_Checkbox
                    var ctrl2:DO_Checkbox? = null
                    if (resultInfo.sendPairId != null)
                        ctrl2 = findController(resultInfo.sendPairId)?.controller as DO_Checkbox

                        if (result && resultInfo.result == "true") {
                            ctrl.checkedLiveData.postValue(true)
                            if (ctrl2 != null){ ctrl2.checkedLiveData.postValue(false) }

                            Log.d("TAG", "ctrl1id:${ctrl.tag} ctrl2id:${ctrl2?.tag} value: ${resultInfo.result}")
                        } else if (!result && resultInfo.result == "false") {
                            ctrl.checkedLiveData.postValue(true)
                            if (ctrl2 != null){ ctrl2.checkedLiveData.postValue(false) }

                            Log.d("TAG", "ctrl1id:${ctrl.tag} ctrl2id:${ctrl2?.tag} value: ${resultInfo.result}")
                        }
                }
                ControllerType.circleSlash -> {}
                ControllerType.calendar -> {}
                ControllerType.signaturebox -> {}
            }
        }
    }

    private fun findController(id:String):PdfPageController?{
        for (ppc in ppcManager){
            if(ppc.id == id) return ppc
        }
        return null
    }

    private fun comSizeScreen(pageSize:Double, screenSize:Double, ctrlSize:Double):Int{
        val result = ctrlSize*screenSize/pageSize
        return result.toInt()
    }

    fun getScreenSize(context: Context): Pair<Int, Int> {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display
        } else {
            windowManager.defaultDisplay
        }

        val metrics = DisplayMetrics()
        display?.getMetrics(metrics)

        return Pair(metrics.widthPixels, metrics.heightPixels)
    }



    private fun isExist(pageNo:Int):Boolean{
        for (ppc in ppcManager){
            if(ppc.pageNo == pageNo) return true
        }
        return false
    }

    private fun remove(pageNo:Int){
        val removelist = ArrayList<PdfPageController>()
        for (ppc in ppcManager){
            if(ppc.pageNo == pageNo) {
                removelist.add(ppc)
            }
        }

        for (delppc in removelist){
            for(ppc in ppcManager){
                if(ppc.id == delppc.id) {
                    ppcManager.remove(ppc)
                    break
                }
            }
        }
    }

    fun showInputDialog(context: Context, initialText: String = "", option:String? = null, onTextEntered: (String) -> Unit) {
        val editText = EditText(context).apply {
            setText(initialText)
            //hint = "입력하세요"
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_DONE

            if(option != null) {
                when (option) {
                    "number" -> {
                        inputType = android.text.InputType.TYPE_CLASS_NUMBER
                    }
                }
            }

            setSelection(initialText.length)
        }

        val dialog = AlertDialog.Builder(context)
            .setTitle("텍스트 입력")
            .setView(editText)
            .setPositiveButton("확인") { _, _ ->
                onTextEntered(editText.text.toString())
            }
            .setNegativeButton("취소", null)
            .create()

        // 키보드 완료 버튼 누르면 확인 버튼 클릭
        editText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.performClick()
                true
            } else {
                false
            }
        }

        dialog.setOnShowListener {
            editText.requestFocus()
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT)
        }

        dialog.show()
    }

    fun showLogSubControllersStateInCurrentPage(){
        Log.d("TAG","============================== controller list stats =================================================")
        for(ppc in ppcManager){
            Log.d("TAG", "pageNo:${ppc.pageNo} id:${ppc.id} type:${ppc.type}")
            when(ppc.type) {
                ControllerType.checkbox -> {
                    val ctrl:DO_Checkbox = ppc.controller as DO_Checkbox
                    Log.d("TAG", "CheckBox -> checked:${ctrl.isChecked}")
                }
                ControllerType.textbox -> {
                    val ctrl:TextView = ppc.controller as TextView
                    Log.d("TAG", "TextBox -> text:${ctrl.text}")
                }

                ControllerType.circleSlash -> {
                    val ctrl:DO_CircleSlash = ppc.controller as DO_CircleSlash
                    var result = "none"
                    when(ctrl.state) {
                        DO_CircleSlash.State.Cirecle -> result = "c"
                        DO_CircleSlash.State.CircleSliash -> result = "cs"
                        DO_CircleSlash.State.NA -> result = "na"
                        DO_CircleSlash.State.None -> result = "none"
                    }

                    Log.d("TAG", "CircleSlash -> state:${result}")
                }
                ControllerType.calendar -> {
                    val ctrl:TextView = ppc.controller as TextView
                    Log.d("TAG", "Calendar -> text:${ctrl.text}")
                }
                ControllerType.signaturebox -> {

                }
                ControllerType.satisfactionbox -> {
                    val ctrl:SatisfactionBox = ppc.controller as SatisfactionBox
                    var result = "none"
                    when(ctrl.state) {
                        SatisfactionBox.State.SATISFIED -> result = "만족"
                        SatisfactionBox.State.DISSATISFIED -> result = "불만"
                        SatisfactionBox.State.NONE -> result = "none"
                    }
                    Log.d("TAG", "SatisfactionBox -> state:${result}")
                }
            }
        }
        Log.d("TAG","======================================================================================================")
    }

    fun decodeBase64ToBitmap(base64DataUri: String): Bitmap? {
        // "data:image/png;base64," 이후 부분만 추출
        val base64Data = base64DataUri.substringAfter("base64,", "")
        if (base64Data.isEmpty()) return null

        // Base64 → ByteArray
        val imageBytes = Base64.decode(base64Data, Base64.DEFAULT)

        // ByteArray → Bitmap
        return BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
    }

    data class ControlInfo(val id: String, val x: Float, val y: Float, val width: Float, val height: Float, val pageNo: Int)
}