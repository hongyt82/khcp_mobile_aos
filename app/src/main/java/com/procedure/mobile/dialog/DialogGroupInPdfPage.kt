package com.procedure.mobile.dialog

import android.content.Context
import android.content.res.Resources
import android.os.Bundle
import android.text.TextPaint
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.children
import androidx.core.view.marginRight
import androidx.fragment.app.DialogFragment
import com.procedure.mobile.R
import com.procedure.mobile.common.DO_Checkbox
import com.procedure.mobile.common.DO_CircleSlash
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

        if(!parserSpinner()) {
            pageConstraints.dialoges?.get(0)?.let { dialogInfo ->
                parserDialogInfo(dialogInfo)
            }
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
        containerView.removeAllViews()

        Log.d("GROUP", "isColumnOver = ${isColumnOver}")

        for (columnInfo in dialogInfo.columnes) {
            Log.d("GROUP", "columnInfo.title ${columnInfo.title}")

            val columnView = LinearLayout(context)
            columnView.orientation = LinearLayout.HORIZONTAL
            if(isColumnOver) columnView.orientation = LinearLayout.VERTICAL
            columnView.setPadding(20, 20, 20, 20)

            val titleView = TextView(context).apply{
                text = columnInfo.title
                if (!isColumnOver) {
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 20, 0)
                    layoutParams = params
                }
            }

            columnView.addView(titleView)

            val controlsView = LinearLayout(context)
            controlsView.orientation = LinearLayout.HORIZONTAL
            columnView.addView(controlsView)

            for (controlInfo in columnInfo.controls) {
                val listComponent = findRadio(controlInfo)
                Log.d("GROUP", "listComponent size= ${listComponent.size}")
                addComponentInColumnView(listComponent, controlsView)
            }

            containerView.addView(columnView)
        }
    }

    private fun addComponentInColumnView(listComponent: List<Component>, parentsView: ViewGroup) {
        listComponent.forEach { component ->

            when (component.type) {
                "textbox" -> {
                    val textView = EditText(context).apply{
                        tag = component
                        setText(component.value)
                        //height = 50
                        width = (component.width * height/component.height).toInt()
                    }

                    parentsView.addView(textView)
                }
                "checkbox" -> {
                    val checkbox = DO_Checkbox(context).apply{
                        tag = component
                        setCheckedDrawable(ContextCompat.getDrawable(context, R.drawable.checkbox_checked))
                        setUncheckedDrawable(ContextCompat.getDrawable(context, R.drawable.checkbox_unchecked))

                        when(component.value )
                        {
                            "y" -> isChecked = true
                            else -> isChecked = false
                        }

                        val params = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        params.setMargins(10, 0, 0, 0)
                        layoutParams = params

                        width = 30
                        height = 30
                    }
                    parentsView.addView(checkbox)

                    checkbox.setOnClickListener {
                        if (checkbox.isChecked) {
                            component.value = "y"
                            val listComponent = findRadio(ControllInfo(component.id, null, null))
                            listComponent.forEach { subcp ->
                                if (subcp.id != component.id){
                                    subcp.value = "n"

                                    parentsView.children.forEach { view ->
                                        if (view is DO_Checkbox) {
                                            val cp = view.tag as Component
                                            if (cp.id == subcp.id) {
                                                view.isChecked = false
                                            }
                                        }
                                    }
                                }
                            }

                        } else {
                            component.value = "n"
                        }
                    }
                }
                "circleslash" -> {
                    val circleslash = DO_CircleSlash(context).apply {
                        tag = component
                        when(component.value) {
                            "c" -> state = DO_CircleSlash.State.Cirecle
                            "cs" -> state = DO_CircleSlash.State.CircleSliash
                            "na" -> state = DO_CircleSlash.State.NA
                            else -> state = DO_CircleSlash.State.None
                        }
                    }
                    parentsView.addView(circleslash)
                }
            }
        }
    }

    private fun findRadio(controlInfo: ControllInfo):List<Component> {
        val ctrlInfos: MutableList<ControllInfo> = mutableListOf()
        ctrlInfos.add(controlInfo)

        //라디오 버튼인지 판단
        pageConstraints.components.forEach { component ->
            if (component.id == controlInfo.id) {
                component.groupby?.forEach { group ->
                    ctrlInfos.add(group)
                }
            }else{
                var isGroup = false
                component.groupby?.forEach { group ->
                    if (controlInfo.id == group.id) isGroup =true
                }
                if (isGroup) {
                    if (component.id!=null)
                        ctrlInfos.add(ControllInfo(component.id, null, null))
                    component.groupby?.forEach { group ->
                        ctrlInfos.add(group)
                    }
                }
            }
        }

        // 컨트롤러 추가
        val listComponent: MutableList<Component> = mutableListOf()
        pageTemplate.components.forEach { component ->
            ctrlInfos.forEach { ci ->
                if (component.id == ci.id) {
                    listComponent.add(component)
                }
            }
        }

        return listComponent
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