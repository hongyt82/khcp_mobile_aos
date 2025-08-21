package com.procedure.mobile.list

import android.content.Context
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.transition.TransitionManager
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridView
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.procedure.mobile.CheckFormTypeItem
import com.procedure.mobile.CheckFormTypeListItemAdapter
import com.procedure.mobile.dialog.ColorPickerDialogFragment
import com.procedure.mobile.MasterActivity
import com.procedure.mobile.event.OnReloadInterface
import com.procedure.mobile.R
import com.procedure.mobile.layout.SizableGridView
import com.procedure.mobile.layout.TabListFragment
import com.procedure.mobile.layout.TabStatusManager
import com.procedure.mobile.createRetrofitService
import com.procedure.mobile.parseCheckFormTypeList
import com.procedure.mobile.showMessageDialog
import kotlinx.coroutines.launch

class ListCheckFormTypeFragment : Fragment(), OnReloadInterface, SizableGridView {
    private var items = listOf<CheckFormTypeItem>()
    private var parentTag: String? = null
    private var isLeft: Boolean? = null
    private var isExpanded = true

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var selectedType: SharedPreferences

    companion object {
        fun newInstance(isLeft: Boolean, tag: String): ListCheckFormTypeFragment {
            val fragment = ListCheckFormTypeFragment()
            val args = Bundle()
            args.putString("tag", tag)
            args.putBoolean("isLeft", isLeft)
            fragment.arguments = args
            return fragment
        }
    }

    override fun setGridViewColumns(columns: Int) {
        val gridView: GridView = requireView().findViewById(R.id.gridView)
        gridView.numColumns = columns
    }

    override fun reload() {
        activity?.runOnUiThread {
            getData()
        }
    }

