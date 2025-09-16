package com.procedure.mobile.tobe.proto.util

import android.app.Activity
import android.content.res.Configuration
import android.util.DisplayMetrics
import kotlin.math.roundToInt

data class ScreenInfo(
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val density: Float,
    val widthDp: Int,
    val heightDp: Int,
    val orientation: Int, // Configuration.ORIENTATION_*
    val smallestWidthDp: Int
)

fun Activity.readScreenInfo(): ScreenInfo {
    val dm = DisplayMetrics()
    @Suppress("DEPRECATION")
    windowManager.defaultDisplay.getMetrics(dm)
    val cfg = resources.configuration
    val widthDp = (dm.widthPixels / dm.density).roundToInt()
    val heightDp = (dm.heightPixels / dm.density).roundToInt()
    val sw = cfg.smallestScreenWidthDp
    return ScreenInfo(
        dm.widthPixels, dm.heightPixels, dm.densityDpi, dm.density,
        widthDp, heightDp, cfg.orientation, sw
    )
}

fun isTabletLike(si: ScreenInfo): Boolean = si.smallestWidthDp >= 600
