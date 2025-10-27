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

data class ItemSet1315(
    val prefixFormId: String,
    val elements: Array<String>
)

class Check1315OXFragment(
    private val keyType: String,
    private val previousAnswers: Map<Int, String>
) : DialogFragment() {
    val bg1 = Color.LTGRAY
    val bg2 = Color.BLUE
    val txt1 = Color.DKGRAY
    val txt2 = Color.WHITE

    private val answers = arrayOf("O", "X")

    private val questions: Map<String, ItemSet1315> = mapOf(
        "가스용접장치" to
                ItemSet1315(
                    "A080900013_tbx_",
                    arrayOf(
                        "호수와 취관은 손상∙마모 등에 의하여 가스 등이 누출할 우려가 없는 것을 사용",
                        "취관 및 호스의 상호 접촉부분은 호스밴드, 호스클립 등 조임기구를 사용하여 가스 누출이 없는지 확인",
                        "호스에 가스 등을 공급하는 경우에는 미리 그 호스에서 가스등이 방출되지 않도록 확인",
                        "가스 등의 공급에 대한 오조작을 방지하기 위한 표시",
                        "작업을 중단하거나 마치고 작업장소를 떠날 경우에는 가스 등 공급구의 밸브나 콕을 필히 차단",
                        "가스 등의 분기관은 전용 접속기구를 사용하여 불량체결방지, 서로 다른 색상의 배관∙호스의 사용 및 꼬리표 부착",
                        "통풍이나 환기가 충분한 장소에 보관",
                        "화기 사용 장소나 부근에 보관 금지",
                        "인화성 액체를 취급하는 장소 및 그 부근에 보관금지",
                        "용기의 온도를 섭씨 40도 이하로 유지",
                        "전도의 위험이 없도록 보관",
                        "충격으로부터 보호",
                        "용해아세틸렌의 용기는 세워서 보관",
                        "용기의 부식∙마모 또는 변형상태를 점검",
                        "화기작업에 따른 인근 인화성 액체에 대한 방호조치 및 소화기구 비치",
                        "용접불티 비산방지덮개, 용접방화포 등 불꽃, 불티 등 비산방지조치 실시",
                        "인화성 액체의 증기가 남아 있지 않도록 환기 등의 조치, 통풍 또는 환기를 위하여 산소 사용금지"
                    )
                ),
        "고소작업대(시저형)" to
                ItemSet1315(
                    "A080900001_tbx_",
                    arrayOf(
                        "안전인증 여부 확인\n* 2009.1.1 이후 제조∙출고된 제품에 한함",
                        "과상승방지장치가 기준에 맞게 설치되고 원활하에 동작",
                        "제어장치는 우발적인 동작이 방지되는 연동구조로 설치",
                        "풋스위치는 미끄럼방지 표면 구조이고 제어 연동 해제 사용 금지",
                        "출입문은 자동으로 닫히는 구조일 것",
                        "비상정지장치 작동 시 원활하게 동작",
                        "작업대의 안전난간은 견고하게 설치",
                        "정격하중 초과 시 과부하방지장치는 정상 동작",
                        "작업대의 작동을 알리는 경보장치 정상 동작",
                        "유압계통 이상 시 작업대 떨어짐 방지를 위한 낙하방지밸브 설치",
                        "힌지부 등 균열 유무 확인"
                    )
                ),
        "고속절단기" to
                ItemSet1315(
                    "A080900009_tbx_",
                    arrayOf(
                        "원형톱의 방호덮개 부착 여부",
                        "원형톱의 견고한 부착여부",
                        "원형톱의 균열 확인",
                        "전원케이블 절연상태는 양호한지 확인",
                        "본체 외함 접지 및 누전차단기에 접속하여 사용",
                        "전원케이블은 발에 걸리지 않도록 정리하여 사용",
                        "귀마개, 보안경, 방진마스크 착용 표지 부착"
                    )
                ),
        "공기압축기" to
                ItemSet1315(
                    "A080900010_tbx_",
                    arrayOf(
                        "체결볼트, 너트 풀림 및 파손이 없을 것",
                        "용접이음부위, 노즐부위, 밸브 또는 콕의 설치부위 등에서 누설, 누유의 흔적이 없을 것",
                        "유면계, 압력계, 온도계의 손상, 부직, 파손 등이 없고 작동상태가 적정할 것(지시바늘이 휘거나 떨림이 없을 것)",
                        "벨트 및 풀리 회전부에는 덮개 또는 방호울이 설치되고 벨트의 장력은 적정할 것",
                        "압력스위치는 적정압력에서 확실히 작동하며 접점 등의 손상이 없을 것",
                        "언로드밸브는 설정압력에서 정확히 열리고 닫힐 것",
                        "안전밸브(압력방출장치) 설정상태\n - 안전밸브 압력조정을 임의로 할 수 없도록 봉인되어 있을 것\n - 설정압력은 최고사용압력의 110%를 초과하지 않을 것",
                        "흡입필터 및 오일필터는 과도한 오염, 손상 등이 없을 것",
                        "시동 및 정지가 정상 작동되고 비상정지 상태가 양호할 것",
                        "운전 시 이상음 및 과도한 진동이 없을 것",
                        "윤활유 주유상태가 양호하고 이물질 혼입, 변색, 오염이 없을 것",
                        "드레인 밸브를 열어 드레인 시킨 후 다시 닫아서 작동 시 이상이 없을 것",
                        "이름판이 견고하게 부착되어 있을 것",
                        "덮개판, 플랜지 등의 체결상태, 가스켓 파손 등에 의한 누설이 없을 것",
                        "밸브, 베어링, 케이싱, 임펠라 등 외관 점검 시 심한 손상, 마모, 부식, 오염이 없을 것"
                    )
                ),
        "공작기계(드릴)" to
                ItemSet1315(
                    "A080900004_tbx_",
                    arrayOf(
                        "자율안전확인신고 여부 확인\n* '13.3.1 제조∙출고된 제품에 한함",
                        "비상정지버튼이 정상적으로 작동하는지 확인",
                        "본체 외함 접지 확인",
                        "발생되는 칩의 길이가 짧도록 드릴날 끝을 손질하고 주기적으로 점검",
                        "드릴날이 무뎌지거나 나링 빠져 사용이 불가능한 것은 폐기",
                        "드릴날과 척 또는 소켓의 장착면이 정확히 접촉되어 있는지 확인 후 회전시켜 이상여부 확인",
                        "구동부 및 동력전달부의 풀리, 벨트, 체인 등에는 고정 방호덮개를 설치",
                        "가공작업 및 칩 배출에 방해되지 않는 범위 내에 방호덮개 설치",
                        "방호덮개 앞부분은 근로자가 작업사항을 잘 볼 수 있도록 투명판 등을 설치",
                        "공작물 고정을 위한 바이스 고정대의 기능확인",
                        "전원케이블의 손상 여부 확인",
                        "보안경 착용 표지 부착"
                    )
                ),
        "공작기계(선반)" to
                ItemSet1315(
                    "A080900003_tbx_",
                    arrayOf(
                        "자율안전확인신고 여부 확인\n* '13.3.1 제조∙출고된 제품에 한함",
                        "비상정지버튼은 쉽게 조작할 수 있도록 잘 보이는 위치에 부착",
                        "비상정지버튼이 정상적으로 작동하는지 확인",
                        "본체 외함 접지 확인",
                        "칩 비산 방지장치(커버 등) 설치 확인",
                        "칩브레이커 부착 여부 확인",
                        "선반의 기어박스 위 등에 작업공구 등을 올려두지 않도록 정리정돈 및 청결 유지",
                        "칩 제거를 위한 전용 브러시 등의 비치 여부 확인",
                        "보안경 착용 표지 부착"
                    )
                ),
        "공작기계(평삭_형삭_밀링기)" to
                ItemSet1315(
                    "A080900005_tbx_",
                    arrayOf(
                        "자율안전확인신고 여부 확인\n* '13.3.1 제조∙출고된 제품에 한함",
                        "비상정지버튼이 정상적으로 작동하는지 확인",
                        "벨트, 풀리 등이 외부로 노출되어 있지 않은지 확인",
                        "조작 판넬에 시동(ON), 정지(OFF) 스위치의 동작상태 및 표시가 되어있는지 확인",
                        "스위치 커버가 파손되지 않았는지 확인",
                        "전선의 연결상태가 양호한지 확인",
                        "접지선이 연결되어 있는지 확인",
                        "배선의 피복에 손상된 부분은 없는지 확인",
                        "작업장 주변 정리정돈은 되어 있는지 확인\n - 절삭유 등 방치",
                        "기계 청소, 정비 시 전원 차단 후 점검 중 표지판 설치토록 표지판의 비치",
                        "보안경 착용 표지 부착"
                    )
                ),
        "목재가공용기계(둥근톱)" to
                ItemSet1315(
                    "A080900007_tbx_",
                    arrayOf(
                        "자율안전확인신고 여부 확인\n* '13.3.1 제조∙출고된 제품에 한함",
                        "톱날은 양호하고 조임 너트는 완전히 조였는지 확인",
                        "분할날과 톱날 원주면과의 거리는 적정한지(12mm이내 권장) 확인",
                        "분할날이 톱 뒷날의 2/3 이상을 덮고 있는지 확인",
                        "가동식 또는 고정식 톱날접촉예방장치 설치 여부",
                        "동력전달부의 벨트, 풀리 등에 울, 덮개 등의 방호조치 여부",
                        "가공재 반발 방지를 위한 반발예방장치 설치 여부",
                        "동력차단 후 10초 이내에 톱날의 회전을 정지시킬 수 있는 성능의 브레이크 설치",
                        "전기배선, 외함접지, 누락차단기 등 전기감전 예방조치가 되어 있는지 확인",
                        "귀마개, 보안경, 방진마스크 착용 표지 부착",
                        "작업장 주변 정리정돈 실시(목분진 화재 및 넘어짐 예방 차원)"
                    )
                ),
        "보일러" to
                ItemSet1315(
                    "A080900011_lab_",
                    arrayOf(
                        "점화 전 충분히 환기",
                        "급수탱크 수위가 정상상태 인지 수시 확인",
                        "점화에 실패한 경우 계속해서 연료를 공급하지 말고 환기 후 다시 점화",
                        "기기를 가동시킬 때 주위를 정돈하고, 불필요한 물건을 제거한 후 조",
                        "보일러 소음으로 인한 청력손실 예방을 위해 귀마개∙귀덮개를 착용",
                        "노내의 점검 시에는 입회인을 꼭 대기시킨 후 작업 실시",
                        "보일러 내에서 증발이 시작되면 소정압력에 달할 때까지 보일러의 압력, 수위의 움직임 및 연소상태 감시",
                        "일정압력으로 상승 후 수면 측정장치의 기능, 수위검출기의 작동상황, 연료차단밸브의 기능 등을 점검 후 송기 시작",
                        "수위검출기나 조절기를 너무 신뢰하지 말고 수면계를 수시로 확인",
                        "점화 전 또는 보일러에 따라 정지 시에도 노내 및 연도 내의 충분한 환기를 확인",
                        "매연(그을음) 퇴적에 주의하여 퇴적한 매연에 의한 착화를 방지",
                        "버너의 청소를 주기적으로 실시",
                        "연소 안전장치는 그 기능을 잃은 채로 보일러 운전 강행을 금지",
                        "화염검출기로 화염의 유무를 검출하고, 검출부의 오손, 소손 등의 유무 및 검출기능을 점검",
                        "연료차단밸브는 정기적으로 그 기능, 누설 및 이물질의 유무를 점검하고 청소 실시",
                        "조정, 정비, 수리, 청소 등 작업 시 LOTO(잠금장치 및 표지판)",
                        "정비 등을 위한 계단, 사다리, 작업대 등 안전시설의 유무를 확인"
                    )
                ),
        "연삭기" to
                ItemSet1315(
                    "A080900006_tbx_",
                    arrayOf(
                        "자율안전확인신고 여부 확인\n* '13.3.1 제조∙출고된 제품에 한함",
                        "연삭숫돌 파괴로 인한 파편의 비산을 효과적으로 방지할 수 있는 방호덮개 부착 여부",
                        "작업대 부착 여부 (숫돌과의 간격은 3mm 이내)",
                        "연삭숫돌의 균열은 없는지 확인(타음 검사 실시)",
                        "프레임은 견고하게 부착되어 있는지 확인",
                        "연삭숫돌의 측면을 사용하지 않는지 확인",
                        "전기배선 절연상태는 양호하고, 접지 및 누전차단기를 설치하여 사용하는지 확인",
                        "연삭 시 발생하는 파편과 스파크로부터 얼굴, 눈 등을 보호하기 위한 투명 스크린의 설치 여부",
                        "연삭 또는 연마작업이 이루어지는 부위에서 적정한 조도가 이루어지고 있는지 확인",
                        "사용 전 시운전 실시(숫돌교체 후 3분이상, 작업시작 전 1분이상)",
                        "보안경 착용 표지 부착"
                    )
                ),
        "예초기" to
                ItemSet1315(
                    "A080900012_tbx_",
                    arrayOf(
                        "엔진부에 방호덮개 부착 여부",
                        "본체와 등 받침대의 고정상태는 양호한지 확인",
                        "연료(가솔린) 주유 시 화재 위험은 없는지 확인",
                        "스위치의 작동상태는 양호한지 확인",
                        "장시간 사용으로 근골격계 질환 발생의 위험은 없는지 확인",
                        "작업자는 적정 보호구(보안면, 안전모 등) 착용",
                        "2인 이상 동시 작업 시 충분한 거리(15m이상) 유지",
                        "예초기를 들고 이동할 경우 주변 작업자에게 위험을 미치지 않도록 하는지 확인(날에 커버를 씌우고 이동, 날을 지면으로 향하게 하여 이동 등)",
                        "벌, 독충, 뱀 등의 출몰에 대비할 수 있도록 복장과 마음가짐(대응조치 등)을 갖춤",
                        "이물질 제거를 위한 수리, 청소 작업 시 전원을 차단하고 작업"
                    )
                ),
        "컨베이어" to
                ItemSet1315(
                    "A080900008_tbx_",
                    arrayOf(
                        "자율안전확인신고 여부 확인\n* '13.3.1 제조∙출고된 제품에 한함",
                        "끼임점 등 위험구역에 방호울 및 방호가드 설치 유무 확인",
                        "컨베이어 청소작업 시 전원차단, 잠금장치 및 \"작업중\" 표시",
                        "운반물 이탈을 방지하기 위한 조치 여부",
                        "경사/수직 컨베이어는 정전, 전압강하 등에 의한 화물 또는 운반구의 이탈 및 역주행을 방지하기 위한 장치 설치",
                        "컨베이어 위 건널다리 및 점검통로 주변 안전난간 설치",
                        "컨베이어 보수점검을 위한 통로 설치 확인",
                        "컨베이어 전 라인에 비상정지 장치 설치 및 작동여부 확인",
                        "벨트의 적정한 장력 유지",
                        "컨베이어 아래 화물이 떨어질 수 있는 장소에 낙하방지 조치여부 확인",
                        "테일풀리, 헤드풀리, 리턴롤러 등의 끼임점에 방호울 및 방호가드 설치 여부",
                        "컨베이어 하부 끼임 등의 위험이 있는 부분으로 통행금지, 낙하물 방지조치 여부"
                    )
                ),
        "크레인/호이스트" to
                ItemSet1315(
                    "A080900002_tbx_",
                    arrayOf(
                        "안전인증 여부 확인\n* 2009.1.1 이후 제조∙출고된 제품에 한함",
                        "정격하중, 운전속도 및 경고표지 등 부착 여부 확인",
                        "호이스트 및 부속품이 습기, 마모 또는 부식 환경으로부터 손상 또는 열화되었는지 여부 확인",
                        "전기, 유압 또는 공압 등의 작동에너지를 공급하는 장치에 이상이 있는지 확인",
                        "정격하중 초과 인양 시 정지하는 과부하방지장치 정상 작동 여부 확인",
                        "와이어로프가 너무 많이 감기거나 풀리는 것을 방지하는 권과방지장치 기능의 이상유무 확인",
                        "크레인 훅 해지장치 부착 및 정상작동 상태",
                        "위급 시 정지할 수 있는 비상정지장치 정상작동 상태",
                        "브레이크, 클러치 및 운전장치 기능의 이상유무 확인",
                        "기타 안전장치가 정상기능을 유지하고 있는지 확인",
                        "주행로의 상측 및 트롤 리가 횡행하는 레일의 상태",
                        "와이어로프가 통하고 있는 곳의 상태",
                        "와이어로프 건전성 확인\n가. 다음의 와이어로프는 사용해서는 안됨\n이음매가 있는 것, 와이어로프의 한 꼬임(스트랜드에서 끊어진 소선의 수가 10퍼센트 이상인 것, 지름의 감소가 공칭지름의 7퍼센트를 초과하는 것, 꼬인 것, 심하게 변형되거나 부식된 것, 열과 전기충격에 의해 손상된 것\n나. 로프 끝부분의 소선은 절단, 부식, 킹크 등이 없고, 단말 고정 장치의 손상, 풀림, 탈락 등이 없을 것"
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
        return inflater.inflate(R.layout.dialog_check1315_ox, container, false)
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
            Log.e("Check1315OXFragment", "Invalid keyType: $keyType")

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

                    parentFragmentManager.setFragmentResult("1315OXKey", Bundle().apply {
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

