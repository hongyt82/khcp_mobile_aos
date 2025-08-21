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
import java.util.Calendar

class Check3691OFragment(private var formValues: String) : DialogFragment() {
    val bg1 = Color.LTGRAY
    val bg2 = Color.BLUE
    val txt1 = Color.DKGRAY
    val txt2 = Color.WHITE

    private lateinit var itemListLayout: LinearLayout
    private lateinit var classificationButtonsLayout: LinearLayout
    private lateinit var subcategoryButtonsLayout: LinearLayout
    private lateinit var positionButtonsLayout: LinearLayout
    private lateinit var daySpinner: Spinner
    private var selectedDay: Int = 1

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
                                Item("HD-3 계단", "A130100001_tbx_DB_4", "11"),
                                Item("HD-4 계단", "A130100001_tbx_DB_35", "11"),
                                Item("HD-10 A계열 B계열 통로", "A130100001_tbx_DB_66", "11"),
                                Item("HD-11 고압안전주입 펌프실-A", "A130100001_tbx_DB_97", "11"),
                                Item("HD-12 고압안전주입 펌프실-B", "A130100001_tbx_DB_128", "11"),
                                Item("HD-19 계단", "A130100001_tbx_DB_159", "11"),
                                Item("HD-20 계단", "A130100001_tbx_DB_190", "11"),
                                Item("HD-21 소방펌프실", "A130100001_tbx_DB_221", "11"),
                                Item("HD-37 PAB 58ft / SAB 55ft 연결", "A130100001_tbx_DB_252", "11")
                            )
                        ),
                        Subcategory(
                            "100", listOf(
                                Item("SD-80 변환기실", "A130100001_tbx_DB_283", "11"),
                                Item("SD-81 변환기실", "A130100001_tbx_DB_314", "11"),
                                Item("SD-82 변환기실", "A130100001_tbx_DB_345", "11"),
                                Item("SD-86 변환기실", "A130100001_tbx_DB_376", "11"),
                                Item("SD-92 PAB/ACB 연결", "A130100001_tbx_DB_407", "11"),
                                Item("HD-71 안전등급 축전지실", "A130100001_tbx_DB_438", "11"),
                                Item("HD-72 안전등급 축전지실", "A130100001_tbx_DB_469", "11"),
                                Item("HD-73 통로", "A130100001_tbx_DB_500", "11"),
                                Item("HD-74 통로", "A130100002_tbx_DB_4", "12"),
                                Item("HD-75 계단", "A130100002_tbx_DB_35", "12"),
                                Item("HD-76 계단", "A130100002_tbx_DB_66", "12"),
                                Item("HD-81 스위치기어실-A", "A130100002_tbx_DB_97", "12"),
                                Item("HD-82 스위치기어실-B", "A130100002_tbx_DB_128", "12"),
                                Item("HD-83 안전등급 축전지실", "A130100002_tbx_DB_159", "12"),
                                Item("HD-84 안전등급 축전지실", "A130100002_tbx_DB_190", "12"),
                                Item("HD-85 전기정비사무실", "A130100002_tbx_DB_221", "12"),
                                Item("HD-86 정밀계측장비실", "A130100002_tbx_DB_252", "12"),
                                Item("HD-87 스위치기어실 A, B 연결", "A130100002_tbx_DB_283", "12"),
                                Item("HD-90 100ft PAB 및 SAB 연결", "A130100002_tbx_DB_314", "12"),
                                Item("HD-94 승강기입구", "A130100002_tbx_DB_345", "12"),
                                Item("HD-95 승강기입구", "A130100002_tbx_DB_376", "12"),
                                Item("HD-102 계단", "A130100002_tbx_DB_407", "12"),
                                Item("HD-103 계단", "A130100002_tbx_DB_438", "12"),
                                Item("HD-106 HVAC 배관 통과지역", "A130100002_tbx_DB_469", "12"),
                                Item("HD-107 HVAC 배관 통과지역", "A130100002_tbx_DB_500", "12"),
                                Item("HD-108 HVAC 배관 통과지역", "A130100003_tbx_DB_4", "13"),
                                Item("HD-109 HVAC 배관 통과지역", "A130100003_tbx_DB_35", "13"),
                                Item("HD-112 HVAC 공기 흡입구 터널", "A130100003_tbx_DB_66", "13"),
                                Item("HD-113 HVAC 공기 흡입구 터널", "A130100003_tbx_DB_97", "13"),
                                Item("HD-908 전선통과지역-A", "A130100003_tbx_DB_128", "13"),
                                Item("HD-909 전선통과지역-B", "A130100003_tbx_DB_159", "13"),
                                Item("HD-910 케이블 트레이 터널", "A130100003_tbx_DB_190", "13"),
                                Item("HD-920 배관통과지역", "A130100003_tbx_DB_221", "13"),
                            )
                        ),
                        Subcategory(
                            "125", listOf(
                                Item("HD-119 HVAC 배관 통과지역", "A130100003_tbx_DB_252", "13"),
                                Item("HD-120 HVAC 배관 통과지역", "A130100003_tbx_DB_283", "13"),
                                Item("HD-121 계단", "A130100003_tbx_DB_314", "13"),
                                Item("HD-122 계단", "A130100003_tbx_DB_345", "13"),
                                Item("HD-123 계측 정비실", "A130100003_tbx_DB_376", "13", "5"),
                                Item("HD-124 계측정비 관리사무실", "A130100003_tbx_DB_407", "13", "5"),
                                Item("HD-127 원격 안전정지 판넬실-A", "A130100003_tbx_DB_438", "13"),
                                Item("HD-128 원격 안전정지 판넬실-B", "A130100003_tbx_DB_469", "13"),
                                Item("HD-129 계측장비 사무실/기록실", "A130100004_tbx_DB_4", "14", "5"),
                                Item("HD-130 전기실", "A130100004_tbx_DB_35", "14", "5"),
                                Item("HD-131 승강기입구", "A130100004_tbx_DB_66", "14"),
                                Item("HD-132 승강기입구", "A130100004_tbx_DB_97", "14"),
                                Item("HD-133 계단", "A130100004_tbx_DB_128", "14"),
                                Item("HD-134 계단", "A130100004_tbx_DB_159", "14"),
                                Item("HD-136 배선실 A 및 B 연결", "A130100004_tbx_DB_190", "14"),
                                Item("HD-137 HVAC 배관 통과지역", "A130100004_tbx_DB_221", "14"),
                                Item("HD-138 HVAC 배관 통과지역", "A130100004_tbx_DB_252", "14"),
                                Item("HD-139 원격 안전정지 판넬실 A", "A130100004_tbx_DB_283", "14"),
                                Item("HD-140 배선실 A 및 B 연결", "A130100004_tbx_DB_314", "14"),
                                Item("HD-905 전자기기 사무실/기록실", "A130100004_tbx_DB_345", "14", "5"),
                                Item("HD-906 전기실", "A130100004_tbx_DB_376", "14", "5"),
                                Item("HD-911 전기 기기실-A", "A130100004_tbx_DB_407", "14"),
                                Item("HD-912 전기 기기실-B", "A130100004_tbx_DB_438", "14"),
                                Item("HD-914 계측기 정비실", "A130100004_tbx_DB_469", "14", "6"),
                                Item("HD-915 계측기 정비실", "A130100005_tbx_DB_4", "15", "6"),
                                Item("HD-916 계측기 정비실", "A130100005_tbx_DB_35", "15", "6"),
                                Item("HD-921 터빈정비실", "A130100005_tbx_DB_66", "15", "6"),
                                Item("HD-922 NSSS 정비실", "A130100005_tbx_DB_97", "15", "6")
                            )
                        ),
                        Subcategory(
                            "144", listOf(
                                Item("HD-143 주제어실 통로", "A130100005_tbx_DB_128", "15"),
                                Item("HD-144 주제어실 통로", "A130100005_tbx_DB_159", "15"),
                                Item("HD-145 계단", "A130100005_tbx_DB_190", "15"),
                                Item("HD-146 계단", "A130100005_tbx_DB_221", "15"),
                                Item("HD-159 주제어실 관리지역", "A130100005_tbx_DB_252", "15"),
                                Item("HD-160 주제어실 관리지역", "A130100005_tbx_DB_283", "15"),
                                Item("HD-173 원자로정지 스위치 기어실", "A130100005_tbx_DB_314", "15"),
                                Item("HD-174 원자로정지 스위치 기어실", "A130100005_tbx_DB_345", "15"),
                                Item("HD-176 원자로정지 스위치 기어실", "A130100005_tbx_DB_376", "15"),
                                Item("HD-177 원자로정지 스위치 기어실", "A130100005_tbx_DB_407", "15"),
                                Item("HD-178 계단", "A130100005_tbx_DB_438", "15"),
                                Item("SD-19 전기기기실-A", "A130100006_tbx_DB_4", "16"),
                                Item("SD-20 전기기기실-A", "A130100006_tbx_DB_35", "16"),
                                Item("SD-21 전기기기실-B", "A130100006_tbx_DB_66", "16"),
                                Item("SD-22 전기기기실-B", "A130100006_tbx_DB_97", "16"),
                                Item("SD-23 주제어실 관리지역", "A130100006_tbx_DB_128", "16"),
                                Item("SD-24 주제어실 관리지역", "A130100006_tbx_DB_159", "16"),
                                Item("HD-161 전기기기실-A", "A130100006_tbx_DB_190", "16"),
                                Item("HD-162 전기기기실-B", "A130100006_tbx_DB_221", "16"),
                            )
                        ),
                    )
                ),
                Classification(
                    "SAB", listOf(
                        Subcategory(
                            "100",
                            listOf(Item("HD-246 계단", "A130100006_tbx_DB_252", "16"))
                        ),
                        Subcategory(
                            "125",
                            listOf(Item("HD-258 계단", "A130100006_tbx_DB_283", "16"))
                        ),
                        Subcategory(
                            "144",
                            listOf(Item("HD-269 계단", "A130100006_tbx_DB_314", "16"))
                        ),
                        Subcategory(
                            "165",
                            listOf(Item("HD-291 승강기 기계실", "A130100006_tbx_DB_345", "16"))
                        )
                    )
                )
            )
        ),
        Position(
            "RO 2", listOf(
                Classification(
                    "ACB", listOf(
                        Subcategory(
                            "77", listOf(
                                Item("HD-526 오염작업용품 투하지역", "A130100007_tbx_DB_4", "17"),
                                Item("HD-529 계단", "A130100007_tbx_DB_35", "17"),
                            )
                        ),
                        Subcategory(
                            "100", listOf(
                                Item("HD-547 ERP 및 저장실", "A130100007_tbx_DB_66", "17"),
                                Item("HD-548 ERP 및 회의실", "A130100007_tbx_DB_97", "17"),
                                Item("HD-549 여자 탈의실", "A130100007_tbx_DB_128", "17"),
                                Item("HD-550 HP 저장실", "A130100007_tbx_DB_159", "17"),
                                Item("HD-551 계단", "A130100007_tbx_DB_190", "17"),
                                Item("HD-552 밸브실", "A130100007_tbx_DB_221", "17", "5"),
                                Item("HD-555 작업용품 저장실", "A130100007_tbx_DB_252", "17"),
                                Item("HD-560 보건물리실(Health Physics Area)", "A130100007_tbx_DB_283", "17"),
                                Item("HD-561 전력케이블 통로", "A130100007_tbx_DB_314", "17"),
                                Item("HD-562 조명등 변압기실", "A130100007_tbx_DB_345", "17"),
                                Item("HD-564 비가연성 가스저장실", "A130100007_tbx_DB_376", "17"),
                                Item("HD-565 청소용품실", "A130100007_tbx_DB_407", "17"),
                                Item("HD-566 VIP 탈의실", "A130100007_tbx_DB_438", "17"),
                                Item("HD-568 남자 탈의실", "A130100007_tbx_DB_469", "17"),
                                Item("HD-569 계단", "A130100007_tbx_DB_500", "17"),
                                Item("HD-570 밸브실", "A130100007_tbx_DB_531", "17", "6"),
                                Item("HD-571 남자 탈의실", "A130100008_tbx_DB_4", "18"),
                                Item("HD-572 남자 탈의실", "A130100008_tbx_DB_35", "18"),
                                Item("HD-574 식당 및 휴게실", "A130100008_tbx_DB_66", "18"),
                                Item("HD-576 HVAC 배관 통과지역", "A130100008_tbx_DB_97", "18"),
                                Item("HD-577 통신회선 분배실", "A130100008_tbx_DB_128", "18"),
                                Item("HD-578 계단", "A130100008_tbx_DB_159", "18"),
                                Item("HD-583 배관통과지역", "A130100008_tbx_DB_190", "18"),
                                Item("HD-587 세탁물 투입구", "A130100008_tbx_DB_221", "18"),
                                Item("HD-588 세탁물 투입구", "A130100008_tbx_DB_252", "18"),
                                Item("HD-589 세탁물 투입구", "A130100008_tbx_DB_283", "18"),
                                Item("HD-590 세탁물 투입구", "A130100008_tbx_DB_314", "18"),
                                Item("HD-594 비상통로", "A130100008_tbx_DB_345", "18"),
                                Item("HD-595 배관통과지역", "A130100008_tbx_DB_376", "18", "5")
                            )
                        )
                    )
                ),
                Classification(
                    "FHB", listOf(
                        Subcategory(
                            "100",
                            listOf(
                                Item("SD-89 SFP 냉각펌프실-B", "A130100009_tbx_DB_4", "19"),
                                Item("SD-90 통로", "A130100009_tbx_DB_35", "19"),
                                Item("HD-292 계단", "A130100009_tbx_DB_66", "19", "6"),
                                Item("HD-295 계단", "A130100009_tbx_DB_97", "19"),
                                Item("HD-296 배관통과지역", "A130100009_tbx_DB_128", "19"),
                                Item("HD-297 배관통과지역", "A130100009_tbx_DB_159", "19"),
                                Item("HD-298 SFP 냉각펌프실-A", "A130100009_tbx_DB_190", "19"),
                                Item("HD-300 계단", "A130100009_tbx_DB_221", "19"),
                                Item("HD-302 SFP 열교환기실", "A130100009_tbx_DB_252", "19")
                            )
                        ),
                        Subcategory(
                            "125",
                            listOf(
                                Item("HD-306 배관통과지역", "A130100009_tbx_DB_283", "19"),
                                Item("HD-307 배관통과지역", "A130100009_tbx_DB_314", "19")
                            )
                        ),
                        Subcategory(
                            "142",
                            listOf(
                                Item("HD-314 계단", "A130100010_tbx_DB_4", "20"),
                                Item("HD-315 계단", "A130100010_tbx_DB_35", "20"),
                            )
                        )
                    )
                ),
                Classification(
                    "PAB", listOf(
                        Subcategory(
                            "77",
                            listOf(
                                Item("HD-27 분전반", "A130100010_tbx_DB_66", "20"),
                                Item("HD-28 분전반", "A130100010_tbx_DB_97", "20"),
                                Item("HD-29 공기조화설비실-A", "A130100010_tbx_DB_128", "20"),
                                Item("HD-30 공기조화설비실-B", "A130100010_tbx_DB_159", "20"),
                                Item("HD-31 계단", "A130100010_tbx_DB_190", "20"),
                                Item("HD-32 계단", "A130100010_tbx_DB_221", "20"),
                                Item("HD-33 계단", "A130100010_tbx_DB_252", "20"),
                                Item("HD-34 계단", "A130100010_tbx_DB_283", "20"),
                                Item("HD-39 분전반", "A130100010_tbx_DB_314", "20"),
                                Item("HD-40 변환기실-B", "A130100010_tbx_DB_345", "20"),
                                Item("HD-41 변환기실-A", "A130100010_tbx_DB_376", "20"),
                                Item("HD-47 B계열 통로", "A130100010_tbx_DB_407", "20"),
                                Item("HD-53 승강기입구(PAB 77')", "A130100010_tbx_DB_438", "20"),
                                Item("HD-54 승강기입구(PAB 77ft)", "A130100011_tbx_DB_4", "21"),
                                Item("HD-55 MTR 보조급수 펌프실-01A", "A130100011_tbx_DB_35", "21"),
                                Item("HD-56 MTR 보조급수 펌프실-02B", "A130100011_tbx_DB_66", "21"),
                                Item("HD-59 TBN 보조급수 펌프실-01B", "A130100011_tbx_DB_97", "21"),
                                Item("HD-60 TBN 보조급수 펌프실-02A", "A130100011_tbx_DB_128", "21"),
                                Item("HD-61 계단", "A130100011_tbx_DB_159", "21"),
                                Item("HD-62 계단", "A130100011_tbx_DB_190", "21"),
                                Item("HD-63 배관 및 전선관 터널-A", "A130100011_tbx_DB_221", "21"),
                                Item("HD-64 배관 및 전선관 터널-B", "A130100011_tbx_DB_252", "21"),
                                Item("HD-69 필터수송터널", "A130100011_tbx_DB_283", "21")
                            )
                        ),
                        Subcategory(
                            "100",
                            listOf(
                                Item("HD-96 기기냉각펌프실-01/02B", "A130100011_tbx_DB_314", "21"),
                                Item("HD-97 기기냉각펌프실-01/02A", "A130100011_tbx_DB_345", "21")
                            )
                        ),
                        Subcategory(
                            "144",
                            listOf(
                                Item("HD-167 승강기입구", "A130100011_tbx_DB_376", "21"),
                                Item("HD-168 승강기입구", "A130100011_tbx_DB_407", "21"),
                                Item("HD-169 계단", "A130100011_tbx_DB_438", "21"),
                                Item("HD-170 계단", "A130100011_tbx_DB_469", "21"),
                                Item("HD-180 FHB 142ft 통로", "A130100011_tbx_DB_500", "21")
                            )
                        ),
                        Subcategory(
                            "165",
                            listOf(
                                Item("HD-187 계단", "A130100012_tbx_DB_4", "22"),
                                Item("HD-188 계단", "A130100012_tbx_DB_35", "22"),
                                Item("HD-189 PAB 165' 통로", "A130100012_tbx_DB_66", "22"),
                                Item("HD-190 PAB 165' 통로", "A130100012_tbx_DB_97", "22"),
                                Item("HD-197 승강기입구", "A130100012_tbx_DB_128", "22"),
                                Item("HD-198 승강기입구", "A130100012_tbx_DB_159", "22"),
                                Item("HD-199 계단", "A130100012_tbx_DB_190", "22"),
                                Item("HD-200 계단", "A130100012_tbx_DB_221", "22"),
                                Item("HD-201 MCR HVAC설비실 A/B", "A130100012_tbx_DB_252", "22"),
                                Item("HD-204 공기흡입구", "A130100012_tbx_DB_283", "22"),
                                Item("HD-205 공기흡입구", "A130100012_tbx_DB_314", "22")
                            )
                        ),
                    )
                ),
                Classification(
                    "SAB", listOf(
                        Subcategory(
                            "55",
                            listOf(
                                Item("HD-221 계단", "A130100012_tbx_DB_345", "22"),
                                Item("HD-229 계단", "A130100012_tbx_DB_376", "22")
                            )
                        ),
                        Subcategory(
                            "77",
                            listOf(
                                Item("SD-133 77' SAB 및 ACB 연결", "A130100012_tbx_DB_407", "22"),
                                Item("HD-233 계단", "A130100012_tbx_DB_438", "22"),
                                Item("HD-242 계단", "A130100012_tbx_DB_469", "22")
                            )
                        ),
                        Subcategory(
                            "100",
                            listOf(
                                Item("SD-125 SAB 및 ACB 연결", "A130100013_tbx_DB_4", "23"),
                                Item("HD-250 계단", "A130100013_tbx_DB_35", "23"),
                                Item("HD-252 계단", "A130100013_tbx_DB_66", "23"),
                                Item("HD-255 EDG 및 SAB 100ft 연결", "A130100013_tbx_DB_97", "23"),
                                Item("HD-264 계단", "A130100013_tbx_DB_128", "23")
                            )
                        ),
                    )
                ),
                Classification(
                    "RWB", listOf(
                        Subcategory(
                            "57",
                            listOf(
                                Item("HD-320 공구 저장실", "A130100014_tbx_DB_4", "24"),
                                Item("HD-312 통로", "A130100014_tbx_DB_35", "24")
                            )
                        ),
                        Subcategory(
                            "70",
                            listOf(
                                Item("HD-330 계단", "A130100014_tbx_DB_66", "24"),
                                Item("HD-334 계단", "A130100014_tbx_DB_97", "24")
                            )
                        ),
                        Subcategory(
                            "85",
                            listOf(
                                Item("HD-355 통로", "A130100014_tbx_DB_128", "24"),
                                Item("HD-363 계단", "A130100014_tbx_DB_159", "24")

                            )
                        ),
                        Subcategory(
                            "100",
                            listOf(
                                Item("SD-109 전력케이블 통로", "A130100014_tbx_DB_190", "24"),
                                Item("HD-383 로비", "A130100014_tbx_DB_221", "24"),
                                Item("HD-386 계단", "A130100014_tbx_DB_252", "24"),
                                Item("HD-388 계단", "A130100014_tbx_DB_283", "24"),
                                Item("HD-395 계단", "A130100014_tbx_DB_314", "24"),
                                Item("HD-406 공기조화설비 배관 통과", "A130100014_tbx_DB_345", "24"),
                                Item("HD-419 LRS 황산탱크 및 펌프", "A130100014_tbx_DB_376", "24")
                            )
                        ),
                        Subcategory(
                            "115",
                            listOf(
                                Item("HD-423 계단", "A130100014_tbx_DB_407", "24"),
                                Item("HD-425 계단", "A130100014_tbx_DB_438", "24"),
                                Item("HD-427 계단", "A130100014_tbx_DB_469", "24")
                            )
                        )
                    )
                )
            )
        ),
        Position(
            "RO 3", listOf(
                Classification(
                    "RWB",
                    listOf(
                        Subcategory(
                            "135",
                            listOf(
                                Item("HD-439 통로", "A130100015_tbx_DB_4", "25"),
                                Item("HD-440 전력케이블통로", "A130100015_tbx_DB_35", "25")
                            )
                        ),
                        Subcategory(
                            "157",
                            listOf(
                                Item("HD-450 승강기 기계실", "A130100015_tbx_DB_66", "25")
                            )
                        )
                    )
                )
            )
        ),
        Position(
            "TO 1", listOf(
                Classification(
                    "T/B",
                    listOf(
                        Subcategory(
                            "73",
                            listOf(
                                Item("HD-457 계단", "A130100016_tbx_DB_4", "26"),
                                Item("HD-458 화학약품 취급실", "A130100016_tbx_DB_35", "26"),
                                Item("HD-461 계단", "A130100016_tbx_DB_66", "26"),
                                Item("HD-462 화학약품 취급실", "A130100016_tbx_DB_97", "26"),
                                Item("HD-463 계단", "A130100016_tbx_DB_128", "26"),
                                Item("HD-464 급수펌프 윤활유 정화기실", "A130100016_tbx_DB_159", "26"),
                                Item("HD-465 계단", "A130100016_tbx_DB_190", "26"),
                                Item("HD-468 터빈 윤활유 정화기실", "A130100016_tbx_DB_221", "26"),
                                Item("HD-469 계단", "A130100016_tbx_DB_252", "26")

                            )
                        ),
                        Subcategory(
                            "100",
                            listOf(
                                Item("HD-475 계단", "A130100016_tbx_DB_283", "26"),
                                Item("HD-478 계단", "A130100016_tbx_DB_314", "26"),
                                Item("HD-485 계단", "A130100016_tbx_DB_345", "26"),
                                Item("HD-488 터빈 윤활유 저장조실", "A130100016_tbx_DB_376", "26"),
                                Item("HD-489 계단", "A130100016_tbx_DB_407", "26"),
                                Item("HD-490 계단", "A130100016_tbx_DB_438", "26")
                            )
                        ),
                        Subcategory(
                            "103",
                            listOf(
                                Item("HD-513 윤활유실", "A130100017_tbx_DB_4", "27")
                            )
                        ),
                        Subcategory(
                            "112",
                            listOf(
                                Item("HD-495 112ft 지붕(GCB)", "A130100017_tbx_DB_35", "27")
                            )
                        ),
                        Subcategory(
                            "118",
                            listOf(
                                Item("HD-497 계단(TRUCK BAY)", "A130100017_tbx_DB_66", "27"),
                                Item("HD-506 플랫폼", "A130100017_tbx_DB_97", "27")
                            )
                        ),
                        Subcategory(
                            "135",
                            listOf(
                                Item("HD-498 계단", "A130100017_tbx_DB_128", "27"),
                                Item("HD-499 계단", "A130100017_tbx_DB_159", "27"),
                                Item("HD-501 계단", "A130100017_tbx_DB_190", "27"),
                                Item("HD-503 계단", "A130100017_tbx_DB_221", "27"),
                                Item("HD-504 계단", "A130100017_tbx_DB_252", "27"),
                                Item("HD-651 TGB 전기설비 정비실", "A130100017_tbx_DB_283", "27"),
                                Item("HD-653 ACB 및 TGB 연결", "A130100017_tbx_DB_314", "27")
                            )
                        ),
                        Subcategory(
                            "144",
                            listOf(
                                Item("HD-141 TGB 및 PAB 144ft 연결", "A130100017_tbx_DB_345", "27"),
                                Item("HD-142 TGB 144ft 입구", "A130100017_tbx_DB_376", "27"),
                                Item("HD-502 계단", "A130100017_tbx_DB_407", "27")
                            )
                        ),
                        Subcategory(
                            "164",
                            listOf(
                                Item("HD-508 계단", "A130100017_tbx_DB_438", "27"),
                                Item("HD-509 계단", "A130100017_tbx_DB_469", "27")
                            )
                        ),
                        Subcategory(
                            "180",
                            listOf(
                                Item("HD-510 승강기 기계실", "A130100018_tbx_DB_4", "28")
                            )
                        ),
                    )
                ),
                Classification(
                    "FIRE 및 물처리 건물",
                    listOf(
                        Subcategory(
                            "101",
                            listOf(
                                Item("HD-735 디젤구동 소방펌프실", "A130100018_tbx_DB_35", "28", "5"),
                                Item("HD-736 모터구동 소방펌프실", "A130100018_tbx_DB_66", "28", "5"),
                                Item("HD-737 디젤구동 소방펌프실", "A130100018_tbx_DB_97", "28", "5")
                            )
                        )
                    )
                )
            )
        ),
        Position(
            "AO 1", listOf(
                Classification(
                    "ACB",
                    listOf(
                        Subcategory(
                            "120",
                            listOf(
                                Item("HD-598 HVAC 배관 통과지역", "A130100019_tbx_DB_4", "29"),
                                Item("HD-599 계단", "A130100019_tbx_DB_35", "29"),
                                Item("HD-609 승강기 기계실", "A130100019_tbx_DB_66", "29"),
                                Item("HD-615 HVAC 배관 통과지역", "A130100019_tbx_DB_97", "29"),
                                Item("HD-617 계단", "A130100019_tbx_DB_128", "29"),
                                Item("HD-621 통로(TSC)", "A130100019_tbx_DB_159", "29")
                            )
                        ),
                        Subcategory(
                            "135",
                            listOf(
                                Item("HD-625 계단", "A130100019_tbx_DB_190", "29"),
                                Item("HD-640 HVAC 배관 통과지역", "A130100019_tbx_DB_221", "29"),
                                Item("HD-643 계단", "A130100019_tbx_DB_252", "29")
                            )
                        ),
                        Subcategory(
                            "144",
                            listOf(
                                Item("HD-655 PAB 144ft 입구", "A130100019_tbx_DB_283", "29", "6")
                            )
                        ),
                        Subcategory(
                            "154",
                            listOf(
                                Item("HD-658 지붕", "A130100019_tbx_DB_314", "29"),
                                Item("HD-949 승강기 기계실", "A130100019_tbx_DB_345", "29", "6")
                            )
                        ),
                    )
                ),
                Classification(
                    "EDG",
                    listOf(
                        Subcategory(
                            "67",
                            listOf(
                                Item("HD-661 N1E D/G 연료이송펌프실", "A130100019_tbx_DB_376", "29")
                            )
                        ),
                        Subcategory(
                            "100",
                            listOf(
                                Item("HD-665 비상 디젤발전기실-A", "A130100019_tbx_DB_407", "29"),
                                Item("HD-666 비상 디젤발전기실-B", "A130100019_tbx_DB_438", "29"),
                                Item("HD-669 밸브실", "A130100019_tbx_DB_469", "29"),
                                Item("HD-671 계단", "A130100020_tbx_DB_4", "30"),
                                Item("HD-672 계단", "A130100020_tbx_DB_35", "30"),
                                Item("HD-674 디젤 연로저장조 입구B", "A130100020_tbx_DB_66", "30"),
                                Item("HD-677 디젤 연로저장조 입구A", "A130100020_tbx_DB_97", "30")
                            )
                        ),
                        Subcategory(
                            "112",
                            listOf(
                                Item("HD-266 비안전디젤 오일 탱크실", "A130100020_tbx_DB_128", "30")
                            )
                        ),
                        Subcategory(
                            "125",
                            listOf(
                                Item("HD-681 디젤 엔진 윤활유 탱크실", "A130100020_tbx_DB_159", "30"),
                                Item("HD-682 디젤 엔진 일일 탱크실-A", "A130100020_tbx_DB_190", "30"),
                                Item("HD-683 EDG 공기흡입 여과기실-A", "A130100020_tbx_DB_221", "30"),
                                Item("HD-684 EDG 공기흡입 여과기실-B", "A130100020_tbx_DB_252", "30"),
                                Item("HD-685 디젤 엔진 일일 탱크실-B", "A130100020_tbx_DB_283", "30"),
                                Item("HD-686 디젤 엔진 윤활유 탱크실", "A130100020_tbx_DB_314", "30")
                            )
                        )
                    )
                ),
                Classification(
                    "FHB",
                    listOf(
                        Subcategory(
                            "100",
                            listOf(
                                Item("HD-293 계단", "A130100020_tbx_DB_345", "30", "6")
                            )
                        ),
                        Subcategory(
                            "163",
                            listOf(
                                Item("HD-304 통로", "A130100020_tbx_DB_376", "30", "6"),
                                Item("HD-318 방문자 관람실", "A130100020_tbx_DB_407", "30", "6")
                            )
                        )
                    )
                ),
                Classification(
                    "PAB",
                    listOf(
                        Subcategory(
                            "144",
                            listOf(
                                Item("HD-650 PAB 및 ACB 연결", "A130100020_tbx_DB_438", "30")
                            )
                        )
                    )
                ),
                Classification(
                    "SAB",
                    listOf(
                        Subcategory(
                            "144",
                            listOf(
                                Item("HD-271 관람실 입구통로", "A130100020_tbx_DB_469", "30", "6")
                            )
                        )
                    )
                )
            )
        ),
        Position(
            "AO 2", listOf(
                Classification(
                    "CCW",
                    listOf(
                        Subcategory(
                            "100",
                            listOf(
                                Item("HD-715 CCW 열교환기실-B", "A130100022_tbx_DB_4", "32")
                            )
                        )
                    )
                ),
                Classification(
                    "ESW",
                    listOf(
                        Subcategory(
                            "90",
                            listOf(
                                Item("HD-710 공기조화설비실", "A130100022_tbx_DB_35", "32")
                            )
                        )
                    )
                ),
                Classification(
                    "CLOD MACH. SHOP",
                    listOf(
                        Subcategory(
                            "102",
                            listOf(
                                Item("HD-771 용접작업실", "A130100022_tbx_DB_66", "32", "6"),
                                Item("HD-772 계단", "A130100022_tbx_DB_97", "32", "6"),
                                Item("HD-777 도장작업실", "A130100022_tbx_DB_128", "32", "6"),
                                Item("HD-779 계단", "A130100022_tbx_DB_159", "32", "6"),
                                Item("HD-780 윤활유저장실", "A130100022_tbx_DB_190", "32", "6")
                            )
                        ),
                        Subcategory(
                            "117",
                            listOf(
                                Item("HD-790 계단", "A130100022_tbx_DB_221", "32", "6"),
                                Item("HD-791 공기조화설비실", "A130100022_tbx_DB_252", "32", "6"),
                                Item("HD-793 목공실", "A130100022_tbx_DB_283", "32", "6"),
                                Item("HD-794 공작기계 공구실", "A130100022_tbx_DB_314", "32", "6"),
                                Item("HD-795 창고", "A130100022_tbx_DB_345", "32", "6")
                            )
                        ),
                        Subcategory(
                            "130", listOf(
                                Item("HD-973 계단", "A130100023_tbx_DB_4", "33", "6"),
                                Item("HD-974 복도", "A130100023_tbx_DB_35", "33", "6"),
                                Item("HD-982 계단", "A130100023_tbx_DB_66", "33", "6"),
                            )
                        )
                    )
                )
            )
        ),
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_check3691o, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        positionButtonsLayout = view.findViewById(R.id.position_buttons_layout)
        classificationButtonsLayout = view.findViewById(R.id.classification_buttons_layout)
        subcategoryButtonsLayout = view.findViewById(R.id.subcategory_buttons_layout)
        itemListLayout = view.findViewById(R.id.item_list_layout)
        daySpinner = view.findViewById(R.id.day_spinner)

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
                resetSelections()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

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
                    formId = "${item.id.substringBeforeLast("_")}_${dayIdInt + selectedDay - 1}"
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
        parentFragmentManager.setFragmentResult("3691OKey", Bundle().apply {
            putString("classification", selectedClassification?.name)
            putString("subcategory", selectedSubcategory?.name)
            putString("item_name", selectedItems[itemId]?.itemId)
            putString("value", value)
            putString("form_id", itemId)
            putString("page", page)
        })
    }

    private fun resetSelections() {
        selectedClassification = null
        selectedSubcategory = null
        updatePositionButtons()
        updateClassificationButtons()
        subcategoryButtonsLayout.removeAllViews()
        itemListLayout.removeAllViews()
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
