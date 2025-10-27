package com.procedure.mobile1.dialog

import android.content.res.Resources
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.*
import androidx.fragment.app.DialogFragment
import com.procedure.mobile1.R
import com.procedure.mobile1.isPhone
import com.procedure.mobile1.showMessageDialog

data class ItemSet1313(
    val prefixFormId: String,
    val elements: Array<String>
)

class Check1313OXFragment(
    private val keyType: String,
    private val previousAnswers: Map<Int, String>
) : DialogFragment() {
    val bg1 = Color.LTGRAY
    val bg2 = Color.BLUE
    val txt1 = Color.DKGRAY
    val txt2 = Color.WHITE

    private val answers = arrayOf("O", "X")

    private val questions: Map<String, ItemSet1313> = mapOf(
        "다빈도 지적사항" to
                ItemSet1313(
                    "A080100010_lab_",
                    arrayOf(
                        "장비의 진입로와 작업장에서의 주행로를 확보하고, 다짐도, 노폭, 경사도 등의 상태를 점검하는가?",
                        "지반의 종류에 따라 굴착면의 기울기를 준수 하는가?",
                        "되메움 토사가 붕괴되거나 흘러내릴 위험은 없는가?",
                        "토사의 하역작업을 할 때에는 관계근로자 외 출입금지를 위한 표지판의 설치, 신호수의 배치 등의 안전조치를 하는가?",
                        "비계기둥은 수직도를 유지하여 설치하며, 필요 시 임시 가새를 설치하였는가?",
                        "비계 구조물에 체인블럭을 설치하여 작업을 수행 시 비계 하중을 견디지 못하고 무너질 위험은 없는가?",
                        "외부 물건 적재 시 받침목을 사용하여 적재 하는가?",
                        "컨테이너 등 외부 설치 시 고정(앵커볼트 등)은 되어 있는가?",
                    )
                ),
        "수력/양수" to
                ItemSet1313(
                    "A080100010_lab_",
                    arrayOf(
                        "119안전센터와의 원거리 위치한 사업소 특성상 응급환자 발생 시 대비 응급조치 교육을 수행하는가?",
                        "지하터널 내부 작업 조명등은 적절하게 설치되어 있는가?(적정조도확보)",
                        "터널 내부 화재 및 정전 대비 교육 또는 훈련은 수행하고 있는가?",
                        "작업자∙장비 통로와 간섭이 되지 않게 적재 장소를 정하였는가?",
                        "댐체 내부 세이스슬래브 안전 점검 시 통행로는 확보되어 있는가?",
                        "댐 시설물 주변 안전난간은 견고하게 설치되어 있는가?",
                        "댐 시술물 주변 추락위험 경고 표지판은 설치되어 있는가?",
                        "펌프터빈실 축 주변 안전난간은 견고하게 설치되어 있는가?",
                        "수압철관 계단 안전난간은 견고하게 설치되어 있는가?",
                        "수압철관 옆 휴게시설(계단참) 설치 상태는 양호한가?"
                    )
                ),
        "자재운반" to
                ItemSet1313(
                    "A080100009_lab_",
                    arrayOf(
                        "자재의 너비, 길이, 형상 등 주변 통로를 고려하여 적재 하였는가?",
                        "불안정할 정도로 높이 쌓아 올리지 않도록 하였는가?(무리한 고단적재 금지)",
                        "편하중이 발생하지 않도록 적재 하였는가?",
                        "작업자∙장비 통로와 간섭이 되지 않게 적재 장소를 정하였는가?",
                        "화물 적재에 의한 주의 표지판 등이 가려져 있지 않도록 하였는가?",
                        "평평한 바닥에 적재 및 아웃트리거 설치가 양호한가?",
                        "적재 장소에 출입 금지 표시판은 설치되어 있는가?",
                        "높이 2m 이상 하적단과 인접 하적단 사이 간격은 10cm 이상 유지하는가?, 하적단은 로프나 망 등으로 고정하는가?",
                        "컨테이너 등 외부 설치 시 받침목을 사용하여 우수에 피해가 없도록 하였는가?",
                        "자재 적재 시 침하 우려가 없는 튼튼한 기반에 적재하는가?"
                    )
                ),
        "정리정돈" to
                ItemSet1313(
                    "A080100001_lab_",
                    arrayOf(
                        "폭 80cm 이상의 안전한 통로가 개설되어 있는가?",
                        "물건이 방치되어 있지 않은가?",
                        "요철, 부분적 경사 등 불안전한 상태는 없는가?",
                        "통로에 불안전한 코드, 호스 및 배관은 없는가?",
                        "출입구의 넓이는 충분한가?",
                        "출입구에 방해물은 없는가?",
                        "불필요한 물건은 놓여 있지 않는가?",
                        "요철이 있지 않는가?",
                        "기름이나 물은 흐르지 않는가?",
                        "코드, 호스, 및 배관 등이 불안전하지 않는가?",
                        "위험한 유해물은 지정장소의 정해진 용기에 담겨져 있는가?",
                        "전원스위치, 소화기, 방화설비, 비상구 등 앞에는 물건이 놓여 있지 않는가?",
                        "청소상태는 양호한가?",
                        "쓰레기, 먼지가 쌓여 있지 않는가?",
                        "기계설비 주위는 깨끗이 청소되어 있는가?",
                        "폐품이나 오물 등은 버릴 장소가 지정되어 내용물이 표시된 적절한 용기에 담겨졌거나 지나치게 많이 쌓여 있지 않나?",
                        "기름걸레는 뚜껑이 있는 불연성용기에 담겨져 있는가?",
                        "폐품, 오물은 버리는 곳의 정리정돈 상태는 양호한가?",
                        "청소용구는 지정된 장소에 잘 보고나되어 있는가?"
                    )
                ),
        "통로" to
                ItemSet1313(
                    "A080100002_lab_",
                    arrayOf(
                        "작업자 및 근로자 통행로는 확보되어 있는가?",
                        "통행로 바닥 청결 상태는 양호한가?\n(이물질에 의한 미끄러짐 가능성이 있는가?)",
                        "작업장에서 도구 및 장비의 낙하로 하부 공간의 통행로나 작업자 근처로 낙하될 가능성이 있는가?",
                        "조명등 설치 시 견고하게 고정되지 않아 조명등이 떨어지거나 받침대가 넘어짐 위험은 없는가?",
                        "자재 임시보관함 등이 통행로와 간섭되지 않도록 설치되어 있는가?",
                        "배관 및 밸브 스템이 작업자 통행에 간섭이 될 경우 부딪힘 주의 표시가 설치∙부착되어 있는가?",
                        "안전난간 고정 상태가 양호한가?(흔들림이 없는가)",
                        "안전난간 설치 구간 내 추락 가능한 개구부가 있는가?",
                        "그레이팅이 규격에 맞게 설치되어 흔들림 없이 고정되어 있는가?",
                        "개인보호구 미착용하고 어두운 장소 이동 중 부딪히거나 걸려 넘어질 위험은 없는가?",
                        "출입문 및 비상구 등의 현장 관리상태가 양호한가?(도어클러저 등)",
                        "주요 설비(소화전 등) 앞에 물건을 적재하지 않도록 하였는가?",
                        "임시 자재 적재 상태는 양호한가?(무리한 고단 적재, 통행로 간섭 등)"
                    )
                ),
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
        return inflater.inflate(R.layout.dialog_check1313_ox, container, false)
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

        if (questions.containsKey(keyType).not()) {
            Log.e("Check1313OXFragment", "Invalid keyType: $keyType")

            showMessageDialog(
                requireContext(),
                "오류",
                "유효하지 않은 키 타입입니다: $keyType"
            )

            dismiss()
            return
        }
        questions[keyType]!!.elements.forEachIndexed { index, question ->
            val questionView =
                inflater.inflate(R.layout.item_question_with_ox, container, false)

            val layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            val topMargin = if (index == 0) 0 else 4.dpToPx()
            val bottomMargin =
                if (index == questions[keyType]!!.elements.lastIndex) 0 else 4.dpToPx()
            layoutParams.setMargins(0, topMargin, 0, bottomMargin)
            questionView.layoutParams = layoutParams


            val tvQuestion = questionView.findViewById<TextView>(R.id.tvQuestion)
            tvQuestion.text = question

            val buttonO = questionView.findViewById<Button>(R.id.button_o)
            val buttonX = questionView.findViewById<Button>(R.id.button_x)

            buttonO.visibility = View.VISIBLE
            buttonX.visibility = View.VISIBLE

            val prevAnswer = previousAnswers[index + 1]
            highlightSelectedButton(prevAnswer, buttonO, buttonX)

            val buttons =
                listOf(buttonO to answers[0], buttonX to answers[1])
            buttons.forEach { (button, answer) ->
                button.setOnClickListener {
                    highlightSelectedButton(answer, buttonO, buttonX)

                    parentFragmentManager.setFragmentResult("1313OXKey", Bundle().apply {
                        putString("form_id", "${questions[keyType]!!.prefixFormId}${index + 1}")
                        putString("value", answer)
                    })
                }
            }

            container.addView(questionView)
        }

    }

    private fun highlightSelectedButton(
        selectedAnswer: String?,
        btn1: Button,
        btn2: Button
    ) {
        val buttons = listOf(btn1, btn2)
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

