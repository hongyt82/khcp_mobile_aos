package com.procedure.mobile1.dialog

import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.DialogFragment
import com.procedure.mobile1.R
import com.procedure.mobile1.isPhone

class Check7581S01Fragment : DialogFragment() {
    val bg1 = Color.LTGRAY
    val bg2 = Color.BLUE
    val txt1 = Color.DKGRAY
    val txt2 = Color.WHITE

    private lateinit var setContentLayout: LinearLayout
    private lateinit var tvLocation: TextView

    private var location: String = ""
    private var appearanceValue: String = ""
    private var obstacleValue: String = ""
    private var operationValue: String = ""
    private var waterValue: String = ""
    private var judgementValue: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_check7581_01, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvLocation = view.findViewById(R.id.tv_location)
        setContentLayout = view.findViewById(R.id.set_content_layout)

        view.findViewById<Button>(R.id.close_button).setOnClickListener {
            dismiss()
        }

        view.findViewById<Button>(R.id.confirm_button).setOnClickListener {
            parentFragmentManager.setFragmentResult("7581_01_Dialog", Bundle().apply {
                putString("appearance", appearanceValue)
                putString("obstacle", obstacleValue)
                putString("operation", operationValue)
                putString("water", waterValue)
                putString("judgement", judgementValue)
            })
            dismiss()
        }

        arguments?.let {
            location = it.getString("location", "")
            appearanceValue = it.getString("value1", "")
            obstacleValue = it.getString("value2", "")
            operationValue = it.getString("value3", "")
            waterValue = it.getString("value4", "")
            judgementValue = it.getString("value5", "")
        }

        tvLocation.text = location

        updateSetContent()
    }

    private fun updateSetContent() {
        setContentLayout.removeAllViews()

        addStatusItem("외관상태", appearanceValue, "양호", "불량") { newVal ->
            appearanceValue = newVal
        }

        addStatusItem("주변장애물", obstacleValue, "무", "유") { newVal ->
            obstacleValue = newVal
        }

        addStatusItem("동작상태", operationValue, "양호", "불량") { newVal ->
            operationValue = newVal
        }

        addStatusItem("수질상태", waterValue, "양호", "불량") { newVal ->
            waterValue = newVal
        }

        addStatusItem("판정", judgementValue, "만족", "불만족") { newVal ->
            judgementValue = newVal
        }
    }

    private fun addStatusItem(
        title: String,
        currentValue: String,
        option1: String,
        option2: String,
        onValueChanged: (String) -> Unit
    ) {
        val itemView = layoutInflater.inflate(R.layout.item_status_element, setContentLayout, false)

        val keyText = itemView.findViewById<TextView>(R.id.key_text)
        val buttonX = itemView.findViewById<Button>(R.id.rb_option1)
        val buttonO = itemView.findViewById<Button>(R.id.rb_option2)

        keyText.text = title
        buttonX.text = option1
        buttonO.text = option2

        when (currentValue) {
            option1 -> {
                buttonX.setBackgroundColor(bg2)
                buttonX.setTextColor(txt2)
                buttonO.setBackgroundColor(bg1)
                buttonO.setTextColor(txt1)
            }
            option2 -> {
                buttonX.setBackgroundColor(bg1)
                buttonX.setTextColor(txt1)
                buttonO.setBackgroundColor(bg2)
                buttonO.setTextColor(txt2)
            }
            else -> {
                buttonX.setBackgroundColor(bg1)
                buttonX.setTextColor(txt1)
                buttonO.setBackgroundColor(bg1)
                buttonO.setTextColor(txt1)
            }
        }

        buttonX.setOnClickListener {
            if (currentValue == option1) {
                onValueChanged("")
            } else {
                onValueChanged(option1)
            }

            updateSetContent()
        }

        buttonO.setOnClickListener {
            if (currentValue == option2) {
                onValueChanged("")
            } else {
                onValueChanged(option2)
            }

            updateSetContent()
        }

        setContentLayout.addView(itemView)
    }

    override fun onStart() {
        super.onStart()

        if (isPhone) {
            dialog?.window?.setLayout(
                resources.getDimensionPixelSize(R.dimen.dialog_7103_width_phone),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        } else {
            dialog?.window?.setLayout(
                resources.getDimensionPixelSize(R.dimen.dialog_7103_width),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }
}
