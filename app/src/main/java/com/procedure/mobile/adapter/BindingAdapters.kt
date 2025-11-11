package com.procedure.mobile.adapter

import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.appcompat.widget.AppCompatImageView
import androidx.databinding.BindingAdapter
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

object BindingAdapters {

    @JvmStatic
    @BindingAdapter("srcRes")
    fun ImageView.setSrcRes(liveData: MutableLiveData<Int>?) {
        val lifecycleOwner = context as? LifecycleOwner ?: return
        liveData?.observe(lifecycleOwner) { res ->
            res?.let { setImageResource(it) }
        }
    }

    @JvmStatic
    @BindingAdapter("visibleIf")
    fun View.setVisibleIf(liveData: MutableLiveData<Boolean>?) {
        val lifecycleOwner = context as? LifecycleOwner ?: return
        liveData?.observe(lifecycleOwner) { value ->
            this.visibility = if (value == true) View.VISIBLE else View.GONE
        }
    }

    @JvmStatic
    @BindingAdapter("visiableIf")
    fun setVisibleIf(view: View, visible: Boolean?) {
        view.visibility = if (visible == true) View.VISIBLE else View.GONE
    }

    @JvmStatic
    @BindingAdapter("visibleElse")
    fun View.setVisibleElse(liveData: MutableLiveData<Boolean>?) {
        val lifecycleOwner = context as? LifecycleOwner ?: return
        liveData?.observe(lifecycleOwner) { value ->
            this.visibility = if (value == false) View.VISIBLE else View.GONE
        }
    }

    @JvmStatic
    @BindingAdapter("visibleElse")
    fun setVisibleElse(view: View, visible: Boolean?) {
        view.visibility = if (visible == false) View.VISIBLE else View.GONE
    }
}