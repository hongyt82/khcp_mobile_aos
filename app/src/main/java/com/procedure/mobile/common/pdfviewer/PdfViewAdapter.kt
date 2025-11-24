package com.procedure.mobile.common.pdfviewer

import android.content.Context
import android.graphics.Bitmap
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
import kotlin.coroutines.resume
import kotlin.math.max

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
        private var fallbackRunnable: Runnable? = null
        var loadJob: Job? = null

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
            loadJob = adapterScope.launch {
                waitForLayout(itemBinding.pageView)
                if (currentBoundPage != position) return@launch

                val size = suspendCancellableCoroutine<android.util.Size?> { cont ->
                    renderer.getPageDimensionsAsync(position) { s -> cont.resume(s) }
                } ?: return@launch

                if (currentBoundPage != position) return@launch

                val actualWidth = itemBinding.pageView.width.takeIf { it > 0 }
                    ?: itemBinding.root.width.takeIf { it > 0 }
                    ?: context.resources.displayMetrics.widthPixels
                val aspectRatio = size.width.toFloat() / size.height.toFloat()
                val height = max(1, (actualWidth / aspectRatio).toInt())

                itemBinding.updateLayoutParams(height)

                val cached = withContext(Dispatchers.IO) { renderer.getBitmapFromCache(position) }
                if (cached != null && currentBoundPage == position) {
                    applyBitmap(position, cached)
                    return@launch
                }

                val rendered = withContext(pdfDispatcher) {
                    renderer.renderPageAwait(position, actualWidth, height)
                }

                if (rendered != null && currentBoundPage == position) {
                    applyBitmap(position, rendered)
                    renderer.schedulePrefetch(position, actualWidth, height, parentView.getScrollDirection())
                } else {
                    retryRenderOnce(position, actualWidth, height)
                }
            }

            startPersistentFallbackRender(position)
        }

        private fun applyBitmap(page: Int, bmp: Bitmap) {
            itemBinding.pageView.setImageBitmap(bmp)
            hasRealBitmap = true
            applyFadeInAnimation(itemBinding.pageView)
            itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility = View.GONE
        }

        private fun retryRenderOnce(page: Int, width: Int, height: Int) {
            adapterScope.launch {
                val rendered = withContext(pdfDispatcher) { renderer.renderPageAwait(page, width, height) }
                if (rendered != null && page == currentBoundPage && !hasRealBitmap) {
                    applyBitmap(page, rendered)
                }
            }
        }

        private fun startPersistentFallbackRender(page: Int, retries: Int = 8, delayMs: Long = 250L) {
            // 이전 fallback 취소
            fallbackRunnable?.let { fallbackHandler.removeCallbacks(it) }

            var attempt = 0
            lateinit var task: Runnable

            task = object : Runnable {
                override fun run() {
                    if (currentBoundPage != page || hasRealBitmap) return

                    adapterScope.launch {
                        val cached = withContext(Dispatchers.IO) { renderer.getBitmapFromCache(page) }
                        if (cached != null && currentBoundPage == page) {
                            applyBitmap(page, cached)
                        } else {
                            attempt++
                            if (attempt < retries) {
                                fallbackHandler.postDelayed(task, delayMs)
                            }
                        }
                    }
                }
            }

            fallbackRunnable = task
            fallbackHandler.postDelayed(task, delayMs)
        }

        // waits until view has a width > 0 (one-shot)
        private suspend fun waitForLayout(view: View) {
            if (view.width > 0 && view.height > 0) return
            suspendCancellableCoroutine<Unit> { cont ->
                val posted = Runnable {
                    if (!cont.isCompleted) cont.resume(Unit)
                }
                view.post(posted)
                cont.invokeOnCancellation { /* nothing */ }
            }
        }

        // recalc when bind called during scrolling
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
                    val height = max(1, (actualWidth / aspectRatio).toInt())
                    if (height != itemBinding.root.height) itemBinding.updateLayoutParams(height)
                }
            }
        }

        private fun initDrawingController(position: Int) {
            itemBinding.drawControllerView.matrix = itemBinding.pageView.matrix

            when {
                doClearDraw -> {
                    doClearDraw = false
                    itemBinding.drawControllerView.clearCanvas()
                }
            }

            setDrawingControllerWithPageNo(position + 1)

            itemBinding.drawControllerView.eventChangePaths.observe(lifecycleOwner) { pair ->
                if (drawingInfo.enableDrawing.value == true) {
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
            val pageTpl: PageTpl? = templateManager.getPageTpl(pageNo)
            pageTpl?.let {
                itemBinding.drawControllerView.setBasePageSize(it.width.toFloat(), it.height.toFloat())
            }
        }

        fun cancelJobs() {
            try { if (currentBoundPage >= 0) renderer.cancelRender(currentBoundPage) } catch (_: Exception) {}
            loadJob?.cancel()
            loadJob = null
            fallbackRunnable?.let { fallbackHandler.removeCallbacks(it); fallbackRunnable = null }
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

        private fun applyFadeInAnimation(view: View) {
            view.startAnimation(AlphaAnimation(0F, 1F).apply {
                interpolator = LinearInterpolator()
                duration = 300
            })
        }
    }

    fun clear() {
        adapterJob.cancelChildren()
        adapterJob.cancel()
        pdfDispatcher.close()
    }
}
