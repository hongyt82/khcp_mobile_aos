package com.procedure.mobile.common.pdfviewer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.Log
import android.util.Size
import com.procedure.mobile.common.pdfviewer.util.CacheManager
import com.procedure.mobile.common.pdfviewer.util.CacheStrategy
import com.procedure.mobile.common.pdfviewer.util.CommonUtils
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs
import kotlin.coroutines.resume

class PdfRendererCore private constructor(
    private val fileDescriptor: ParcelFileDescriptor,
    private val cacheManager: CacheManager,
    private val pdfRenderer: PdfRenderer
) {

    private var isRendererOpen = true
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val renderLock = Mutex()
    private val pageCount = AtomicInteger(pdfRenderer.pageCount)

    private val openPages = ConcurrentHashMap<Int, PdfRenderer.Page>()
    private val renderJobs = ConcurrentHashMap<Int, Job>()
    private val pageDimensionCache = mutableMapOf<Int, Size>()
    private var prefetchJob: Job? = null

    companion object {
        var enableDebugMetrics: Boolean = true
        const val prefetchDistance: Int = 2

        suspend fun create(
            context: Context,
            fileDescriptor: ParcelFileDescriptor,
            cacheIdentifier: String,
            cacheStrategy: CacheStrategy
        ): PdfRendererCore = withContext(Dispatchers.IO) {
            val pdfRenderer = PdfRenderer(fileDescriptor)
            val manager = CacheManager(context, cacheIdentifier, cacheStrategy).apply { initialize() }
            val core = PdfRendererCore(fileDescriptor, manager, pdfRenderer)
            core.preloadPageDimensions()
            return@withContext core
        }

        fun getFileDescriptor(file: File): ParcelFileDescriptor {
            return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        }
    }

    fun getIsRenderOpen(): Boolean = isRendererOpen

    fun getPageCount(): Int = pageCount.get().takeIf { isRendererOpen } ?: 0

    suspend fun getBitmapFromCache(pageNo: Int): Bitmap? = cacheManager.getBitmapFromCache(pageNo)

    fun cancelRender(pageNo: Int) {
        renderJobs[pageNo]?.cancel()
        renderJobs.remove(pageNo)
    }

    suspend fun renderPageAwait(pageNo: Int, width: Int, height: Int): Bitmap? =
        suspendCancellableCoroutine { cont ->
            val bitmap = CommonUtils.BitmapPool.getBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1))
            renderPage(pageNo, bitmap) { success, _, renderedBitmap ->
                if (success) cont.resume(renderedBitmap ?: bitmap)
                else {
                    CommonUtils.BitmapPool.recycleBitmap(bitmap)
                    cont.resume(null)
                }
            }

            cont.invokeOnCancellation {
                try { cancelRender(pageNo) } catch (_: Throwable) {}
            }
        }

    fun renderPage(
        pageNo: Int,
        bitmap: Bitmap,
        onBitmapReady: ((success: Boolean, pageNo: Int, bitmap: Bitmap?) -> Unit)? = null
    ) {
        if (pageNo < 0 || pageNo >= getPageCount()) {
            onBitmapReady?.invoke(false, pageNo, null)
            return
        }

        if (renderJobs[pageNo]?.isActive == true) return
        renderJobs[pageNo]?.cancel()
        renderJobs[pageNo] = scope.launch {
            var success = false
            var renderedBitmap: Bitmap? = null

            renderLock.withLock {
                if (!isRendererOpen) return@withLock
                val pdfPage = openPageSafely(pageNo) ?: return@withLock
                try {
                    pdfPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    cacheManager.addBitmapToCache(pageNo, bitmap)
                    success = true
                    renderedBitmap = bitmap
                } catch (_: Exception) {}
            }

            withContext(Dispatchers.Main) {
                onBitmapReady?.invoke(success, pageNo, renderedBitmap)
            }
        }
    }

    fun getPageDimensionsAsync(pageNo: Int, callback: (Size) -> Unit) {
        pageDimensionCache[pageNo]?.let {
            callback(it)
            return
        }

        scope.launch {
            val size = withPdfPage(pageNo) { Size(it.width, it.height) } ?: Size(1,1)
            pageDimensionCache[pageNo] = size
            withContext(Dispatchers.Main) { callback(size) }
        }
    }

    suspend fun awaitPageDimensions(pageNo: Int): Size? =
        suspendCancellableCoroutine { cont ->
            getPageDimensionsAsync(pageNo) { cont.resume(it) {} }
        }

    private suspend fun <T> withPdfPage(pageNo: Int, block: (PdfRenderer.Page) -> T): T? =
        withContext(Dispatchers.IO) {
            renderLock.withLock {
                if (!isRendererOpen) return@withContext null
                try {
                    pdfRenderer.openPage(pageNo).use(block)
                } catch (_: Exception) { null }
            }
        }

    private fun openPageSafely(pageNo: Int): PdfRenderer.Page? {
        if (!isRendererOpen) return null
        openPages[pageNo]?.let { return it }
        return try {
            val page = pdfRenderer.openPage(pageNo)
            openPages[pageNo] = page
            if (openPages.size > 5) {
                openPages.keys.minOrNull()?.let { openPages.remove(it)?.close() }
            }
            page
        } catch (_: Exception) { null }
    }

    private fun preloadPageDimensions() {
        scope.launch {
            for (i in 0 until getPageCount()) {
                withPdfPage(i) { page ->
                    pageDimensionCache[i] = Size(page.width, page.height)
                }
            }
        }
    }

    fun schedulePrefetch(currentPage: Int, width: Int, height: Int, direction: Int) {
        prefetchJob?.cancel()
        prefetchJob = scope.launch {
            delay(100)
            val range = when(direction) {
                1 -> (currentPage+1)..(currentPage+prefetchDistance)
                -1 -> (currentPage-prefetchDistance) until currentPage
                else -> (currentPage-prefetchDistance)..(currentPage+prefetchDistance)
            }
            range.filter { it in 0 until getPageCount() }.forEach { pageNo ->
                if (!cacheManager.pageExistsInCache(pageNo)) {
                    val size = pageDimensionCache[pageNo] ?: Size(width, height)
                    val aspectRatio = size.width.toFloat()/size.height.toFloat()
                    val h = (width / aspectRatio).toInt()
                    scope.launch { renderPageAwait(pageNo, width, h) }
                }
            }
        }
    }

    fun closePdfRender() {
        isRendererOpen = false
        scope.coroutineContext.cancelChildren()
        openPages.values.forEach { runCatching { it.close() } }
        openPages.clear()
        runCatching { pdfRenderer.close() }
        runCatching { fileDescriptor.close() }
    }
}
