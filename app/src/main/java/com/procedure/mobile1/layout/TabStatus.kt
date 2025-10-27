package com.procedure.mobile1.layout

import android.util.Log

data class TabStatus(
    val parentTag: String,
    var isLeft: Boolean,
    var tabPosition: Int? = null,
    var formType: String? = null,
    var outcomeUnqId: String? = null
)

object TabStatusManager {
    private val elements: MutableList<TabStatus> = mutableListOf()

    fun setElement(
        parentTag: String,
        isLeft: Boolean,
        tabPosition: Int? = null,
        formType: String? = null,
        outcomeUnqId: String? = null
    ) {
        val element = elements.find { it.parentTag == parentTag }

        if (element != null) {
            element.isLeft = isLeft
            tabPosition?.let { element.tabPosition = it }
            element.formType = formType
            element.outcomeUnqId = outcomeUnqId
        } else {
            val newElement = TabStatus(parentTag, isLeft, tabPosition, formType, outcomeUnqId)
            elements.add(newElement)
        }
    }

    fun getElementByParentTag(parentTag: String): TabStatus? {
        return elements.find { it.parentTag == parentTag }
    }

    fun printAllElements() {
        elements.forEach { Log.d("DAON debug", it.toString()) }
    }
}