    private fun getData() {
        val service = createRetrofitService()

        lifecycleScope.launch {
            try {
                val xmlData = service.getCheckFormTypeList()

                items = parseCheckFormTypeList(xmlData)

                TabStatusManager.getElementByParentTag(parentTag ?: "")?.let { tabStatus ->
                    if (tabStatus.formType != null) {
                        val item =
                            items.find { it.FRM_UNQ_KY_VAL.toString() == tabStatus.formType.toString() }

                        if (item == null) {
                            return@launch
                        }

                        val fragment = ListCheckFragment.newInstance(
                            isLeft!!,
                            parentTag ?: "",
                            tabStatus.formType.toString(),
                            item
                        )

                        val parentFragment = parentFragment as? TabListFragment
                        parentFragment?.setFragment(fragment)

                        return@launch
                    }
                }

                val docNoList = items.map { it.PRCDOC_NO }.distinct().sorted()

                val formTypeChipGroup: ChipGroup =
                    requireView().findViewById(R.id.form_type_chip_group)
                formTypeChipGroup.visibility = View.VISIBLE

                for (docNo in docNoList) {
                    val button =
                        MaterialButton(requireContext(), null, R.attr.materialButtonOutlinedStyle)
                    button.text = docNo

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 8, 0)
                    button.layoutParams = params

                    button.setPadding(2, 0, 2, 0)

                    val chip = Chip(requireContext())
                    chip.text = docNo
                    chip.isCheckable = true
                    chip.isCloseIconVisible = true
                    chip.closeIcon = requireContext().getDrawable(R.drawable.baseline_color_lens_24)

                    val defaultColor =
                        ContextCompat.getColor(requireContext(), R.color.item_background)
                    val storedColor = sharedPreferences.getInt(docNo, defaultColor)
                    chip.chipBackgroundColor = ColorStateList.valueOf(storedColor)

                    chip.chipStrokeColor = ColorStateList.valueOf(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.item_border
                        )
                    )
                    chip.chipStrokeWidth = 1f

                    if (isColorDark(storedColor)) {
                        chip.setTextColor(Color.WHITE)
                    } else {
                        chip.setTextColor(Color.BLACK)
                    }

                    val savedChips = sharedPreferences.getString("Chips", "")?.split(",")?.toMutableList()

                    if (savedChips?.contains(docNo)!!) {
                        chip.isChecked = true
                    }

                    chip.setEnsureMinTouchTargetSize(false)

                    formTypeChipGroup.addView(chip)

                    chip.setOnCloseIconClickListener {
                        showColorPickerDialog(chip, docNo)
                    }

                    chip.setOnClickListener {
                        val editor = sharedPreferences.edit()
                        val chips = sharedPreferences.getString("Chips", "")?.split(",")?.toMutableList()

                        if (chip.isChecked) {
                            if (!chips?.contains(docNo)!!) {
                                chips.add(docNo)
                            }
                        } else {
                            chips?.remove(docNo)
                        }

                        editor.putString("Chips", chips?.joinToString(",") ?: "")
                        editor.apply()

                        filterByChips()
                    }
                }

                val gridView: GridView = requireView().findViewById(R.id.gridView)
                gridView.numColumns =
                    if (isLeft == true) (activity as MasterActivity).leftGridColumns else (activity as MasterActivity).rightGridColumns

                val adapter =
                    CheckFormTypeListItemAdapter(requireContext(), items, sharedPreferences)
                gridView.adapter = adapter
                gridView.setOnItemClickListener { _, _, position, _ ->
                    val fragment = ListCheckFragment.newInstance(
                        isLeft!!,
                        parentTag ?: "",
                        items[position].FRM_UNQ_KY_VAL.toString(),
                        items[position]
                    )

                    TabStatusManager.setElement(
                        parentTag ?: "",
                        isLeft!!,
                        formType = items[position].FRM_UNQ_KY_VAL.toString()
                    )

                    val parentFragment = parentFragment as? TabListFragment
                    parentFragment?.setFragment(fragment)

                    return@setOnItemClickListener
                }

                if (items.isEmpty()) {
                    val noList: TextView = requireView().findViewById(R.id.no_data)
                    noList.visibility = View.VISIBLE
                    gridView.visibility = View.GONE
                }

                filterByChips()
            } catch (e: Exception) {
                showMessageDialog(
                    requireActivity(),
                    "오류",
                    "데이터를 불러오는데 실패했습니다."
                )
            }
        }
    }

    private fun filterByChips() {
        val gridView: GridView = requireView().findViewById(R.id.gridView)

        val formTypeChipGroup: ChipGroup =
            requireView().findViewById(R.id.form_type_chip_group)

        val selectedChipTexts = formTypeChipGroup.checkedChipIds.map {
            formTypeChipGroup.findViewById<Chip>(it).text.toString()
        }

        val filteredItems = items.filter {
            selectedChipTexts.isEmpty() || selectedChipTexts.contains(it.PRCDOC_NO)
        }

        val adapter = CheckFormTypeListItemAdapter(
            requireContext(),
            filteredItems,
            sharedPreferences
        )

        gridView.adapter = adapter
        gridView.setOnItemClickListener { _, _, position, _ ->
            val fragment = ListCheckFragment.newInstance(
                isLeft!!,
                parentTag ?: "",
                filteredItems[position].FRM_UNQ_KY_VAL.toString(),
                filteredItems[position]
            )

            TabStatusManager.setElement(
                parentTag ?: "",
                isLeft!!,
                formType = filteredItems[position].FRM_UNQ_KY_VAL.toString()
            )

            val parentFragment = parentFragment as? TabListFragment
            parentFragment?.setFragment(fragment)

            return@setOnItemClickListener
        }
    }

    private fun isColorDark(color: Int): Boolean {
        val darkness =
            1 - (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255
        return darkness >= 0.5
    }

    private fun showColorPickerDialog(chip: Chip, docNo: String) {
        val dialog = ColorPickerDialogFragment { selectedColor ->
            val editor = sharedPreferences.edit()

            if (selectedColor == null) {
                editor.remove(docNo)
                editor.apply()

                val defaultColor =
                    ContextCompat.getColor(requireContext(), R.color.item_background)
                chip.chipBackgroundColor = ColorStateList.valueOf(defaultColor)
                chip.setTextColor(Color.BLACK)

                filterByChips()

                return@ColorPickerDialogFragment
            }

            editor.putInt(docNo, selectedColor)
            editor.apply()

            chip.chipBackgroundColor = ColorStateList.valueOf(selectedColor)

            if (isColorDark(selectedColor)) {
                chip.setTextColor(Color.WHITE)
            } else {
                chip.setTextColor(Color.BLACK)
            }

            filterByChips()

        }
        dialog.show(childFragmentManager, "colorPicker")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        parentTag = arguments?.getString("tag")
        isLeft = arguments?.getBoolean("isLeft") ?: true

        sharedPreferences =
            requireContext().getSharedPreferences("ChipPreferences", Context.MODE_PRIVATE)

        selectedType = requireContext().getSharedPreferences("SelectedType", Context.MODE_PRIVATE)

        return inflater.inflate(R.layout.fragment_list_check, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val step2: LinearLayout = view.findViewById(R.id.step2)
        step2.visibility = View.GONE

        val toggleButton: ImageButton = view.findViewById(R.id.toggleButton)
        val toggleLayout: ChipGroup = view.findViewById(R.id.form_type_chip_group)

        toggleButton.setOnClickListener {
            TransitionManager.beginDelayedTransition(toggleLayout.parent as ViewGroup)

            if (isExpanded) {
                toggleLayout.visibility = View.GONE
                toggleButton.setImageResource(R.drawable.baseline_keyboard_arrow_down_24)
            } else {
                toggleLayout.visibility = View.VISIBLE
                toggleButton.setImageResource(R.drawable.baseline_keyboard_arrow_up_24)
            }
            isExpanded = !isExpanded
        }

        TabStatusManager.printAllElements()

        getData()
    }
}