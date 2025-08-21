package com.procedure.mobile.dialog

import android.content.res.Resources
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.*
import androidx.fragment.app.DialogFragment
import com.procedure.mobile.R
import com.procedure.mobile.isPhone

class Check7105Fragment(
    private val parentId: String,
    private val page: Int,
    private val disable7105Items: Map<Int, Array<Int>>,
    private val previousAnswers: Map<Int, String>
) : DialogFragment() {
    val bg1 = Color.LTGRAY
    val bg2 = Color.BLUE
    val txt1 = Color.DKGRAY
    val txt2 = Color.WHITE

    private val answers = arrayOf("문제없음", "자체점검 시 조치완료", "정밀 재점검 필요")

    private val questions = arrayOf(
        "화학물질의 이송배관∙접합부 및 밸브 등 관련설비의 부식 등으로 인한 유출∙누출 여부",
        "고체 상태 화학물질의 용기를 밀폐한 상태로 보관하고 있는지 여부",
        "액체∙기체 상태의 화학물질을 완전히 밀폐한 상태로 보관하고 있는지 여부",
        "화학물질의 보관용기가 파손 또는 부식되거나 균열이 발생하였는지 여부",
        "탱크로리, 트레일러 등 화학물질 운반장비의 부식∙손상∙노후화 여부",
        "물 반응성 물질이나 인화성 고체의 물 접촉으로 인한 화재∙폭발 가능성이 있는지 여부",
        "인화성 액체의 증기 또는 인화성 가스가 공기 중에 존재하여 화재∙폭발 가능성이 있는지 여부",
        "자연발화의 위험이 있는 물질이 취급시설 및 장비주변에 존재함에 따라 화재∙폭발 가능성이 있는지 여부",
        "누출감지장치, 안전밸브, 경보기 및 온도∙압력계기가 정상적으로 작동하는지 여부",
        "법 제14조 제2항에 따라 환경부장관이 고시한 개인보호장구가 본래의 성능을 유지하는지 여부",
        "화학물질 저장∙보관설비의 부식∙손상∙균열등으로 인한 유출∙누출이 있는지 여부",
        "방류벽, 트렌치(도랑 형식의 배수설비)등 액체 화학물질의 누출확산을 방지하기 위한 집수시설이 본래의 성능을 유지하는지 여부"
    )

    override fun onStart() {
        super.onStart()

        if (isPhone) {
//            dialog?.window?.setLayout(
//                resources.getDimensionPixelSize(R.dimen.dialog_7105_width_phone),
//                ViewGroup.LayoutParams.WRAP_CONTENT
//            )
            dialog?.window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        } else {
            dialog?.window?.setLayout(
                resources.getDimensionPixelSize(R.dimen.dialog_7105_width),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_check7105, container, false)
    }

    fun Int.dpToPx(): Int =
        (this * Resources.getSystem().displayMetrics.density).toInt()


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val inflater = requireActivity().layoutInflater
        val container = view.findViewById<LinearLayout>(R.id.questionContainer)
        val closeButton = view.findViewById<ImageButton>(R.id.close_button)

        closeButton.setOnClickListener {
            dismiss()
        }

        questions.forEachIndexed { index, question ->
            val questionView =
                inflater.inflate(R.layout.item_question_with_buttons, container, false)

            val layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            val topMargin = if (index == 0) 0 else 4.dpToPx()
            val bottomMargin = if (index == questions.lastIndex) 0 else 4.dpToPx()
            layoutParams.setMargins(0, topMargin, 0, bottomMargin)
            questionView.layoutParams = layoutParams

            val tvQuestion = questionView.findViewById<TextView>(R.id.tvQuestion)
            tvQuestion.text = question

            val btn1 = questionView.findViewById<Button>(R.id.btnAnswer1)
            val btn2 = questionView.findViewById<Button>(R.id.btnAnswer2)
            val btn3 = questionView.findViewById<Button>(R.id.btnAnswer3)
            val na = questionView.findViewById<TextView>(R.id.tvNA)

            if (disable7105Items[page]!!.contains(index + 1)) {
                na.visibility = View.VISIBLE
                btn1.visibility = View.GONE
                btn2.visibility = View.GONE
                btn3.visibility = View.GONE
            } else {
                na.visibility = View.GONE
                btn1.visibility = View.VISIBLE
                btn2.visibility = View.VISIBLE
                btn3.visibility = View.VISIBLE

                val prevAnswer = previousAnswers[index]
                highlightSelectedButton(prevAnswer, btn1, btn2, btn3)

                val buttons = listOf(btn1 to answers[0], btn2 to answers[1], btn3 to answers[2])
                buttons.forEach { (button, answer) ->
                    button.setOnClickListener {
                        highlightSelectedButton(answer, btn1, btn2, btn3)

                        parentFragmentManager.setFragmentResult("7105Key", Bundle().apply {
                            putString("form_id", "${parentId}_${index + 1}")
                            putString("value", answer)
                        })
                    }
                }
            }

            container.addView(questionView)
        }
    }

    private fun highlightSelectedButton(
        selectedAnswer: String?,
        btn1: Button,
        btn2: Button,
        btn3: Button
    ) {
        val buttons = listOf(btn1, btn2, btn3)
        val answerList = answers.toList()

        buttons.forEachIndexed { index, button ->
            if (answerList[index] == selectedAnswer) {
                button.setTextColor(txt2)
                button.setBackgroundColor(bg2)
            } else {
                button.setTextColor(txt1)
                button.setBackgroundColor(bg1)
            }
        }
    }
}

