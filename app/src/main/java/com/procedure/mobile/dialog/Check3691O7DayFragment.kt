package com.procedure.mobile.dialog

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.*
import androidx.fragment.app.DialogFragment
import com.procedure.mobile.R
import com.procedure.mobile.isPhone
import org.json.JSONArray

class Check3691O7DayFragment(private var formValues: String) : DialogFragment() {
    val bg1 = Color.LTGRAY
    val bg2 = Color.BLUE
    val txt1 = Color.DKGRAY
    val txt2 = Color.WHITE

    private lateinit var itemListLayout: LinearLayout
    private lateinit var classificationButtonsLayout: LinearLayout
    private lateinit var subcategoryButtonsLayout: LinearLayout
    private lateinit var positionButtonsLayout: LinearLayout
    private var selectedWeek: Int = 1

    private var selectedPosition: Position? = null
    private var selectedClassification: Classification? = null
    private var selectedSubcategory: Subcategory? = null
    private val selectedItemsMap = mutableMapOf<String, MutableMap<String, SelectedItem>>()
    private var selectedItems = mutableMapOf<String, SelectedItem>()

    data class Position(val name: String, val classifications: List<Classification>)

    data class Classification(
        val name: String,
        val subcategories: List<Subcategory>
    )

    data class Subcategory(
        val name: String,
        val items: List<Item>
    )

    data class Item(
        val name: String,
        val id: String,
        val page: String,
        val hogi: String = "공통"
    )

    data class SelectedItem(
        val itemId: String,
        var selectedValue: String? = null
    )

