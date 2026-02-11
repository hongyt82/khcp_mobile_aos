package com.daon.pdf_frame.pdfviewer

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
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelStoreOwner
import androidx.recyclerview.widget.RecyclerView
import com.daon.pdf_frame.R
import com.daon.pdf_frame.common.DO_EditableCameraBox
import com.daon.pdf_frame.data.ConstraintsManager
import com.daon.pdf_frame.data.CtrlInfo
import com.daon.pdf_frame.data.CtrlLog
import com.daon.pdf_frame.data.DocInfo
import com.daon.pdf_frame.data.DrawingSettings
import com.daon.pdf_frame.data.OverlayManager
import com.daon.pdf_frame.data.PageTpl
import com.daon.pdf_frame.data.PathDeltaData
import com.daon.pdf_frame.data.SearchLineInfo
import com.daon.pdf_frame.data.TreeItem
import com.daon.pdf_frame.data.USER_PERMISSION
import com.daon.pdf_frame.data.toPathDelta
import com.daon.pdf_frame.data.toString0
import com.daon.pdf_frame.databinding.ListItemPdfPageBinding
import com.google.gson.Gson
import kotlinx.coroutines.*
import kotlin.coroutines.resume
import kotlin.math.max

class PdfViewAdapter(
    private val context: Context,
    private val owner: ViewModelStoreOwner,
    private val lifecycleOwner: LifecycleOwner,
    private val renderer: PdfRendererCore,
    private val pageSpacing: Rect,
    private val enableLoadingForPages: Boolean,
    private val userPermission: USER_PERMISSION,
    private val overlayManager: OverlayManager,
    private val constraintsManager: ConstraintsManager,
    private val drawingInfo: DrawingSettings,
    private val eventChangeEditPageMode: MutableLiveData<Boolean>? = null,
    private val eventRequestCameraOpen: MutableLiveData<DO_EditableCameraBox>? = null,
    private val eventRequestGalleryOpen: MutableLiveData<DO_EditableCameraBox>? = null,
    private var eventSetNACircleSlash: MutableLiveData<List<TreeItem>>? = null
) : RecyclerView.Adapter<PdfViewAdapter.PdfPageViewHolder>() {

    val listSearchResult: MutableList<SearchLineInfo> = mutableListOf()
    val ppcEvent:MutableLiveData<CtrlLog> = MutableLiveData()
    private var doClearDraw = false

    // 🟩 Adapter-level scope. All holder jobs are launched from here so we can cancel all when adapter cleared.
//    private val adapterJob = SupervisorJob()
    private val adapterScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    // 🟩 Single-thread dispatcher for PDF rendering to avoid concurrent renderer races
//    private val pdfDispatcher = Executors.newSingleThreadExecutor { r ->
//        Thread(r, "pdf-render-thread").apply { isDaemon = true }
//    }.asCoroutineDispatcher()

    fun clearDrawing() { doClearDraw = true; notifyDataSetChanged() }

    fun reDrawing() { notifyDataSetChanged() }

    //override fun getItemCount(): Int = renderer.getPageCount() //기존 pdf페이지로 페이지 설정
    override fun getItemCount(): Int = if(overlayManager.isInitialized)overlayManager.getPageCount() else renderer.pageCount()//템플릿 json 페이지로 페이지 설정

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PdfPageViewHolder {
        val inflater = LayoutInflater.from(context)
        return PdfPageViewHolder(
            ListItemPdfPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
//            DataBindingUtil.inflate(
//                inflater,
//                R.layout.list_item_pdf_page,
//                parent,
//                true
//            )
        )
    }
    override fun onBindViewHolder(holder: PdfPageViewHolder, position: Int) {
        holder.bind(position)
        holder.recalculateSize() // 스크롤 시 새로 로드될 때 높이 재계산
    }

    override fun onViewRecycled(holder: PdfPageViewHolder) {
        super.onViewRecycled(holder)
        holder.recycle()
    }

    fun setSearchResult(searchResults:List<SearchLineInfo>) {
        listSearchResult.clear()
        listSearchResult.addAll(searchResults)
        notifyDataSetChanged()
    }

    fun release() {
        adapterScope.cancel()   // 🔥 매우 중요
        notifyDataSetChanged()
    }

//    fun clear() {
//        adapterJob.cancelChildren()
//        adapterJob.cancel()
//        pdfDispatcher.close()
//    }

    inner class PdfPageViewHolder(private val itemBinding: ListItemPdfPageBinding) :
        RecyclerView.ViewHolder(itemBinding.root) {

        private var currentBoundPage = -1
        private var hasRealBitmap = false
        private val fallbackHandler = Handler(Looper.getMainLooper())
        private var fallbackRunnable: Runnable? = null
        var loadJob: Job? = null

        fun bind(position: Int) {
            Log.d("PDF_BIND", "bind position=$position")
            cancelJobs()
            hasRealBitmap = false

            itemBinding.pageView.setImageDrawable(null)

            itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility =
                if (enableLoadingForPages) View.VISIBLE else View.GONE
            itemBinding.overlayContainer.bindViewModel(owner, lifecycleOwner, eventChangeEditPageMode)
            itemBinding.overlayContainer.overlayManager = overlayManager
            itemBinding.overlayContainer.constraintsManager = constraintsManager
            itemBinding.overlayContainer.eventRequestCameraOpen = eventRequestCameraOpen
            itemBinding.overlayContainer.eventRequestGalleryOpen = eventRequestGalleryOpen
            itemBinding.overlayContainer.eventSetNACircleSlash = eventSetNACircleSlash
            itemBinding.drawControllerView.bindViewModel(owner, lifecycleOwner, drawingInfo, position+1)

            if(overlayManager.isInitialized){
                itemBinding.overlayContainer.curPdfPageNum = 0
                overlayManager.getPageTpl(position+1)?.let { pageTpl ->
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

            initOverlayController(position)
            initDrawingController(position)
        }

        private fun loadPage(position: Int) {
            currentBoundPage = position //새로 추가했으나 제대로 동작하는 확인 필요

            loadJob = adapterScope.launch {
                val boundPage = currentBoundPage
                waitForLayout(itemBinding.pageView)
                if (currentBoundPage != boundPage) return@launch
                itemBinding.pageView.post {
                    val width = itemBinding.pageView.width
                    renderer.requestBitmap(boundPage, width) { bitmap ->
                        bitmap?.let { bm ->
                            applyBitmap(boundPage, bm)
                        }
                    }
                }
            }

            //startPersistentFallbackRender(position)
        }


        private fun applyBitmap(page: Int, bmp: Bitmap) {
            if (page != currentBoundPage) return   // ⭐ 핵심 방어

            itemBinding.pageView.setImageBitmap(bmp)
            hasRealBitmap = true
            applyFadeInAnimation(itemBinding.pageView)
            itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility = View.GONE
        }

//        private fun retryRenderOnce(page: Int, width: Int, height: Int) {
//            Log.d("PDF_BIND", "retryRenderOnce(page=${page}, width=${width}, height=${height})")
//            adapterScope.launch {
//                val rendered = withContext(pdfDispatcher) { renderer.renderPageAwait(page, width, height) }
//                if (rendered != null && page == currentBoundPage && !hasRealBitmap) applyBitmap(page, rendered)
//            }
//        }


//        private fun startPersistentFallbackRender(page: Int, retries: Int = 8, delayMs: Long = 250L) {
//            fallbackRunnable?.let { fallbackHandler.removeCallbacks(it) }
//            val boundPage = currentBoundPage
//            var attempt = 0
//
//            // task 변수를 먼저 선언
//            lateinit var task: Runnable
//            task = object : Runnable {
//                override fun run() {
//                    if (currentBoundPage != boundPage || hasRealBitmap) return
//
//                    adapterScope.launch {
//                        val cached = withContext(Dispatchers.IO) { renderer.getBitmapFromCache(boundPage) }
//                        if (cached != null && currentBoundPage == boundPage) {
//                            applyBitmap(boundPage, cached)
//                        } else if (++attempt < retries) {
//                            // Runnable 변수 task를 사용
//                            fallbackHandler.postDelayed(task, delayMs)
//                        }
//                    }
//                }
//            }
//
//            fallbackRunnable = task
//            fallbackHandler.postDelayed(task, delayMs)
//        }


        // waits until view has a width > 0 (one-shot)
        private suspend fun waitForLayout(view: View) {
            if (view.width > 0 && view.height > 0) return
            suspendCancellableCoroutine<Unit> { cont ->
                view.post { cont.resume(Unit) }
            }
        }

        // recalc when bind called during scrolling
        fun recalculateSize() {
            val page = currentBoundPage
            if (page < 0) return
            renderer.getPageDimensionsAsync(page) { size ->
                itemBinding.pageView.post {
                    val actualWidth = itemBinding.pageView.width.takeIf { it > 0 }
                        ?: itemBinding.root.width.takeIf { it > 0 }
                        ?: context.resources.displayMetrics.widthPixels
                    val h = max(1, (actualWidth / size.width.toFloat() * size.height).toInt())
                    if (h != itemBinding.root.height) itemBinding.updateLayoutParams(h)
                }
            }
        }

        private fun initDrawingController(position: Int) {
            itemBinding.drawControllerView.matrix = itemBinding.pageView.matrix
            if (doClearDraw) {
                doClearDraw = false
                itemBinding.drawControllerView.clearCanvas()
            }
            setDrawingControllerWithPageNo(position + 1)
            //list<strokeData> 를 전송
            itemBinding.drawControllerView.eventChangePaths.observe(lifecycleOwner) { pair ->
                //Log.d("test", "DrawingControllerView onTouchEvent ACTION_UP pageNo:${pair.first},paths:${pair.second.toPathDeltaList()}")
                if (drawingInfo.enableDrawing.value == true) {
                    val pageNo = pair.first
                    val paths = pair.second
                    val listPathData = overlayManager.setPagePath(pageNo, paths)
                    val ctrlLog = CtrlLog(
                        DocInfo(
                            overlayManager.getOrNull()?.doc?.id ?: "",
                            overlayManager.getOrNull()?.doc?.publishId ?: "",
                            pageNo
                        ),
                        CtrlInfo("${pageNo}0000", "drawing"),
                        "dide",
                        "{\"paths\"=${listPathData}}")

                    //Log.d("test", "sendlog pageNo=${pageNo}, getPaths=${listPathData}")

                    //ppcEvent.postValue(ctrlLog)
                    overlayManager.setValue(ctrlLog.ctrl.id, ctrlLog.doc.pageNo, ctrlLog.value)
                }
            }
            //개별 strokeData를 전송
            itemBinding.drawControllerView.eventChangePath.observe(lifecycleOwner) { pair ->
                //Log.d("test", "send Log onTouchEvent pageNo:${pair.first},path:${pair.second.toPathDelta()}")
                if (drawingInfo.enableDrawing.value == true) {
                    val pageNo = pair.first
                    val path = pair.second

                    val pathDelta = path.toPathDelta()
                    val ctrlLog = CtrlLog(
                        DocInfo(
                            overlayManager.getOrNull()?.doc?.id ?: "",
                            overlayManager.getOrNull()?.doc?.publishId ?: "",
                            pageNo
                        ),
                        CtrlInfo("${pageNo}0000", "drawing"),
                        "dide",
                        pathDelta.toString0())

                    Log.d("test", "sendlog pageNo=${pageNo}, path=${pathDelta.toString0()}")

                    ppcEvent.postValue(ctrlLog)
                    //overlayManager.setValue(ctrlLog.ctrl.id, ctrlLog.doc.pageNo, ctrlLog.value)
                }
            }
        }

        private fun initOverlayController(position: Int) {
            itemBinding.overlayContainer.loadControlleresOnPage(position, listSearchResult)
            itemBinding.overlayContainer.ppcEvent.observe(lifecycleOwner) { ctrlLog ->
                ppcEvent.postValue(ctrlLog)
            }
        }

        private fun setDrawingControllerWithPageNo(pageNo: Int) {
            val paths = overlayManager.getPaths(pageNo)
            itemBinding.drawControllerView.setPaths(paths)
            val pageTpl: PageTpl? = overlayManager.getPageTpl(pageNo)
            pageTpl?.let {
                itemBinding.drawControllerView.setBasePageSize(it.width.toFloat(), it.height.toFloat())
            }
        }

        fun cancelJobs() {
            try {
                if (currentBoundPage >= 0) renderer.cancel(currentBoundPage)
            } catch (_: Exception) {}

            loadJob?.cancel()
            loadJob = null

            fallbackRunnable?.let {
                fallbackHandler.removeCallbacks(it)
                fallbackRunnable = null
            }

            hasRealBitmap = false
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

        fun recycle() {
            currentBoundPage = -1
        }
    }


}
