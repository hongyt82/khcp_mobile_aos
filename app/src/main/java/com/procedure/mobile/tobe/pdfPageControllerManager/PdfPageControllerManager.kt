package com.procedure.mobile.tobe.pdfPageControllerManager

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.DisplayMetrics
import android.util.Size
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.children
import androidx.lifecycle.MutableLiveData
import com.procedure.mobile.R
import com.procedure.mobile.tobe.controller.DO_Checkbox
import com.procedure.mobile.tobe.controller.DO_CircleSlash
import com.procedure.mobile.tobe.instance.TemplateManager
import com.procedure.mobile.tobe.instance.model.Field
import com.procedure.mobile.tobe.instance.model.PageTpl
import com.procedure.mobile.tobe.pdfPageControllerManager.model.ControllerType
import com.procedure.mobile.tobe.pdfPageControllerManager.model.PdfPageController
import com.procedure.mobile.tobe.proto.dummy.SizePt
import okhttp3.internal.notify
import java.util.Calendar

object PdfPageControllerManager {
    private var ppcManager = ArrayList<PdfPageController>()
    val ppcEvent = MutableLiveData<Pair<String, String>>()
    var sizeContainer:Size = Size(0,0)
    val pointEvent = MutableLiveData<Pair<Float, Float>>()

