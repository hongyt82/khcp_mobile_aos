package com.procedure.mobile1.dialog

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.*
import androidx.fragment.app.DialogFragment
import com.procedure.mobile1.R
import com.procedure.mobile1.isPhone
import java.util.Calendar

class Check3691OOverallFragment : DialogFragment() {
    val bg1 = Color.LTGRAY
    val bg2 = Color.BLUE
    val txt1 = Color.DKGRAY
    val txt2 = Color.WHITE

    private lateinit var daySpinner: Spinner
    private lateinit var setContentLayout: LinearLayout

    private var selectedDay: Int = 1

    private lateinit var sets: MutableList<MutableList<Element>>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_check3691o_overall, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        daySpinner = view.findViewById(R.id.day_spinner)
        setContentLayout = view.findViewById(R.id.set_content_layout)

        val days = (1..31).toList()
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, days)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        daySpinner.adapter = adapter

        val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        daySpinner.setSelection(adapter.getPosition(today))

        daySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                selectedDay = days[position]

                updateSetContent()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        view.findViewById<ImageButton>(R.id.close_button).setOnClickListener {
            dismiss()
        }

        val bundle = arguments
        if (bundle != null) {
            sets = bundle.getSerializable("items") as MutableList<MutableList<Element>>

            Log.e("DAON sets", sets.toString())
        }
    }

    private fun updateSetContent() {
        val currentSet = sets[selectedDay - 1]

        setContentLayout.removeAllViews()
        currentSet.forEach { element ->
            val itemView =
                layoutInflater.inflate(R.layout.item_set_element, setContentLayout, false)
            val keyText = itemView.findViewById<TextView>(R.id.key_text)
            val buttonO = itemView.findViewById<Button>(R.id.button_o)
            val buttonX = itemView.findViewById<Button>(R.id.button_x)
            val buttonNA = itemView.findViewById<Button>(R.id.button_na)

            keyText.text = element.title

            when (element.value) {
                "O" -> {
                    buttonO.setBackgroundColor(bg2)
                    buttonO.setTextColor(txt2)
                    buttonX.setBackgroundColor(bg1)
                    buttonX.setTextColor(txt1)
                    buttonNA.setBackgroundColor(bg1)
                    buttonNA.setTextColor(txt1)
                }

                "X" -> {
                    buttonO.setBackgroundColor(bg1)
                    buttonO.setTextColor(txt1)
                    buttonX.setBackgroundColor(bg2)
                    buttonX.setTextColor(txt2)
                    buttonNA.setBackgroundColor(bg1)
                    buttonNA.setTextColor(txt1)
                }

                "NA" -> {
                    buttonO.setBackgroundColor(bg1)
                    buttonO.setTextColor(txt1)
                    buttonX.setBackgroundColor(bg1)
                    buttonX.setTextColor(txt1)
                    buttonNA.setBackgroundColor(bg2)
                    buttonNA.setTextColor(txt2)
                }

                else -> {
                    buttonO.setBackgroundColor(bg1)
                    buttonO.setTextColor(txt1)
                    buttonX.setBackgroundColor(bg1)
                    buttonX.setTextColor(txt1)
                    buttonNA.setBackgroundColor(bg1)
                    buttonNA.setTextColor(txt1)
                }
            }

            buttonO.setOnClickListener {
                if(element.value == "O") {
                    element.value = ""
                } else {
                    element.value = "O"
                }

                updateSetContent()
            }

            buttonX.setOnClickListener {
                if(element.value == "X") {
                    element.value = ""
                } else {
                    element.value = "X"
                }

                updateSetContent()
            }

            buttonNA.setOnClickListener {
                if(element.value == "NA") {
                    element.value = ""
                } else {
                    element.value = "NA"
                }

                updateSetContent()
            }

            parentFragmentManager.setFragmentResult("3691OOverallKey", Bundle().apply {
                putString("value", element.value)
                putString("form_id", element.formId)
                putString("page", "39")
            })

            setContentLayout.addView(itemView)
        }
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
