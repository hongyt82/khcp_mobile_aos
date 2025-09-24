package com.procedure.mobile.tobe.pdfPageControllerManager

import android.content.Context
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.DisplayMetrics
import android.util.Size
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.view.children
import androidx.lifecycle.MutableLiveData
import com.procedure.mobile.tobe.instance.TemplateManager
import com.procedure.mobile.tobe.instance.model.Field
import com.procedure.mobile.tobe.instance.model.PageTpl
import com.procedure.mobile.tobe.pdfPageControllerManager.model.ControllerType
import com.procedure.mobile.tobe.pdfPageControllerManager.model.PdfPageController
import com.procedure.mobile.tobe.proto.dummy.SizePt
import okhttp3.internal.notify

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

    private fun addCheckboxOnOverlay(context: Context, ctrlInfo: Field, pageNo: Int, pageSize:SizePt, overlayContainer: FrameLayout){
        val ctrl = CheckBox(context).apply {

            val xpos = comSizeScreen(pageSize.w, sizeContainer.width.toDouble(), ctrlInfo.x)
            val ypos = comSizeScreen(pageSize.h, sizeContainer.height.toDouble(), ctrlInfo.y)
            val width = comSizeScreen(pageSize.w, sizeContainer.width.toDouble(), ctrlInfo.width)
            val height = comSizeScreen(pageSize.h, sizeContainer.height.toDouble(), ctrlInfo.height)

            val params = FrameLayout.LayoutParams(
                width, // width(px)
                height  // height(px)
            )

            params.marginStart = xpos
            params.topMargin = ypos

            layoutParams = params
            tag = ControlInfo(ctrlInfo.id, xpos.toFloat(), ypos.toFloat(), width.toFloat(), height.toFloat())
            setBackgroundColor(Color.GREEN)
        }
        overlayContainer.addView(ctrl)
        add(pageNo, ctrlInfo.id, ControllerType.checkbox, ctrl)
        ctrl.setOnClickListener {
            val ctrlInfo = ctrl.tag as ControlInfo
            ppcEvent.postValue(Pair(ctrlInfo.id, ""))
        }
    }



    private fun addTextboxOnOverlay(context: Context, ctrlInfo: Field, pageNo: Int, pageSize:SizePt, overlayContainer: FrameLayout){
        val ctrl = TextView(context).apply {
            val xpos = comSizeScreen(pageSize.w, sizeContainer.width.toDouble(), ctrlInfo.x)
            val ypos = comSizeScreen(pageSize.h, sizeContainer.height.toDouble(), ctrlInfo.y)
            val width = comSizeScreen(pageSize.w, sizeContainer.width.toDouble(), ctrlInfo.width)
            val height = comSizeScreen(pageSize.h, sizeContainer.height.toDouble(), ctrlInfo.height)

            val params = FrameLayout.LayoutParams(
                width, // width(px)
                height  // height(px)
            )

            params.marginStart = xpos
            params.topMargin = ypos

            layoutParams = params

            tag = ControlInfo(ctrlInfo.id, xpos.toFloat(), ypos.toFloat(), width.toFloat(), height.toFloat())

            setBackgroundColor(Color.YELLOW)
        }
        overlayContainer.addView(ctrl)
        add(pageNo, ctrlInfo.id, ControllerType.textbox, ctrl)
        ctrl.setOnClickListener {
            val ctrlInfo = ctrl.tag as ControlInfo
            ppcEvent.postValue(Pair(ctrlInfo.id, ""))
        }
    }

    private fun addCircleSlashOnOverlay(context: Context, ctrlInfo: Field, pageNo: Int, pageSize:SizePt, overlayContainer: FrameLayout){
        val ctrl = TextView(context).apply {
            val xpos = comSizeScreen(pageSize.w, sizeContainer.width.toDouble(), ctrlInfo.x)
            val ypos = comSizeScreen(pageSize.h, sizeContainer.height.toDouble(), ctrlInfo.y)
            val width = comSizeScreen(pageSize.w, sizeContainer.width.toDouble(), ctrlInfo.width)
            val height = comSizeScreen(pageSize.h, sizeContainer.height.toDouble(), ctrlInfo.height)

            val params = FrameLayout.LayoutParams(
                width, // width(px)
                height  // height(px)
            )

            params.marginStart = xpos
            params.topMargin = ypos

            layoutParams = params
            tag = ControlInfo(ctrlInfo.id, xpos.toFloat(), ypos.toFloat(), width.toFloat(), height.toFloat())
            setBackgroundColor(Color.RED)
        }
        overlayContainer.addView(ctrl)
        add(pageNo, ctrlInfo.id, ControllerType.circleSlash, ctrl)
        ctrl.setOnClickListener {
            val ctrlInfo = ctrl.tag as ControlInfo
            ppcEvent.postValue(Pair(ctrlInfo.id, ""))
        }
    }

    private fun addCalendarOnOverlay(context: Context, ctrlInfo: Field, pageNo: Int, pageSize:SizePt, overlayContainer: FrameLayout){
        val ctrl = TextView(context).apply {
            val xpos = comSizeScreen(pageSize.w, sizeContainer.width.toDouble(), ctrlInfo.x)
            val ypos = comSizeScreen(pageSize.h, sizeContainer.height.toDouble(), ctrlInfo.y)
            val width = comSizeScreen(pageSize.w, sizeContainer.width.toDouble(), ctrlInfo.width)
            val height = comSizeScreen(pageSize.h, sizeContainer.height.toDouble(), ctrlInfo.height)

            val params = FrameLayout.LayoutParams(
                width, // width(px)
                height  // height(px)
            )

            params.marginStart = xpos
            params.topMargin = ypos

            layoutParams = params
            tag = ControlInfo(ctrlInfo.id, xpos.toFloat(), ypos.toFloat(), width.toFloat(), height.toFloat())
            setBackgroundColor(Color.BLUE)
        }
        overlayContainer.addView(ctrl)
        add(pageNo, ctrlInfo.id, ControllerType.calendar, ctrl)
        ctrl.setOnClickListener {
            val ctrlInfo = ctrl.tag as ControlInfo
            ppcEvent.postValue(Pair(ctrlInfo.id, ""))
        }
    }

    private fun addSignatureboxOnOverlay(context: Context, ctrlInfo: Field, pageNo: Int, pageSize:SizePt, overlayContainer: FrameLayout){
        val ctrl = TextView(context).apply {
            val xpos = comSizeScreen(pageSize.w, sizeContainer.width.toDouble(), ctrlInfo.x)
            val ypos = comSizeScreen(pageSize.h, sizeContainer.height.toDouble(), ctrlInfo.y)
            val width = comSizeScreen(pageSize.w, sizeContainer.width.toDouble(), ctrlInfo.width)
            val height = comSizeScreen(pageSize.h, sizeContainer.height.toDouble(), ctrlInfo.height)

            val params = FrameLayout.LayoutParams(
                width, // width(px)
                height  // height(px)
            )

            params.marginStart = xpos
            params.topMargin = ypos

            layoutParams = params
            tag = ControlInfo(ctrlInfo.id, xpos.toFloat(), ypos.toFloat(), width.toFloat(), height.toFloat())
            setBackgroundColor(Color.DKGRAY)
        }
        overlayContainer.addView(ctrl)
        add(pageNo, ctrlInfo.id, ControllerType.signaturebox, ctrl)
        ctrl.setOnClickListener {
            val ctrlInfo = ctrl.tag as ControlInfo
            ppcEvent.postValue(Pair(ctrlInfo.id, ""))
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

    private fun add(pageNo:Int,
                    id:String,
                    type: ControllerType,
                    controller: View):PdfPageController {
        val ppc = PdfPageController(pageNo, id, type, controller);
        ppcManager.add(ppc)
        return ppc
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

    data class ControlInfo(val id: String, val x: Float, val y: Float, val width: Float, val height: Float)
}