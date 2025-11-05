package com.procedure.mobile.data

data class ConstraintsForTemplate (
    val pages: List<ConstraintsInPage>

)

data class ConstraintsInPage (
    val pageNo: Int,
    val components: List<ConstraintsInComponent>
)

data class ConstraintsInComponent (
    val id: String,
    val constraints: List<ConstraintInfo>,
    val results: List<ResultInfo>
)

data class ConstraintInfo(
    val type: String,
    val value: String
)

data class ResultInfo(
    val result:String,
    val sendId: String,
    val sendPairId: String?
)