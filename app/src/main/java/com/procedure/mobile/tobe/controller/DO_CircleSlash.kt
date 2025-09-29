package com.procedure.mobile.tobe.controller

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView
import androidx.lifecycle.MutableLiveData
import com.procedure.mobile.R
import java.util.concurrent.Executors

class DO_CircleSlash @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {

    // 4가지 상태
    enum class State {
        None, Cirecle, CircleSliash, NA
    }

    var state = State.None
        private set(value) {
            field = value

            updateImage()
            stateChangeListener?.invoke(value)
        }

    var stateChangeListener: ((State) -> Unit)? = null
    val stateLiveData = MutableLiveData<State>()

    init {
        setOnClickListener {
            nextState()
        }
        updateImage()
    }

    private fun nextState() {
        state = when (state) {
            State.None -> State.Cirecle
            State.Cirecle -> State.CircleSliash
            State.CircleSliash -> State.NA
            State.NA -> State.None
        }
    }

    private fun updateImage() {
        // 상태별 이미지 변경
        when (state) {
            State.None -> setImageResource(R.drawable.circleslash_none)
            State.Cirecle -> setImageResource(R.drawable.circleslash_c)
            State.CircleSliash -> setImageResource(R.drawable.circleslash_cs)
            State.NA -> setImageResource(R.drawable.circleslash_na)
        }
    }
}