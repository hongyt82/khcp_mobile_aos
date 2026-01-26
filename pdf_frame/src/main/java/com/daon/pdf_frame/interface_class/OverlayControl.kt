package com.daon.pdf_frame.interface_class

interface OverlayControl {
    val controlId: String
    fun getValue(): String
    fun setValue(value: String)
    fun reset()
}
