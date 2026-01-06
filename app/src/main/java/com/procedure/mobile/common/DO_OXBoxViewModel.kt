package com.procedure.mobile.common

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class DO_OXBoxViewModel (
    val controlId: String
) : ViewModel() {

    private val _state = MutableStateFlow(OXState.EMPTY)
    val state: StateFlow<OXState> = _state

    fun setState(state: OXState) {
        _state.value = state
    }

    fun cycle() {
        _state.value = _state.value.next()
    }

    fun getValue(): String = _state.value.value
}

enum class OXState(val value: String) {
    EMPTY(""),
    O("O"),
    X("X"),
    NA("NA");

    fun next(): OXState =
        values()[(ordinal + 1) % values().size]
}

enum class OXUIType {
    TEXT_CYCLE,
    BUTTON_GROUP
}