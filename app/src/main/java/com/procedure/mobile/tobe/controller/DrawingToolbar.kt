package com.procedure.mobile.tobe.controller

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import com.procedure.mobile.R

class DrawingToolbar  @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    enum class COLOR { BLACK, RED, BLUE, GREEN, YELLOW, GRAY }
    enum class THICKNESS { T1, T2, T3, T4, T5 }
    enum class SEL_TOOL {PEN, ERASER}

    private val spinnerColor: Spinner
    private val spinnerThickness: Spinner
    private val btnPen: Button
    private val btnEraser: Button
    private val btnClose: Button
    private val btnClear: Button
    private val btnUndo: Button
    private val btnRedo: Button
    private val swithDrawing: Switch

    private var selTool = SEL_TOOL.PEN
        set(value) {
            field = value
            when (value){
                SEL_TOOL.PEN -> {
                    btnPen.isEnabled = false
                    btnEraser.isEnabled = true
                }
                SEL_TOOL.ERASER -> {
                    btnPen.isEnabled = true
                    btnEraser.isEnabled = false
                }
            }
        }

    var onCloseClicked: (() -> Unit)? = null
    var onPenSelected: (() -> Unit)? = null
    var onEraserSelected: (() -> Unit)? = null
    var onColorChanged: ((COLOR) -> Unit)? = null
    var onThicknessChanged: ((THICKNESS) -> Unit)? = null
    var onClearClicked: (() -> Unit)? = null
    var onRedoClicked: (() -> Unit)? = null
    var onUndoClicked: (() -> Unit)? = null
    var onChangeMode: ((Boolean) -> Unit)? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.view_drawing_toolbar, this, true)

        spinnerColor = findViewById(R.id.spinnerColor)
        spinnerThickness = findViewById(R.id.spinnerThickness)
        btnPen = findViewById(R.id.btnPen)
        btnEraser = findViewById(R.id.btnEraser)
        btnClose = findViewById(R.id.btnClose)
        btnClear = findViewById(R.id.btnClear)
        btnUndo = findViewById(R.id.btnUndo)
        btnRedo = findViewById(R.id.btnRedo)
        swithDrawing = findViewById(R.id.switchDrawing)
        swithDrawing.isChecked = true

        setupColorSpinner()
        setupThicknessSpinner()

        btnPen.setOnClickListener {
            selTool = SEL_TOOL.PEN
            onPenSelected?.invoke()
        }
        btnEraser.setOnClickListener {
            selTool = SEL_TOOL.ERASER
            onEraserSelected?.invoke()
        }
        btnClear.setOnClickListener {
            onClearClicked?.invoke()
        }
        btnRedo.setOnClickListener {
            onRedoClicked?.invoke()
        }
        btnUndo.setOnClickListener {
            onUndoClicked?.invoke()
        }

        btnClose.setOnClickListener {
            onCloseClicked?.invoke()
        }

        swithDrawing.setOnCheckedChangeListener { compoundButton, isChecked ->
            if (!isChecked) {
                spinnerColor.visibility = GONE
                spinnerThickness.visibility = GONE
                btnPen.visibility = GONE
                btnEraser.visibility = GONE
                btnClear.visibility = GONE
                btnUndo.visibility = GONE
                btnRedo.visibility = GONE
            } else {
                spinnerColor.visibility = VISIBLE
                spinnerThickness.visibility = VISIBLE
                btnPen.visibility = VISIBLE
                btnEraser.visibility = VISIBLE
                btnClear.visibility = VISIBLE
                btnUndo.visibility = VISIBLE
                btnRedo.visibility = VISIBLE
            }
            onChangeMode?.invoke(isChecked)
        }
    }

    private fun setupColorSpinner() {
        val colors = COLOR.values().map { it.name }
        spinnerColor.adapter =
            ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, colors)
        spinnerColor.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                onColorChanged?.invoke(COLOR.values()[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupThicknessSpinner() {
        val thicknesses = THICKNESS.values().map { it.name }
        spinnerThickness.adapter =
            ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, thicknesses)
        spinnerThickness.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                onThicknessChanged?.invoke(THICKNESS.values()[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
}