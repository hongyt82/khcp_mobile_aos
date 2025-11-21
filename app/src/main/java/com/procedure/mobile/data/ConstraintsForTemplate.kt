package com.procedure.mobile.data

data class ConstraintsForTemplate (
    val pages: List<ConstraintsInPage>

)

data class ConstraintsInPage (
    val page: Int,
    val components: List<ConstraintsInComponent>
)

data class ConstraintsInComponent (
    val id: String?,
    val constraints: List<ConstraintInfo>?,
    val events: List<EventInfo>?,
    val groupby: List<ControllInfo>?,
    val groupName: String?
)

data class ConstraintInfo(
    val expression: String,
    val status: String
)

data class EventInfo(
    val onStatus:String,
    val targetId: String,
    val targetValue: String?
)

data class ControllInfo(
    val id: String,
    val title: String?
)