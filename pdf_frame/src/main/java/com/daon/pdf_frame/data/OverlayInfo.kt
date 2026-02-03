package com.daon.pdf_frame.data

import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import kotlinx.serialization.Serializable

/**
 * assets/template.json 의 사항을 기반으로 모델 형성함
 */
//data class Template(
//    val version: String,
//    val useBox: UseBox,                // CropBox 권장
//    val fitPolicy: FitPolicy,          // contain 권장
//    val pages: List<PageTpl>,          // 최소 3장 이상
//    val meta: Map<String, Any>? = null // 선택
//)

data class OverlayInfo(
    val createDate: String, // 원장 가져와서 시작한 날짜
    val updateDate: String, // 최종 서식화된 사항 저장된 시간
    val startDate: String, // 템플레이트 검수 시작 (임의)
    val endDate: String,// 템플레이트 검수 완료 (임의)
    val logVersion: Int, ////수정 버전-문서를 열고 수정할때마다 버전업 (사용처는 안드로이드 <TimeStamp 로그 기록 위한 값>)
    val doc: Document,
    val department: String,
    val pdfInfo:PdfInfo?,
    val pages: MutableList<PageTpl>          // 최소 3장 이상
)

data class Document(
    val id: String, // 문서 id
    val publishId: String, // 문서 사용 id
    val name: String, //"주기-2345A || 정기-2345A (default '')" // 예측범위 (실데이터로 대략 이렇게 들어온다고 가정)
    val doc_type: String //"주기 || 정기", // 문서 유형 W / P)
)

@Serializable
data class PageTpl(
    var page:Int,
    var pdfPageNo:Int,
    val width: Double,
    val height: Double,
    val isChange: String,
    val components: List<Component>,
    var pathData: MutableList<PathData>? = null,
    var attachments: MutableList<Attachment>? = null
)

/**
 * rectPt: [x, y, w, h] (pt, 좌하원점, 회전0 기준)
 * type: "text" | "number" | "checkbox"
 * 각 오버레이 컴포넌트를 그리는 좌표 체계
 */
@Serializable
data class Component(
    val id: String,
    val id_key: String?=null,
    var input_time: String?=null,
    val type: String,
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double,
    var value: String,
    var option: String? = null
)

/** 간단 액션: set(field, value) */
//data class Action(
//    val action: String,                // "set"
//    val field: String,
//    val value: Any?
//)

/** 규칙: trigger 값 변경 시 expr 평가 → then/else 액션 적용 */
//data class Rule(
//    val trigger: List<String>,
//    val expr: Expr,
//    val then: List<Action>? = null,
//    val else_: List<Action>? = null
//) {
//    // JSON 키 "else"를 그대로 쓰고 싶다면 @SerializedName("else") val else_: ...
//}

/**
 * DSL 표현식(단일 클래스, Nullable 필드로 표현)
 *  - 논리: op="and"/"or" (args), op="not" (arg)
 *  - 비교: op="<" "<=" ">" ">=" "==" (left,right)
 *  - 범위: op="between" (field,min,max,inclusive)
 */
//data class Expr(
//    val op: String,
//    val args: List<Expr>? = null,      // and/or
//    val arg: Expr? = null,             // not
//    val left: Term? = null,            // 비교 연산 좌변
//    val right: Term? = null,           // 비교 연산 우변
//    val field: String? = null,         // between 전용
//    val min: Double? = null,
//    val max: Double? = null,
//    val inclusive: Boolean? = null
//)

/** 비교 항(term): 필드 참조 또는 상수 */
//data class Term(
//    val field: String? = null,
//    val const: Double? = null
//)

data class PdfInfo(
    val totalPages: Int,
    val canvasWidth: Double,
    val canvasHeight: Double
)
@Serializable
data class PathData(
    val points: List<PointF>, // Path를 구성하는 점 목록
    val color: Int,
    val strokeWidth: Float
)
@Serializable
data class Attachment(
    var id:String,
    var type:String,
    var url:String?,
    var imagePath:String?,
    var text:String?,
    var x:Float,
    var y:Float,
    var width:Float,
    var height:Float
)

fun Pair<Path, Paint>.toPathData(): PathData {
    val path = this.first
    val paint = this.second

    val points = mutableListOf<PointF>()
    val pm = PathMeasure(path, false)

    val coords = FloatArray(2)
    val step = 5f // 점 간격 조절 (작을수록 정밀)

    var distance = 0f
    while (distance < pm.length) {
        pm.getPosTan(distance, coords, null)
        points.add(PointF(coords[0], coords[1]))
        distance += step
    }

    val isEraser = paint.xfermode != null

    return PathData(
        points = points,
        color = paint.color,
        strokeWidth = paint.strokeWidth
    )
}

fun List<Pair<Path, Paint>>.toPathDataList(): List<PathData> =
    this.map { it.toPathData() }

fun PathData.toPair(): Pair<Path, Paint> {
    val path = Path().apply {
        if (points.isNotEmpty()) {
            moveTo(points[0].x, points[0].y)
            for (i in 1 until points.size) {
                lineTo(points[i].x, points[i].y)
            }
        }
    }

    val paint = Paint().apply {
        color = this@toPair.color
        strokeWidth = this@toPair.strokeWidth
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }

    return Pair(path, paint)
}

fun List<PathData>.toPathPaintList(): List<Pair<Path, Paint>> =
    this.map { it.toPair() }

fun PageTpl.copyDeep(): PageTpl {
    return PageTpl(
        page = page,
        pdfPageNo = pdfPageNo,
        width = width,
        height = height,
        isChange = isChange,
        components = components.map { it.copy() },
        pathData = pathData?.map { it.copy() }?.toMutableList(),
        attachments = attachments?.map { it.copy() }?.toMutableList()
    )
}