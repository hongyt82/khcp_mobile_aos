package com.procedure.mobile.interface_class

interface OverlayControl {
    val controlId: String
    fun getValue(): String
    fun setValue(value: String)
    fun reset()
}
