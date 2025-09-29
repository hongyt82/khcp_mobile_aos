package com.procedure.mobile.tobe.controller

import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.Log
import android.widget.CheckBox
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.lifecycle.MutableLiveData
import com.procedure.mobile.R
import com.procedure.mobile.tobe.controller.SatisfactionBox.State
import java.util.concurrent.Executors

class DO_Checkbox @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = androidx.appcompat.R.attr.checkboxStyle
) : AppCompatCheckBox(context, attrs, defStyleAttr) {

    private var checkedDrawable: Drawable? = null
    private var uncheckedDrawable: Drawable? = null
    private var imageSize = 200
    private var imagePadding = 0
    val checkedLiveData = MutableLiveData<Boolean>()

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DO_Checkbox)
        try {
            checkedDrawable = a.getDrawable(R.styleable.DO_Checkbox_checkedDrawable)
            uncheckedDrawable = a.getDrawable(R.styleable.DO_Checkbox_uncheckedDrawable)
            imageSize = a.getDimensionPixelSize(R.styleable.DO_Checkbox_imageSize, 0)
            imagePadding = a.getDimensionPixelSize(R.styleable.DO_Checkbox_imagePadding, 3)
        } finally {
            a.recycle()
        }

        // 기본 스타일 세팅
        buttonDrawable = null // 기본 체크아이콘 숨김 (필요 시)
        compoundDrawablePadding = imagePadding

        // 초기 이미지 설정
        updateImage(animated = false)

        // 상태 변화 리스너: setChecked 호출 시 자동으로 onCheckedChanged 호출됨
        setOnCheckedChangeListener { _, _ ->
            updateImage(animated = true)
        }
    }

    override fun setChecked(checked: Boolean) {
        super.setChecked(checked)
        Log.d("TAG", "DO_Checkbox setChecked() id:$tag, checked: $checked")
        // setOnCheckedChangeListener가 호출되어 updateImage가 실행되므로 보통 여기선 추가 작업 불필요
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        //updateImage(animated = false) // 크기 변경 시 다시 맞춤
    }

    private fun updateImage(animated: Boolean) {
        val target = if (isChecked) checkedDrawable else uncheckedDrawable
        val draw = target?.let { wrapAndTint(it) }

        background = draw

//        if (width>0 && draw != null) {
//            draw.setBounds(0, 0, width, height)
//            setCompoundDrawables(null, draw, null, null)
//        }

        if (animated) {
            // 페이드 애니메이션: 기존으로부터 투명 -> 불투명
            val current = compoundDrawablesRelative.getOrNull(0)
            if (current == draw) return
            // 빠른 대체: 바로 set 후 알파 애니메이트
            setCompoundDrawablesRelativeWithIntrinsicBounds(draw, null, null, null)
            val animator = ObjectAnimator.ofFloat(this, "alpha", 0.6f, 1f)
            animator.duration = 200
            animator.interpolator = FastOutSlowInInterpolator()
            animator.start()
        } else {
            setCompoundDrawablesRelativeWithIntrinsicBounds(draw, null, null, null)
            alpha = 1f
        }
    }

    private fun wrapAndTint(d: Drawable): Drawable {
        val wrapped = DrawableCompat.wrap(d.mutate())
        // 필요하면 tint 적용: DrawableCompat.setTint(wrapped, someColor)
        return wrapped
    }

    // 외부에서 이미지 바꿀 수 있는 API
    fun setCheckedDrawable(drawable: Drawable?) {
        checkedDrawable = drawable
        updateImage(animated = false)
    }

    fun setUncheckedDrawable(drawable: Drawable?) {
        uncheckedDrawable = drawable
        updateImage(animated = false)
    }

    fun setCheckedDrawableRes(resId: Int) {
        setCheckedDrawable(ContextCompat.getDrawable(context, resId))
    }

    fun setUncheckedDrawableRes(resId: Int) {
        setUncheckedDrawable(ContextCompat.getDrawable(context, resId))
    }
}

// Kotlin extension helper
private fun Array<out Any?>.getOrNull(index: Int) = if (index in indices) this[index] else null