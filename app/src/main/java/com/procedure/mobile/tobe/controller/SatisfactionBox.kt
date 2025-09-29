package com.procedure.mobile.tobe.controller

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import com.procedure.mobile.R
import com.procedure.mobile.tobe.controller.DO_CircleSlash.State
import java.util.concurrent.Executors

class SatisfactionBox @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    enum class State { NONE, SATISFIED, DISSATISFIED }

    private val mainHandler = Handler(Looper.getMainLooper())

    private val textView: TextView = TextView(context).apply {
        layoutParams = LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ).apply {
            gravity = Gravity.CENTER
        }
        gravity = Gravity.CENTER
        textSize = 23f

        // 크기에 맞춰 글자 크기 조정
        viewTreeObserver.addOnGlobalLayoutListener {
            val height = height
            if (height > 0) {
                val textSize = height * 0.4f
                setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize)
            }
        }
    }

    var stateChangeListener: ((State) -> Unit)? = null
    val stateLiveData = MutableLiveData<State>()

    var state: State = State.NONE
        set(value) {
            field = value
            stateChangeListener?.invoke(value)
            updateUI(value)
            Log.d("TAG", "SatisfactionBox setState() id:$tag, state: $value")
        }

    init {
        addView(textView)
        updateUI(State.NONE)

        setBackgroundResource(R.drawable.border_textview)

        setOnClickListener {
            state = when (state) {
                State.NONE -> State.SATISFIED
                State.SATISFIED -> State.DISSATISFIED
                State.DISSATISFIED -> State.NONE
            }
        }
    }

    private fun updateUI(newState: State) {
        when (newState) {
            State.NONE -> {
                textView.text = ""
                textView.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray))
                invalidate()
            }
            State.SATISFIED -> {
                textView.text = "만족"
                textView.setTextColor(ContextCompat.getColor(context, android.R.color.black))
                invalidate()
            }
            State.DISSATISFIED -> {
                textView.text = "불만족"
                textView.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_light))
                invalidate()
            }
        }
    }
}