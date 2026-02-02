package com.daon.pdf_frame.common

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import androidx.appcompat.widget.AppCompatTextView
import androidx.lifecycle.MutableLiveData
import com.daon.pdf_frame.R
import com.daon.pdf_frame.dialog.DateTimePickerDialog
import java.text.SimpleDateFormat
import java.util.Locale

class DO_Calendar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    var format: String = "yyyy.MM.dd HH:mm"
        set(value) {
            field = value
            hint = formatToHint(value)
        }

    var value: String
        get() = text.toString()
        set(value) {
            text = value
        }

    private val hasDate: Boolean
        get() = format.contains("y") || format.contains("M") || format.contains("d")

    private val hasTime: Boolean
        get() = format.contains("H") || format.contains("h") || format.contains("m")

    val eventChangeCalendarValue = MutableLiveData<String>()

    init {
        isClickable = true
        includeFontPadding = false
        textSize = 23f
        setLineSpacing(0f, 1.0f)
        setBackgroundResource(R.drawable.border_textview)
        gravity = Gravity.CENTER

        hint = formatToHint(format)

        setOnClickListener {
            showPicker()
        }
    }

    private fun showPicker() {
        val mode = when {
            hasDate && hasTime -> DateTimePickerDialog.Mode.DATE_TIME
            hasDate -> DateTimePickerDialog.Mode.DATE
            hasTime -> DateTimePickerDialog.Mode.TIME
            else -> return
        }

        DateTimePickerDialog(
            context,
            mode = mode
        ) { calendar ->
            val sdf = SimpleDateFormat(format, Locale.getDefault())
            text = sdf.format(calendar.time)
            eventChangeCalendarValue.postValue(text.toString())
        }.show()
    }

    private fun formatToHint(format: String): String =
        format.map {
            when (it) {
                'y', 'M', 'd', 'H', 'h', 'm', 's' -> '0'
                else -> it
            }
        }.joinToString("")
}