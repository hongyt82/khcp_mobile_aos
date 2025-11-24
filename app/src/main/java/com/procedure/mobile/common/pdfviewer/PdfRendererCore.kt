package com.procedure.mobile.common.pdfviewer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.Build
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

    // PDF별 전용 BitmapPool
    private val bitmapPool = BitmapPool()

    companion object {
        const val LOG_TAG = "PdfRendererCore"
        const val METRICS_TAG = "PdfRendererCore_Metrics"
        const val prefetchDistance = 2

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
            core
        }

        fun getFileDescriptor(file: File): ParcelFileDescriptor {
            val safeFile = File(sanitizeFilePath(file.path))
            return ParcelFileDescriptor.open(safeFile, ParcelFileDescriptor.MODE_READ_ONLY)
        }

        private fun sanitizeFilePath(filePath: String): String {
            return try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val path = java.nio.file.Paths.get(filePath)
                    if (java.nio.file.Files.exists(path)) filePath else ""
                } else filePath
            } catch (e: Exception) {
                ""
            }
        }
    }

    fun getPageCount(): Int = pageCount.get().takeIf { isRendererOpen } ?: 0

    suspend fun getBitmapFromCache(pageNo: Int): Bitmap? = cacheManager.getBitmapFromCache(pageNo)

    private suspend fun addBitmapToCache(pageNo: Int, bitmap: Bitmap) = cacheManager.addBitmapToCache(pageNo, bitmap)

    private suspend fun pageExistInCache(pageNo: Int): Boolean = cacheManager.pageExistsInCache(pageNo)

    fun cancelRender(pageNo: Int) {
        renderJobs[pageNo]?.cancel()
        renderJobs.remove(pageNo)
    }

    fun cancelPrefetch() {
        prefetchJob?.cancel()
    }

    fun schedulePrefetch(currentPage: Int, width: Int, height: Int, direction: Int) {
        prefetchJob?.cancel()
        prefetchJob = scope.launch {
            delay(100)
            prefetchPagesAround(currentPage, width, height, direction)
        }
    }

    private suspend fun prefetchPagesAround(currentPage: Int, fallbackWidth: Int, fallbackHeight: Int, direction: Int) {
        val range = when (direction) {
            1 -> (currentPage + 1)..(currentPage + prefetchDistance)
            -1 -> (currentPage - prefetchDistance) until currentPage
            else -> (currentPage - prefetchDistance)..(currentPage + prefetchDistance)
        }
        val sortedPages = range.filter { it in 0 until getPageCount() }
            .filter { !pageExistInCache(it) }
            .sortedBy { abs(it - currentPage) }

        sortedPages.forEach { pageNo ->
            if (renderJobs[pageNo]?.isActive != true) {
                renderJobs[pageNo]?.cancel()
                renderJobs[pageNo] = scope.launch {
                    val size = withPdfPage(pageNo) { page -> Size(page.width, page.height) } ?: Size(fallbackWidth, fallbackHeight)
                    val aspectRatio = size.width.toFloat() / size.height.toFloat()
                    val height = (fallbackWidth / aspectRatio).toInt().coerceAtLeast(1)
                    val bitmap = bitmapPool.getBitmap(fallbackWidth, height)
                    renderPage(pageNo, bitmap) { success, _, _ ->
                        if (!success) bitmapPool.recycleBitmap(bitmap)
                    }
                }
            }
        }
    }

    fun getPageDimensionsAsync(pageNo: Int, callback: (Size) -> Unit) {
        pageDimensionCache[pageNo]?.let { callback(it); return }
        scope.launch {
            val size = withPdfPage(pageNo) { page ->
                Size(page.width, page.height).also { pageDimensionCache[pageNo] = it }
            } ?: Size(1, 1)
            withContext(Dispatchers.Main) { callback(size) }
        }
    }

    fun renderPage(
        pageNo: Int,
        bitmap: Bitmap,
        onBitmapReady: ((success: Boolean, pageNo: Int, bitmap: Bitmap?) -> Unit)? = null
    ) {
        scope.launch {
            if (pageNo !in 0 until getPageCount()) {
                withContext(Dispatchers.Main) { onBitmapReady?.invoke(false, pageNo, null) }
                return@launch
            }

            renderJobs[pageNo]?.cancel()
            renderJobs[pageNo] = launch {
                var renderedBitmap: Bitmap? = null
                var success = false
                renderLock.withLock {
                    if (!isRendererOpen) return@withLock
                    val page = openPageSafely(pageNo) ?: return@withLock
                    try {
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        addBitmapToCache(pageNo, bitmap)
                        renderedBitmap = bitmap
                        success = true
                    } catch (e: Exception) {
                        Log.e(LOG_TAG, "Error rendering page $pageNo: ${e.message}", e)
                    }
                }
                withContext(Dispatchers.Main) { onBitmapReady?.invoke(success, pageNo, renderedBitmap) }
            }
        }
    }

    suspend fun renderPageAwait(pageNo: Int, width: Int, height: Int): Bitmap? =
        suspendCancellableCoroutine { cont ->
            val bitmap = bitmapPool.getBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1))
            renderPage(pageNo, bitmap) { success, _, bmp ->
                if (success) cont.resume(bmp ?: bitmap)
                else {
                    bitmapPool.recycleBitmap(bitmap)
                    cont.resume(null)
                }
            }

            cont.invokeOnCancellation {
                try { cancelRender(pageNo) } catch (_: Throwable) {}
            }
        }

    private suspend fun <T> withPdfPage(pageNo: Int, block: (PdfRenderer.Page) -> T): T? =
        withContext(Dispatchers.IO) {
            renderLock.withLock {
                if (!isRendererOpen) return@withContext null
                try {
                    pdfRenderer.openPage(pageNo).use(block)
                } catch (e: Exception) {
                    Log.e(LOG_TAG, "withPdfPage error: ${e.message}", e)
                    null
                }
            }
        }

    private fun openPageSafely(pageNo: Int): PdfRenderer.Page? {
        if (!isRendererOpen) return null
        openPages[pageNo]?.let { return it }
        return try {
            val page = pdfRenderer.openPage(pageNo)
            openPages[pageNo] = page
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && openPages.size > 5) {
                openPages.keys.minOrNull()?.let { openPages.remove(it)?.close() }
            }
            page
        } catch (e: Exception) {
            Log.e(LOG_TAG, "Error opening page $pageNo: ${e.message}", e)
            null
        }
    }

    fun closePdfRender() {
        if (!isRendererOpen) return
        scope.coroutineContext.cancelChildren()
        openPages.values.forEach { it.close() }
        openPages.clear()
        runCatching { pdfRenderer.close() }.onFailure { Log.e(LOG_TAG, "close PdfRenderer: ${it.message}", it) }
        runCatching { fileDescriptor.close() }.onFailure { Log.e(LOG_TAG, "close FD: ${it.message}", it) }
        isRendererOpen = false
    }

    fun getIsRenderOpen(): Boolean = isRendererOpen

    fun preloadPageDimensions() {
        scope.launch {
            for (pageNo in 0 until getPageCount()) {
                if (!pageDimensionCache.containsKey(pageNo)) {
                    withPdfPage(pageNo) { page ->
                        pageDimensionCache[pageNo] = Size(page.width, page.height)
                    }
                }
            }
        }
    }

    private class BitmapPool {
        private val pool = mutableListOf<Bitmap>()
        private val maxPoolSize = 8

        fun getBitmap(width: Int, height: Int, config: Bitmap.Config = Bitmap.Config.ARGB_8888): Bitmap {
            synchronized(pool) {
                val iterator = pool.iterator()
                while (iterator.hasNext()) {
                    val bmp = iterator.next()
                    if (!bmp.isRecycled && bmp.width == width && bmp.height == height) {
                        iterator.remove()
                        return bmp
                    }
                }
            }
            return Bitmap.createBitmap(width, height, config)
        }

        fun recycleBitmap(bitmap: Bitmap) {
            if (!bitmap.isRecycled) {
                synchronized(pool) {
                    if (pool.size < maxPoolSize) pool.add(bitmap)
                    else bitmap.recycle()
                }
            }
        }
    }

}
