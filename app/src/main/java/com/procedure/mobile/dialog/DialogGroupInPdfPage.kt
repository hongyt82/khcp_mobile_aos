package com.procedure.mobile.dialog

import android.content.Context
import android.content.res.Resources
import android.os.Bundle
import android.text.TextPaint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.compose.ui.unit.dp
import androidx.fragment.app.DialogFragment
import com.procedure.mobile.R
import com.procedure.mobile.data.Component
import com.procedure.mobile.data.ConstraintsInPage
import com.procedure.mobile.data.ControllInfo
import com.procedure.mobile.data.DialogInComponent
import com.procedure.mobile.data.PageTpl

class DialogGroupInPdfPage(
    private val context: Context,
    private val pageTemplate: PageTpl,
    private val pageConstraints: ConstraintsInPage,
    private val closeDialoglistener: () -> Unit
) : DialogFragment() {

    private lateinit var tvSpinnerTitle: TextView
    private lateinit var spinner: Spinner
    private lateinit var scrollView: ScrollView
    private lateinit var containerView: LinearLayout
    private lateinit var spinnerView: LinearLayout

    private val spinnerItems = mutableListOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.dialog_group_pdf_page, container, false)

        tvSpinnerTitle = view.findViewById(R.id.tvSpinnerTitle)
        spinner = view.findViewById(R.id.spinner)
        spinnerView = view.findViewById(R.id.spinnerView)
        scrollView = view.findViewById(R.id.scrollView)
        containerView = view.findViewById(R.id.containerView)

        view.findViewById<ImageButton>(R.id.btnClose).setOnClickListener {
            dismiss()
            closeDialoglistener.invoke()
        }

        parserSpinner()
        pageConstraints.dialoges?.get(0)?.let { dialogInfo ->
            parserDialogInfo(dialogInfo)
        }

        return view
    }

    private fun parserSpinner():Boolean{
        if (pageConstraints.dialoges.isNullOrEmpty()) return false
        spinnerItems.clear()
        for (dialogInfo in pageConstraints.dialoges) {
            if (dialogInfo.title.isNullOrEmpty()) continue
            spinnerItems.add(dialogInfo.title)
        }
        if (spinnerItems.isEmpty()) return false
        val adapter = ArrayAdapter(
            context,
            android.R.layout.simple_spinner_item,
            spinnerItems
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        spinnerView.visibility = View.VISIBLE

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val item = spinnerItems[position]
                for (dialogInfo in pageConstraints.dialoges) {
                    if (dialogInfo.title.isNullOrEmpty()) continue
                    if(dialogInfo.title == item) {
                        parserDialogInfo(dialogInfo)
                        break
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        return true
    }

    private fun parserDialogInfo(dialogInfo: DialogInComponent) {
        val isColumnOver = isAnyColumnOverTwoThird(dialogInfo)
        for (columnInfo in dialogInfo.columnes) {
            val columnView = LinearLayout(context)
            columnView.orientation = LinearLayout.VERTICAL
            if(isColumnOver) columnView.orientation = LinearLayout.HORIZONTAL
            columnView.setPadding(20, 20, 20, 20)

            val titleView = TextView(context)
            titleView.text = columnInfo.title

            columnView.addView(titleView)

            val controlsView = LinearLayout(context)
            controlsView.orientation = LinearLayout.VERTICAL
            columnView.addView(controlsView)

            for (controlInfo in columnInfo.controls) {
                makeControlView(controlInfo)?.let { controlView ->
                    controlsView.addView(controlView)
                }
            }

            containerView.addView(columnView)
        }
    }

    private fun makeControlView(controlInfo: ControllInfo): View? {
        var targetCtrl: Component? = null

        for (component in pageTemplate.components){
            if(component.id == controlInfo.id) {
                targetCtrl = component
                break
            }
        }

        //라디오 버튼인지 판단


        // 컨트롤러 추가

        return null
    }


    private fun isAnyColumnOverTwoThird(dialogInfo: DialogInComponent): Boolean {

        val screenWidth = Resources.getSystem().displayMetrics.widthPixels
        val threshold = (screenWidth * 2) / 3   // 화면의 2/3

        // TextView 기본 텍스트 크기 = 16sp 기준
        val paint = TextPaint().apply {
            textSize = 16f * Resources.getSystem().displayMetrics.scaledDensity
        }

        for (columnInfo in dialogInfo.columnes) {

            val title = columnInfo.title ?: ""
            val textWidth = paint.measureText(title)

            if (textWidth >= threshold) {
                return true    // 조건 충족 즉시 true
            }
        }

        return false // 전체 검색 후 조건 만족 없음
    }
}