    fun loadControlleresOnPage(context: Context, overlayContainer: FrameLayout, pageNo: Int){
        overlayContainer.removeAllViews()
        remove(pageNo)

        val template = TemplateManager.require()
        var pageTpl: PageTpl? = null

        for(tpt in template.pages) {
            if (tpt.page-1 == pageNo) {
                pageTpl = tpt
                break
            }
        }

        if (pageTpl == null) return

        val listCtrl = pageTpl.components
        val pagesize = SizePt(pageTpl.width, pageTpl.height)

        if((sizeContainer.width == 0 || sizeContainer.height == 0) && overlayContainer.width < overlayContainer.height) {
            sizeContainer = Size(overlayContainer.width, overlayContainer.height)
        }

        for (ctrlInfo in listCtrl) {
            when(ctrlInfo.type){
                "textbox" -> addTextboxOnOverlay(context, ctrlInfo, pageNo, pagesize,overlayContainer)
                "checkbox" -> addCheckboxOnOverlay(context, ctrlInfo, pageNo, pagesize, overlayContainer)
                "circleSlash" -> addCircleSlashOnOverlay(context, ctrlInfo, pageNo, pagesize, overlayContainer)
                "calendar" -> addCalendarOnOverlay(context, ctrlInfo, pageNo, pagesize, overlayContainer)
                "signaturebox" -> addSignatureboxOnOverlay(context, ctrlInfo, pageNo, pagesize, overlayContainer)
                else -> continue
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

    private fun add(field: Field,
                    pageNo: Int,
                    pageSize:SizePt,
                    type: ControllerType,
                    controller: View,
                    overlayContainer: FrameLayout):PdfPageController {
        controller.apply {
            val xpos = comSizeScreen(pageSize.w, sizeContainer.width.toDouble(), field.x)
            val ypos = comSizeScreen(pageSize.h, sizeContainer.height.toDouble(), field.y)
            val width = comSizeScreen(pageSize.w, sizeContainer.width.toDouble(), field.width)
            val height = comSizeScreen(pageSize.h, sizeContainer.height.toDouble(), field.height)

            val params = FrameLayout.LayoutParams(
                width, // width(px)
                height  // height(px)
            )

            params.marginStart = xpos
            params.topMargin = ypos

            layoutParams = params
            tag = ControlInfo(field.id, xpos.toFloat(), ypos.toFloat(), width.toFloat(), height.toFloat())
        }
        overlayContainer.addView(controller)
        val ppc = PdfPageController(pageNo, field.id, type, controller);
        ppcManager.add(ppc)
        return ppc
    }

    private fun addCheckboxOnOverlay(context: Context, field: Field, pageNo: Int, pageSize:SizePt, overlayContainer: FrameLayout){
        val ctrl = DO_Checkbox(context).apply {
            //setBackgroundColor(Color.YELLOW)
            setCheckedDrawable(ContextCompat.getDrawable(context, R.drawable.checkbox_checked))
            setUncheckedDrawable(ContextCompat.getDrawable(context, R.drawable.checkbox_unchecked))
        }
        add(field, pageNo, pageSize, ControllerType.checkbox, ctrl, overlayContainer)
        ctrl.setOnClickListener {
            val ctrlInfo = ctrl.tag as ControlInfo
            val value = if(ctrl.isChecked) "y" else "n"
            ppcEvent.postValue(Pair(ctrlInfo.id, value))
        }
    }



    private fun addTextboxOnOverlay(context: Context, field: Field, pageNo: Int, pageSize:SizePt, overlayContainer: FrameLayout){
        val ctrl = TextView(context).apply {
            //setBackgroundColor(Color.GREEN)
            setBackgroundResource(R.drawable.border_textview)
            gravity = Gravity.CENTER
        }
        add(field, pageNo, pageSize, ControllerType.textbox, ctrl, overlayContainer)
        ctrl.setOnClickListener {
            showInputDialog(context, ctrl.text.toString()) { enteredText ->
                ctrl.text = enteredText

                val ctrlInfo = ctrl.tag as ControlInfo
                ppcEvent.postValue(Pair(ctrlInfo.id, enteredText))
            }
        }

        ctrl.viewTreeObserver.addOnGlobalLayoutListener {
            val height = ctrl.height
            if (height > 0) {
                // 높이에 비례해서 글자 크기 지정 (예: 높이의 40%)
                val textSize = height * 0.4f
                ctrl.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize)
            }
        }
    }

    private fun addCircleSlashOnOverlay(context: Context, field: Field, pageNo: Int, pageSize:SizePt, overlayContainer: FrameLayout){
        val ctrl = DO_CircleSlash(context).apply {

        }
        add(field, pageNo, pageSize, ControllerType.circleSlash, ctrl, overlayContainer)
        ctrl.stateChangeListener = { state ->
            val ctrlInfo = ctrl.tag as ControlInfo
            var value = "none"

            when(state) {
                DO_CircleSlash.State.Cirecle -> value = "C"
                DO_CircleSlash.State.CircleSliash -> value = "CS"
                DO_CircleSlash.State.NA -> value = "NA"
                else -> value = "none"
            }

            ppcEvent.postValue(Pair(ctrlInfo.id, value))
        }
    }

    private fun addCalendarOnOverlay(context: Context, field: Field, pageNo: Int, pageSize:SizePt, overlayContainer: FrameLayout){
        val ctrl = TextView(context).apply {
            setBackgroundResource(R.drawable.border_textview)
            gravity = Gravity.CENTER
            hint = "0000.00.00 00:00"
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
                    ppcEvent.postValue(Pair(ctrlInfo.id, value))
                }
            ).show()
        }

        ctrl.viewTreeObserver.addOnGlobalLayoutListener {
            val height = ctrl.height
            if (height > 0) {
                // 높이에 비례해서 글자 크기 지정 (예: 높이의 40%)
                val textSize = height * 0.4f
                ctrl.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize)
            }
        }
    }

    private fun addSignatureboxOnOverlay(context: Context, field: Field, pageNo: Int, pageSize:SizePt, overlayContainer: FrameLayout){
        val ctrl = SignatureBox(context).apply {
            //setBackgroundColor(Color.CYAN)
        }
        add(field, pageNo, pageSize, ControllerType.signaturebox, ctrl, overlayContainer)
        ctrl.onSignatureSaved = { bitmap ->

            val value = "signature"
            val ctrlInfo = ctrl.tag as ControlInfo
            ppcEvent.postValue(Pair(ctrlInfo.id, value))
        }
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
        for (ppc in ppcManager){
            if(ppc.pageNo == pageNo) {
                ppcManager.remove(ppc)
                return
            }
        }
    }

    fun showInputDialog(context: Context, initialText: String = "", onTextEntered: (String) -> Unit) {
        val editText = EditText(context).apply {
            setText(initialText)
            //hint = "입력하세요"
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_DONE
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

    data class ControlInfo(val id: String, val x: Float, val y: Float, val width: Float, val height: Float)
}