    val positions = listOf(
        Position(
            "RO 1", listOf(
                Classification(
                    "PAB", listOf(
                        Subcategory(
                            "58", listOf(
                                Item("HD-7 보조충전펌프실-03", "A130200001_tbx_DB_9", "34"),
                                Item("HD-8 충전펌프실-01B", "A130200001_tbx_DB_14", "34"),
                                Item("HD-9 충전펌프실-01A", "A130200001_tbx_DB_19", "34"),
                                Item("HD-13 격납용기살수펌프실-A", "A130200001_tbx_DB_24", "34")
                            )
                        ),
                        Subcategory(
                            "68", listOf(
                                Item("HD-14 격납용기살수 펌프실-B", "A130200001_tbx_DB_29", "34"),
                                Item("HD-15 저압안전주입 펌프실-A", "A130200001_tbx_DB_34", "34"),
                                Item("HD-16 저압안전주입 펌프실-B", "A130200001_tbx_DB_39", "34"),
                                Item("HD-24 배관터널", "A130200001_tbx_DB_44", "34"),
                            )
                        ),
                        Subcategory(
                            "100", listOf(
                                Item("HD-79 계단", "A130200001_tbx_DB_49", "34"),
                                Item("HD-80 계단", "A130200001_tbx_DB_54", "34"),
                                Item("SD-01 배관통과지역", "A130200001_tbx_DB_59", "34"),
                            )
                        ),
                        Subcategory(
                            "125", listOf(
                                Item("HD-125 계단", "A130200001_tbx_DB_64", "34"),
                                Item("HD-126 계단", "A130200001_tbx_DB_69", "34","5"),
                                Item("HD-135 배선실-A", "A130200001_tbx_DB_74", "34","5"),
                                Item("HD-907 배선실-B", "A130200001_tbx_DB_79", "34","5"),
                            )
                        ),
                        Subcategory(
                            "144", listOf(
                                Item("HD-918 배선실-B", "A130200001_tbx_DB_84", "34", "6"),
                                Item("HD-919 배선실-A", "A130200001_tbx_DB_89", "34", "6"),
                                Item("HD-148 공기조화설비실", "A130200001_tbx_DB_94", "34"),
                                Item("HD-164 청정가스실", "A130200002_tbx_DB_9", "35"),
                            )
                        ),
                    )
                ),
                Classification(
                    "SAB", listOf(
                        Subcategory(
                            "100",
                            listOf(Item("HD-247 계단", "A130200002_tbx_DB_14", "35"))
                        )
                    )
                )
            )
        ),
        Position(
            "RO 2", listOf(
                Classification(
                    "PAB", listOf(
                        Subcategory(
                            "77",
                            listOf(
                                Item("HD-49 축전지실-A", "A130200003_tbx_DB_9", "36"),
                                Item("HD-50 축전지실-B", "A130200003_tbx_DB_14", "36"),
                                Item("HD-57 TBN 보조급수 펌프실-01B", "A130200003_tbx_DB_19", "36"),
                                Item("HD-58 TBN 보조급수 펌프실-02A", "A130200003_tbx_DB_24", "36"),
                            )
                        ),
                        Subcategory(
                            "100",
                            listOf(
                                Item("HD-100 배관통과지역", "A130200003_tbx_DB_29", "36")
                            )
                        ),
                        Subcategory(
                            "165",
                            listOf(
                                Item("HD-191 HVAC 배관 관통지역", "A130200003_tbx_DB_34", "36"),
                                Item("HD-193 HVAC 배관 관통지역", "A130200003_tbx_DB_39", "36"),
                                Item("HD-194 승강기입구", "A130200003_tbx_DB_44", "36")
                            )
                        ),
                    )
                ),
                Classification(
                    "SAB", listOf(
                        Subcategory(
                            "100",
                            listOf(
                                Item("HD-267 승강기입구", "A130200003_tbx_DB_49", "36")
                            )
                        ),
                    )
                ),
                Classification(
                    "ACB", listOf(
                        Subcategory(
                            "77", listOf(
                                Item("HD-519 계단", "A130200003_tbx_DB_54", "36"),
                                Item("HD-539 계단", "A130200003_tbx_DB_59", "36")
                            )
                        )
                    )
                ),
                Classification(
                    "FHB", listOf(
                        Subcategory(
                            "125",
                            listOf(
                                Item("HD-305 계단", "A130200003_tbx_DB_64", "36"),
                                Item("HD-310 계단", "A130200003_tbx_DB_69", "36")
                            )
                        )
                    )
                )
            )
        ),
        Position(
            "RO 3", listOf(
                Classification(
                    "RWB", listOf(
                        Subcategory(
                            "100",
                            listOf(
                                Item("HD-387 계단", "A130200004_tbx_DB_9", "37")
                            )
                        ),
                        Subcategory(
                            "115",
                            listOf(
                                Item("HD-424 전력케이블통로", "A130200004_tbx_DB_14", "37")
                            )
                        ),
                        Subcategory(
                            "135",
                            listOf(
                                Item("HD-441 계단", "A130200004_tbx_DB_19", "37"),
                                Item("HD-443 계단", "A130200004_tbx_DB_24", "37"),
                            )
                        )
                    )
                )
            )
        ),
        Position(
            "AO 1", listOf(
                Classification(
                    "EDG",
                    listOf(
                        Subcategory(
                            "100",
                            listOf(
                                Item("HD-254 비안전 디젤발전기실", "A130200005_tbx_DB_9", "38")
                            )
                        )
                    )
                ),
                Classification(
                    "ACB",
                    listOf(
                        Subcategory(
                            "120",
                            listOf(
                                Item("HD-604 통로(TSC)", "A130200005_tbx_DB_14", "38")
                            )
                        ),
                    )
                )
            )
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_check3691o_7day, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        positionButtonsLayout = view.findViewById(R.id.position_buttons_layout)
        classificationButtonsLayout = view.findViewById(R.id.classification_buttons_layout)
        subcategoryButtonsLayout = view.findViewById(R.id.subcategory_buttons_layout)
        itemListLayout = view.findViewById(R.id.item_list_layout)

        val week1 = view.findViewById<Button>(R.id.week1_button)
        val week2 = view.findViewById<Button>(R.id.week2_button)
        val week3 = view.findViewById<Button>(R.id.week3_button)
        val week4 = view.findViewById<Button>(R.id.week4_button)
        val week5 = view.findViewById<Button>(R.id.week5_button)

        week1.setOnClickListener {
            selectedWeek = 1
            week1.isEnabled = false
            week2.isEnabled = true
            week3.isEnabled = true
            week4.isEnabled = true
            week5.isEnabled = true

            updatePositionButtons()
        }

        week2.setOnClickListener {
            selectedWeek = 2
            week1.isEnabled = true
            week2.isEnabled = false
            week3.isEnabled = true
            week4.isEnabled = true
            week5.isEnabled = true

            updatePositionButtons()
        }

        week3.setOnClickListener {
            selectedWeek = 3
            week1.isEnabled = true
            week2.isEnabled = true
            week3.isEnabled = false
            week4.isEnabled = true
            week5.isEnabled = true

            updatePositionButtons()
        }

        week4.setOnClickListener {
            selectedWeek = 4
            week1.isEnabled = true
            week2.isEnabled = true
            week3.isEnabled = true
            week4.isEnabled = false
            week5.isEnabled = true

            updatePositionButtons()
        }

        week5.setOnClickListener {
            selectedWeek = 5
            week1.isEnabled = true
            week2.isEnabled = true
            week3.isEnabled = true
            week4.isEnabled = true
            week5.isEnabled = false

            updatePositionButtons()
        }

        week1.performClick()

        view.findViewById<ImageButton>(R.id.close_button).setOnClickListener {
            dismiss()
        }

        initializeFormData()

        updatePositionButtons()
    }

    private fun initializeFormData() {
        val jsonArray = JSONArray(formValues)

        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            val inputObject = jsonObject.getJSONObject("Input")

            inputObject.keys().forEach { key ->
                if (key.contains("_tbx_DB_") && inputObject.getString(key).isNotEmpty()) {
                    selectedItems[key] = SelectedItem(key, inputObject.getString(key))
                }
            }
        }
    }


