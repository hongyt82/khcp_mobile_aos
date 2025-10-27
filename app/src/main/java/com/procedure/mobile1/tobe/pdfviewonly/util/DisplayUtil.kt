package com.procedure.mobile1.tobe.pdfviewonly.util

import android.content.Context
import android.content.res.Resources
import android.util.TypedValue

/**
 * Display Unit (사용 예시)
 * val dp100inPx = DisplayUtil.dpToPx(context, 100f)
 * val pxToDp = DisplayUtil.pxToDp(context, 200f)
 * val screenHeight = DisplayUtil.getScreenHeightPx()
 * val screenWidth = DisplayUtil.getScreenWidthPx()
 */
object DisplayUtil {

    /** dp → px */
    fun dpToPx(context: Context, dp: Float): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            context.resources.displayMetrics
        ).toInt()
    }

    /** px → dp */
    fun pxToDp(context: Context, px: Float): Float {
        val density = context.resources.displayMetrics.density
        return px / density
    }

    /** sp → px */
    fun spToPx(context: Context, sp: Float): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP,
            sp,
            context.resources.displayMetrics
        ).toInt()
    }

    /** px → sp */
    fun pxToSp(context: Context, px: Float): Float {
        val scaledDensity = context.resources.displayMetrics.scaledDensity
        return px / scaledDensity
    }

    /** 스크린 전체 높이 (px) */
    fun getScreenHeightPx(): Int {
        return Resources.getSystem().displayMetrics.heightPixels
    }

    /** 스크린 전체 너비 (px) */
    fun getScreenWidthPx(): Int {
        return Resources.getSystem().displayMetrics.widthPixels
    }
}