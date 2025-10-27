package com.procedure.mobile.tobe.instance.model

import android.graphics.PointF
import com.google.gson.annotations.SerializedName
import java.util.Date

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

data class Template(
    val creationDate: String,
    val user : String,
    val department: String,
    val pdfInfo:PdfInfo?,
    val pages: List<PageTpl>,          // 최소 3장 이상
)

enum class UseBox {
    @SerializedName("CropBox")
    CropBox, @SerializedName("MediaBox")
    MediaBox
}

enum class FitPolicy {
    @SerializedName("contain")
    contain, @SerializedName("fitWidth")
    fitWidth, @SerializedName("fitHeight")
    fitHeight
}

data class PageTpl(
    val page:Int,
    val width: Double,
    val height: Double,
    val isChange: String,
    val components: List<Field>,
    var paths: MutableList<PathData>? = null,
    var redoPaths: MutableList<PathData>? = null,
    var pdfPageNo:Int,
    var attachments: MutableList<Attachment>? = null
)

/**
 * rectPt: [x, y, w, h] (pt, 좌하원점, 회전0 기준)
 * type: "text" | "number" | "checkbox"
 * 각 오버레이 컴포넌트를 그리는 좌표 체계
 */

data class Field(
    val id: String,
    val type: String,
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double,
    val xPct: Double,
    val yPct: Double,
    val wPct: Double,
    val hPct: Double,
    var value: String,
    var option: String? = null
)

/** 간단 액션: set(field, value) */
data class Action(
    val action: String,                // "set"
    val field: String,
    val value: Any?
)

/** 규칙: trigger 값 변경 시 expr 평가 → then/else 액션 적용 */
data class Rule(
    val trigger: List<String>,
    val expr: Expr,
    val then: List<Action>? = null,
    val else_: List<Action>? = null
) {
    // JSON 키 "else"를 그대로 쓰고 싶다면 @SerializedName("else") val else_: ...
}

/**
 * DSL 표현식(단일 클래스, Nullable 필드로 표현)
 *  - 논리: op="and"/"or" (args), op="not" (arg)
 *  - 비교: op="<" "<=" ">" ">=" "==" (left,right)
 *  - 범위: op="between" (field,min,max,inclusive)
 */
data class Expr(
    val op: String,
    val args: List<Expr>? = null,      // and/or
    val arg: Expr? = null,             // not
    val left: Term? = null,            // 비교 연산 좌변
    val right: Term? = null,           // 비교 연산 우변
    val field: String? = null,         // between 전용
    val min: Double? = null,
    val max: Double? = null,
    val inclusive: Boolean? = null
)

/** 비교 항(term): 필드 참조 또는 상수 */
data class Term(
    val field: String? = null,
    val const: Double? = null
)

data class PdfInfo(
    val totalPages: Int,
    val canvasWidth: Double,
    val canvasHeight: Double
)

data class PathData(
    val points: List<PointF>, // Path를 구성하는 점 목록
    val color: Int,
    val strokeWidth: Float,
    val isEraser: Boolean
)

data class PathsAndRedos(
    var cleared: Boolean,
    var paths: MutableList<PathData>,
    var redoPaths: MutableList<PathData>
)

data class Attachment(
    var type:String,
    var url:String?,
    var text:String?,
    var x:Float,
    var y:Float,
    var width:Float,
    var height:Float
)