    private fun updatePositionButtons() {
        positionButtonsLayout.removeAllViews()
        positions.forEach { position ->
            val button = Button(
                ContextThemeWrapper(
                    requireContext(),
                    if (position == selectedPosition) R.style.ButtonStyleA else R.style.ButtonStyleA_Disabled
                ), null, 0
            ).apply {
                text = position.name
                isEnabled = position != selectedPosition
                setOnClickListener { selectPosition(position) }
            }
            positionButtonsLayout.addView(button)
        }
    }

    private fun selectPosition(position: Position) {
        selectedPosition = position
        selectedClassification = null
        selectedSubcategory = null
        updateClassificationButtons()
        subcategoryButtonsLayout.removeAllViews()
        itemListLayout.removeAllViews()
        updatePositionButtons()
    }

    private fun updateClassificationButtons() {
        classificationButtonsLayout.removeAllViews()
        selectedPosition?.classifications?.forEach { classification ->
            val button = Button(
                ContextThemeWrapper(
                    requireContext(),
                    if (classification == selectedClassification) R.style.ButtonStyleB else R.style.ButtonStyleB_Disabled
                ), null, 0
            ).apply {
                text = classification.name
                isEnabled = classification != selectedClassification
                setOnClickListener { selectClassification(classification) }
            }
            classificationButtonsLayout.addView(button)
        }
    }

    private fun selectClassification(classification: Classification) {
        selectedClassification = classification
        updateSubcategoryButtons(classification.subcategories)
        updateClassificationButtons()
        itemListLayout.removeAllViews()
    }

    private fun updateSubcategoryButtons(subcategories: List<Subcategory>) {
        subcategoryButtonsLayout.removeAllViews()
        subcategories.forEach { subcategory ->
            val button = Button(
                ContextThemeWrapper(
                    requireContext(),
                    if (subcategory == selectedSubcategory) R.style.ButtonStyleC else R.style.ButtonStyleC_Disabled
                ), null, 0
            ).apply {
                text = subcategory.name
                isEnabled = subcategory != selectedSubcategory
                setOnClickListener { selectSubcategory(subcategory) }
            }
            subcategoryButtonsLayout.addView(button)
        }
    }

    private fun selectSubcategory(subcategory: Subcategory) {
        selectedSubcategory = subcategory
        updateItemList(subcategory.items)
        updateSubcategoryButtons(selectedClassification?.subcategories ?: listOf())
    }

