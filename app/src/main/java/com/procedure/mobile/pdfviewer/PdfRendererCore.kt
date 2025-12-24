package com.procedure.mobile.pdfviewer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.Log
import android.util.Size
import com.procedure.mobile.pdfviewer.util.BitmapCache
import com.procedure.mobile.pdfviewer.util.CacheManager
import com.procedure.mobile.pdfviewer.util.CacheStrategy
import com.procedure.mobile.pdfviewer.util.CommonUtils
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs
import kotlin.coroutines.resume

class PdfRendererCore private constructor(
    private val pdfRenderer: PdfRenderer,
    private val cache: BitmapCache
) {

    companion object {
        fun create(fd: ParcelFileDescriptor): PdfRendererCore {
            return PdfRendererCore(
                PdfRenderer(fd),
                BitmapCache(64) // 64MB
            )
        }
    }

    private val renderJobs = ConcurrentHashMap<Int, Job>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun pageCount(): Int = pdfRenderer.pageCount

    fun cancel(page: Int) {
        renderJobs.remove(page)?.cancel()
    }

    fun clear() {
        renderJobs.values.forEach { it.cancel() }
        cache.clear()
        pdfRenderer.close()
    }

    fun requestBitmap(
        page: Int,
        width: Int,
        callback: (Bitmap?) -> Unit
    ) {
        val key = "p$page-$width"

        cache.get(key)?.let {
            callback(it)
            return
        }

        cancel(page)

        renderJobs[page] = scope.launch {
            try {
                val pdfPage = pdfRenderer.openPage(page)
                val height = (width * pdfPage.height / pdfPage.width)
                val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                pdfPage.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                pdfPage.close()
                cache.put(key, bmp)
                withContext(Dispatchers.Main) { callback(bmp) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { callback(null) }
            }
        }
    }
}
