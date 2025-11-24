package com.procedure.mobile.common.pdfviewer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.LinearInterpolator
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelStoreOwner
import androidx.recyclerview.widget.RecyclerView
import com.procedure.mobile.common.pdfviewer.util.CommonUtils
import com.procedure.mobile.data.ConstraintsManager
import com.procedure.mobile.data.CtrlInfo
import com.procedure.mobile.data.CtrlLog
import com.procedure.mobile.data.DocInfo
import com.procedure.mobile.data.DrawingSettings
import com.procedure.mobile.data.SearchLineInfo
import com.procedure.mobile.databinding.ListItemPdfPageBinding
import com.procedure.mobile.data.TemplateManager
import com.procedure.mobile.data.PageTpl
import kotlinx.coroutines.*
import java.util.concurrent.Executors

class PdfViewAdapter(
    private val context: Context,
    private val owner: ViewModelStoreOwner,
    private val lifecycleOwner: LifecycleOwner,
    private val renderer: PdfRendererCore,
    private val parentView: PdfRendererView,
    private val pageSpacing: Rect,
    private val enableLoadingForPages: Boolean,
    private val templateManager: TemplateManager,
    private val constraintsManager: ConstraintsManager,
    private val drawingInfo: DrawingSettings
) : RecyclerView.Adapter<PdfViewAdapter.PdfPageViewHolder>() {

    val listSearchResult: MutableList<SearchLineInfo> = mutableListOf()
    val ppcEvent = MutableLiveData<CtrlLog>()
    private var doClearDraw = false
    var docId:String = "5455n"

    // 🟩 Adapter-level scope. All holder jobs are launched from here so we can cancel all when adapter cleared.
    private val adapterJob = SupervisorJob()
    private val adapterScope = CoroutineScope(adapterJob + Dispatchers.Main.immediate)

    // 🟩 Single-thread dispatcher for PDF rendering to avoid concurrent renderer races
    private val pdfDispatcher = Executors.newSingleThreadExecutor { r ->
        Thread(r, "pdf-render-thread").apply { isDaemon = true }
    }.asCoroutineDispatcher()

    fun clearDrawing() { doClearDraw = true; notifyDataSetChanged() }

    fun reDrawing() { notifyDataSetChanged() }

    //override fun getItemCount(): Int = renderer.getPageCount() //기존 pdf페이지로 페이지 설정
    override fun getItemCount(): Int = if(templateManager.isInitialized)templateManager.getPageCount() else renderer.getPageCount()//템플릿 json 페이지로 페이지 설정

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PdfPageViewHolder =
        PdfPageViewHolder(
            ListItemPdfPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun onBindViewHolder(holder: PdfPageViewHolder, position: Int) {
        holder.bind(position)
        holder.recalculateSize() // 스크롤 시 새로 로드될 때 높이 재계산
    }

    override fun onViewRecycled(holder: PdfPageViewHolder) {
        super.onViewRecycled(holder)
        holder.cancelJobs()
    }

    fun setSearchResult(searchResults:List<SearchLineInfo>) {
        listSearchResult.clear()
        listSearchResult.addAll(searchResults)
        notifyDataSetChanged()
    }

    inner class PdfPageViewHolder(private val itemBinding: ListItemPdfPageBinding) :
        RecyclerView.ViewHolder(itemBinding.root) {

        private var currentBoundPage = -1
        private var hasRealBitmap = false
        private val fallbackHandler = Handler(Looper.getMainLooper())

        var loadJob: Job? = null

        private val DEBUG_LOGS_ENABLED = true

        fun bind(position: Int) {
            cancelJobs()
            hasRealBitmap = false
            //scope = MainScope()

            itemBinding.pageView.setImageBitmap(null)
            itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility =
                if (enableLoadingForPages) View.VISIBLE else View.GONE
            itemBinding.overlayContainer.bindViewModel(owner, lifecycleOwner)
            itemBinding.overlayContainer.templateManager = templateManager
            itemBinding.overlayContainer.constraintsManager = constraintsManager
            itemBinding.drawControllerView.bindViewModel(owner, lifecycleOwner, drawingInfo, position+1)

            if(templateManager.isInitialized){
                itemBinding.overlayContainer.curPdfPageNum = 0
                templateManager.getPageTpl(position+1)?.let { pageTpl ->
                    currentBoundPage = pageTpl.pdfPageNo - 1
                    itemBinding.overlayContainer.curPdfPageNum = pageTpl.pdfPageNo
                    if (pageTpl.pdfPageNo > 0) {
                        loadPage(pageTpl.pdfPageNo - 1)
                    }else{
                        itemBinding.pageView.post {
                            val actualWidth = context.resources.displayMetrics.widthPixels
                            val aspectRatio = pageTpl.width.toFloat() / pageTpl.height.toFloat()
                            val height = (actualWidth / aspectRatio).toInt()

                            itemBinding.updateLayoutParams(height)
                        }
                    }
                }
            }else{
                currentBoundPage = position
                itemBinding.overlayContainer.curPdfPageNum = position + 1
                loadPage(position)
            }

            itemBinding.overlayContainer.loadControlleresOnPage(position, listSearchResult)
            initDrawingController(position)

            itemBinding.overlayContainer.ppcEvent.observe(lifecycleOwner) { ctrlLog ->
                ppcEvent.postValue(ctrlLog)
            }
        }

        private fun loadPage(position: Int) {
            // 🟩 Use adapterScope to launch holder work; keep reference in loadJob
            loadJob = adapterScope.launch {
                val cached = withContext(Dispatchers.IO) { renderer.getBitmapFromCache(position) }


                renderer.getPageDimensionsAsync(position) { size ->
                    if (currentBoundPage != position) return@getPageDimensionsAsync


                    itemBinding.pageView.post {
                        val actualWidth = itemBinding.pageView.width.takeIf { it > 0 }
                            ?: itemBinding.root.width.takeIf { it > 0 }
                            ?: context.resources.displayMetrics.widthPixels


                        val aspectRatio = size.width.toFloat() / size.height.toFloat()
                        val height = (actualWidth / aspectRatio).toInt()


                        itemBinding.updateLayoutParams(height)


                        if (cached != null && currentBoundPage == position) {
                            itemBinding.pageView.setImageBitmap(cached)
                            hasRealBitmap = true
                            applyFadeInAnimation(itemBinding.pageView)
                            itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility = View.GONE
                        } else {
// 🟩 Render in single-threaded pdfDispatcher to avoid race
                            renderAndApplyBitmap(position, actualWidth, height)
                        }


                        if (DEBUG_LOGS_ENABLED) Log.d("PdfViewAdapter", "page=$position size=$size → width=$actualWidth, height=$height (recalculated)")
                    }
                }
            }

            startPersistentFallbackRender(position)
        }

        // 🔹 스크롤 시 화면에 새로 로드될 때 높이 재계산
        fun recalculateSize() {
            val page = currentBoundPage
            if (page < 0) return
            renderer.getPageDimensionsAsync(page) { size ->
                if (currentBoundPage != page) return@getPageDimensionsAsync

                itemBinding.pageView.post {
                    val actualWidth = itemBinding.pageView.width.takeIf { it > 0 }
                        ?: itemBinding.root.width.takeIf { it > 0 }
                        ?: context.resources.displayMetrics.widthPixels
                    val aspectRatio = size.width.toFloat() / size.height.toFloat()
                    val height = (actualWidth / aspectRatio).toInt()

                    if (height != itemBinding.root.height)
                        itemBinding.updateLayoutParams(height)
                    Log.d("PdfViewAdapter", "♻️ recalculated height=$height for page $page")
                }
            }
        }

        private fun initDrawingController(position: Int) {
            itemBinding.drawControllerView.matrix = itemBinding.pageView.matrix

            when {
                doClearDraw -> { doClearDraw=false; itemBinding.drawControllerView.clearCanvas() }
            }

            setDrawingControllerWithPageNo(position + 1)

            itemBinding.drawControllerView.eventChangePaths.observe(lifecycleOwner) { pair ->
                if(drawingInfo.enableDrawing.value == true) {
                    val pageNo = pair.first
                    val paths = pair.second
                    val listPathData = templateManager.setPagePath(pageNo, paths)

                    val ctrlLog = CtrlLog(
                        DocInfo(
                            docId,
                            "20250930",
                            pageNo
                        ),
                        CtrlInfo(
                            "${pageNo}0000",
                            "drawing"
                        ),
                        "dide",
                        "${listPathData}"
                    )
                    ppcEvent.postValue(ctrlLog)
                }
            }
        }

        private fun setDrawingControllerWithPageNo(pageNo: Int) {
            val paths = templateManager.getPaths(pageNo)
            itemBinding.drawControllerView.setPaths(paths)
            val pageTpl:PageTpl? = templateManager.getPageTpl(pageNo)
            pageTpl?.let{
                itemBinding.drawControllerView.setBasePageSize(it.width.toFloat(), it.height.toFloat())
            }
        }

        private fun renderAndApplyBitmap(page: Int, width: Int, height: Int) {
            // cancel any previous job for safety
            loadJob?.cancel()


// create a fresh bitmap (avoid reusing pooled bitmaps)
            val bitmap = Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)


// launch rendering on pdfDispatcher
            loadJob = adapterScope.launch {
                val successBitmap: Bitmap? = withContext(pdfDispatcher) {
                    try {
// renderer.renderPage uses callback; wrap it
                        suspendCancellableCoroutine<Bitmap?> { cont ->
                            renderer.renderPage(page, bitmap) { success, pageNo, rendered ->
                                if (cont.isActive) {
                                    if (success) cont.resume(rendered ?: bitmap, null)
                                    else cont.resume(null, null)
                                }
                            }
                            cont.invokeOnCancellation {
// no direct cancel to renderer, but we let caller ignore result
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("PdfViewAdapter", "render error", e)
                        null
                    }
                }


                if (successBitmap != null && currentBoundPage == page) {
                    itemBinding.pageView.setImageBitmap(successBitmap)
                    hasRealBitmap = true
                    applyFadeInAnimation(itemBinding.pageView)
                    itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility = View.GONE


                    renderer.schedulePrefetch(
                        currentPage = page,
                        width = width,
                        height = height,
                        direction = parentView.getScrollDirection()
                    )
                } else {
// failed rendering -> release bitmap explicitly
                    if (!bitmap.isRecycled) bitmap.recycle()
// we can schedule a single retry attempt via retryRenderOnce
                    retryRenderOnce(page, width, height)
                }
            }
        }

        private fun retryRenderOnce(page: Int, width: Int, height: Int) {
            // simple single retry using pdfDispatcher
            val retryBitmap = Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            adapterScope.launch {
                val rendered = withContext(pdfDispatcher) {
                    try {
                        suspendCancellableCoroutine<Bitmap?> { cont ->
                            renderer.renderPage(page, retryBitmap) { success, pageNo, bmp ->
                                if (cont.isActive) {
                                    if (success) cont.resume(bmp ?: retryBitmap, null)
                                    else cont.resume(null, null)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        null
                    }
                }


                if (rendered != null && page == currentBoundPage && !hasRealBitmap) {
                    itemBinding.pageView.setImageBitmap(rendered)
                    hasRealBitmap = true
                    applyFadeInAnimation(itemBinding.pageView)
                    itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility = View.GONE
                } else {
                    if (!retryBitmap.isRecycled) retryBitmap.recycle()
                }
            }
        }

        private fun startPersistentFallbackRender(page: Int, retries: Int = 10, delayMs: Long = 200L) {
            var attempt = 0
            lateinit var task: Runnable
            task = object : Runnable {
                override fun run() {
                    if (currentBoundPage != page || hasRealBitmap) return
// use adapterScope to check cache
                    adapterScope.launch {
                        val cached = withContext(Dispatchers.IO) { renderer.getBitmapFromCache(page) }
                        if (cached != null && currentBoundPage == page) {
                            itemBinding.pageView.setImageBitmap(cached)
                            hasRealBitmap = true
                            applyFadeInAnimation(itemBinding.pageView)
                            itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility = View.GONE
                        } else {
                            attempt++
                            if (attempt < retries) fallbackHandler.postDelayed(task, delayMs)
                        }
                    }
                }
            }
            fallbackHandler.postDelayed(task, delayMs)
        }

        private fun ListItemPdfPageBinding.updateLayoutParams(height: Int) {
            root.layoutParams = root.layoutParams.apply {
                this.height = height
                (this as? ViewGroup.MarginLayoutParams)?.setMargins(
                    pageSpacing.left, pageSpacing.top, pageSpacing.right, pageSpacing.bottom
                )
            }
            root.requestLayout()
        }

        //fun cancelJobs() = scope.cancel()
        fun cancelJobs() {
// 🟩 Cancel holder job only; do NOT cancel adapterScope
            loadJob?.cancel()
            loadJob = null
        }

        private fun applyFadeInAnimation(view: View) {
            view.startAnimation(AlphaAnimation(0F, 1F).apply {
                interpolator = LinearInterpolator()
                duration = 300
            })
        }
    }

    // Clean up adapter scope when adapter is no longer used
    fun clear() {
        adapterJob.cancelChildren()
        adapterJob.cancel()
        pdfDispatcher.close()
    }
}
