package com.procedure.mobile.common

enum class DOControlType(val value: String) {
    TEXTBOX("textbox"),
    TEXTBOX_NUM("textbox_num"),
    TEXTBOX_UNUSING("textbox_unusing"),
    CHECKBOX("checkbox"),
    CIRCLESLASH("circleslash"),
    CALENDAR("calendar"),
    SIGNATURE("signature"),
    SATISFACTIONBOX("satisfactionbox"),
    BUTTON_OX("button_ox"),
    BUTTON_OXN("button_oxn"),
    BUTTON_OXT("button_oxt"),
    RADIO("radio");

    companion object {
        fun from(type: String): DOControlType =
            entries.firstOrNull { it.value == type }
                ?: throw IllegalArgumentException("Unknown type: $type")
    }
}

