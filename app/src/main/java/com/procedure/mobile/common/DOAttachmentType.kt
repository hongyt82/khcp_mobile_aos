package com.procedure.mobile.common

enum class DOAttachmentType(val value: String) {
    TEXT("text"),
    CAMERA("camera");

    companion object {
        fun from(type: String): DOAttachmentType =
            entries.firstOrNull { it.value == type }
                ?: throw IllegalArgumentException("Unknown type: $type")
    }
}