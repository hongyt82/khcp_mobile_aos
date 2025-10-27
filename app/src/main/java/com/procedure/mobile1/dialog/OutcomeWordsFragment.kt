package com.procedure.mobile1.dialog

import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.*
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.procedure.mobile1.R
import com.procedure.mobile1.WordsItem
import com.procedure.mobile1.WordsListItemAdapter
import com.procedure.mobile1.createRetrofitService
import com.procedure.mobile1.isPhone
import com.procedure.mobile1.parseJsonWordsList
import com.procedure.mobile1.showMessageDialog
import kotlinx.coroutines.launch

class OutcomeWordsFragment : DialogFragment() {
    private var wordsList = listOf<WordsItem>()
    private var PRCDOC_UNQ_KY_VAL: Int = -1
    private var INPUT_WORDS: String = ""
    private var RequestKey: String = ""
    private var docIndex: Int = -1
    private var mergeValue = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_words_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<ImageButton>(R.id.close_button).setOnClickListener {
            dismiss()
        }

        val bundle = arguments
        if (bundle != null) {
            PRCDOC_UNQ_KY_VAL = bundle.getInt("PRCDOC_UNQ_KY_VAL")
            INPUT_WORDS = bundle.getString("WORDS", "")
            RequestKey = bundle.getString("RequestKey", "")
            docIndex = bundle.getInt("docIndex", -1)
            mergeValue = bundle.getBoolean("mergeValue", false)
        }

        getData()
    }

    private fun getData() {
        val service = createRetrofitService()

        lifecycleScope.launch {
            try {
                val xmlData = service.getWordsList("M", PRCDOC_UNQ_KY_VAL)

                wordsList = parseJsonWordsList(xmlData)

                val gridView: GridView = requireView().findViewById(R.id.gridView)
                val adapter = WordsListItemAdapter(requireContext(), wordsList, INPUT_WORDS)
                gridView.adapter = adapter
                gridView.setOnItemClickListener { _, _, position, _ ->
                    parentFragmentManager.setFragmentResult(RequestKey, Bundle().apply {
                        val selectedWord = wordsList[position].WRGD_CTT

                        putInt("docIndex", docIndex)

                        Log.d("DAON debug", "INPUT_WORDS: $INPUT_WORDS")
                        if(INPUT_WORDS.isNotEmpty()) {
                            if (!INPUT_WORDS.contains(selectedWord)) {
                                INPUT_WORDS += ",  $selectedWord"
                            }
                        } else {
                            INPUT_WORDS = selectedWord
                        }

                        if(mergeValue) {
                            putString("value", INPUT_WORDS)
                        }
                        else {
                            putString("value", wordsList[position].WRGD_CTT)
                        }

                        adapter.changeBackground(INPUT_WORDS)
                    })

                    return@setOnItemClickListener
                }

                val noList: TextView = requireView().findViewById(R.id.no_data)

                if (wordsList.isEmpty()) {
                    noList.visibility = View.VISIBLE
                    gridView.visibility = View.GONE
                } else {
                    noList.visibility = View.GONE
                    gridView.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                showMessageDialog(
                    requireActivity(),
                    "오류",
                    "데이터를 불러오는데 실패했습니다."
                )
            }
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