    private fun updateItemList(items: List<Item>) {
        itemListLayout.removeAllViews()
        items.forEach { item ->
            val itemView =
                layoutInflater.inflate(R.layout.item_selection_row, itemListLayout, false)
            itemView.findViewById<TextView>(R.id.item_name).text = item.name
            if (item.hogi != "공통") {
                itemView.findViewById<TextView>(R.id.item_hogi).text = item.hogi
            }

            val buttonO = itemView.findViewById<Button>(R.id.button_o)
            val buttonX = itemView.findViewById<Button>(R.id.button_x)
            val buttonNA = itemView.findViewById<Button>(R.id.button_na)

            var formId = ""

            val dayId = item.id.substringAfterLast("_")

            if (dayId.isNotEmpty()) {
                val dayIdInt = dayId.toIntOrNull()
                if (dayIdInt != null) {
                    formId = "${item.id.substringBeforeLast("_")}_${dayIdInt + selectedWeek - 1}"
                }
            }

            val selectedItem = selectedItems[formId]

            when (selectedItem?.selectedValue) {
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
                if(selectedItem?.selectedValue == "O") {
                    updateSelection(formId, "", item.page)
                    buttonO.setBackgroundColor(bg1)
                    buttonO.setTextColor(txt1)
                    buttonX.setBackgroundColor(bg1)
                    buttonX.setTextColor(txt1)
                    buttonNA.setBackgroundColor(bg1)
                    buttonNA.setTextColor(txt1)
                } else {
                    updateSelection(formId, "O", item.page)
                    buttonO.setBackgroundColor(bg2)
                    buttonO.setTextColor(txt2)
                    buttonX.setBackgroundColor(bg1)
                    buttonX.setTextColor(txt1)
                    buttonNA.setBackgroundColor(bg1)
                    buttonNA.setTextColor(txt1)
                }
            }

            buttonX.setOnClickListener {
                if(selectedItem?.selectedValue == "X") {
                    updateSelection(formId, "", item.page)
                    buttonO.setBackgroundColor(bg1)
                    buttonO.setTextColor(txt1)
                    buttonX.setBackgroundColor(bg1)
                    buttonX.setTextColor(txt1)
                    buttonNA.setBackgroundColor(bg1)
                    buttonNA.setTextColor(txt1)
                } else {
                    updateSelection(formId, "X", item.page)
                    buttonO.setBackgroundColor(bg1)
                    buttonO.setTextColor(txt1)
                    buttonX.setBackgroundColor(bg2)
                    buttonX.setTextColor(txt2)
                    buttonNA.setBackgroundColor(bg1)
                    buttonNA.setTextColor(txt1)
                }
            }

            buttonNA.setOnClickListener {
                if(selectedItem?.selectedValue == "NA") {
                    updateSelection(formId, "", item.page)
                    buttonO.setBackgroundColor(bg1)
                    buttonO.setTextColor(txt1)
                    buttonX.setBackgroundColor(bg1)
                    buttonX.setTextColor(txt1)
                    buttonNA.setBackgroundColor(bg1)
                    buttonNA.setTextColor(txt1)
                } else {
                    updateSelection(formId, "NA", item.page)
                    buttonO.setBackgroundColor(bg1)
                    buttonO.setTextColor(txt1)
                    buttonX.setBackgroundColor(bg1)
                    buttonX.setTextColor(txt1)
                    buttonNA.setBackgroundColor(bg2)
                    buttonNA.setTextColor(txt2)
                }
            }

            itemListLayout.addView(itemView)
        }
    }

    private fun updateSelection(itemId: String, value: String, page: String) {
        selectedItems[itemId] = SelectedItem(itemId, value)
        selectedClassification?.name?.let {
            selectedItemsMap[it] = selectedItems
        }
        parentFragmentManager.setFragmentResult("3691O7DayKey", Bundle().apply {
            putString("classification", selectedClassification?.name)
            putString("subcategory", selectedSubcategory?.name)
            putString("item_name", selectedItems[itemId]?.itemId)
            putString("value", value)
            putString("form_id", itemId)
            putString("page", page)
        })
    }

    override fun onStart() {
        super.onStart()

        if (isPhone) {
            dialog?.window?.setLayout(
                resources.getDimensionPixelSize(R.dimen.dialog_3691o_width_phone),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        } else {
            dialog?.window?.setLayout(
                resources.getDimensionPixelSize(R.dimen.dialog_3691o_width),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }
}
