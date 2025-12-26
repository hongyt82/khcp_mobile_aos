package com.procedure.mobile.data

data class ConstraintsForTemplate (
    val pages: List<ConstraintsInPage>,
    val treelist: List<TreeItem>?
)

data class ConstraintsInPage (
    val page: Int,
    val components: List<ConstraintsInComponent>,
    val dialoges: List<DialogInComponent>?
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
    val title: String?,
    val type: String?
)

data class DialogInComponent(
    val title: String?,
    val columnes: List<DialogColumn>
)

data class DialogColumn(
    val title: String?,
    val controls: List<ControllInfo>
)

data class TreeItem(
    val id:String,
    val title:String?,
    val children:List<TreeItem>?
)


