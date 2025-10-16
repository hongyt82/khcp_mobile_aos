package com.procedure.mobile.tobe.pdfviewer

import android.content.Context
import android.graphics.Color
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
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.procedure.mobile.tobe.pdfviewer.util.CommonUtils
import com.procedure.mobile.databinding.ListItemPdfPageBinding
import com.procedure.mobile.tobe.instance.TemplateManager
import com.procedure.mobile.tobe.instance.model.PdfPageInfo
import com.procedure.mobile.tobe.instance.model.Template
import com.procedure.mobile.tobe.pdfPageControllerManager.PdfPageControllerManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * PDFView Adapter
 * 오버레이 전개 Adpater
 * overlayContainer 의 객체 직접 접근 가능한 객체
 */
internal class PdfViewAdapter(
    private val context: Context,
    private val renderer: PdfRendererCore,
    private val parentView: PdfRendererView,
    private val pageSpacing: Rect,
    private val enableLoadingForPages: Boolean
) : RecyclerView.Adapter<PdfViewAdapter.PdfPageViewHolder>() {
    var enableDrawing = false
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    var drawingColor = Color.BLACK
        set(value) {
            field = value
            notifyDataSetChanged()
        }
    var drawingThickness = 5f
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    var usingPen = true
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    var usingEraser = false
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    private var doClearDraw = false
    private var doUndoDraw = false
    private var doRedoDraw = false

    fun clearDrawing(){
        doClearDraw = true
        notifyDataSetChanged()
    }

    fun undoDrawing(){
        doUndoDraw = true
        notifyDataSetChanged()
    }

    fun redoDrawing(){
        doRedoDraw = true
        notifyDataSetChanged()
    }

    fun reDrawing(){
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PdfPageViewHolder =
        PdfPageViewHolder(
            ListItemPdfPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun getItemCount(): Int = renderer.getPageCount()

    override fun onBindViewHolder(holder: PdfPageViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun onViewRecycled(holder: PdfPageViewHolder) {
        super.onViewRecycled(holder)
        holder.cancelJobs()
    }

    inner class PdfPageViewHolder(private val itemBinding: ListItemPdfPageBinding) :
        RecyclerView.ViewHolder(itemBinding.root) {

        private var currentBoundPage: Int = -1
        private var hasRealBitmap: Boolean = false
        private val fallbackHandler = Handler(Looper.getMainLooper())
        private var scope = MainScope()

        private val DEBUG_LOGS_ENABLED = true

        fun bind(position: Int) {
            cancelJobs()
            currentBoundPage = position
            hasRealBitmap = false
            scope = MainScope()

            val displayWidth = itemBinding.pageView.width.takeIf { it > 0 }
                ?: context.resources.displayMetrics.widthPixels

            itemBinding.pageView.setImageBitmap(null)
            itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility =
                if (enableLoadingForPages) View.VISIBLE else View.GONE
            // 바로 참조 (어디 서든)
            val current = TemplateManager.require()
            // template.json 에서 선언한 pages 배열에 index 는 최대가 2 (0, 1, 2) 이다.
            // 로드 하고자 하는 pdf 의 페이지는 현재의 index 범위를 넘어갈 수 있음으로 현재의 조건 필요
            // index exception 발생함 참고
            // 초기화는 PdfHostDRActivity onDestroy 에서 clear 합니다.
            if (currentBoundPage == position && current.pages.lastIndex >= position) {
                val elementRow = current.pages.getOrNull(position)
                    ?: error("pageIndex=$position out of range 0..${current.pages.lastIndex} (size=${current.pages.size})")
                Log.d("PdfViewAdapter", "$elementRow")
            }

            scope.launch {
                val cached = withContext(Dispatchers.IO) {
                    renderer.getBitmapFromCache(position)
                }

                if (cached != null && currentBoundPage == position) {
                    if (DEBUG_LOGS_ENABLED) Log.d(
                        "PdfViewAdapter",
                        "✅ Loaded page $position from cache"
                    )
                    itemBinding.pageView.setImageBitmap(cached)
                    hasRealBitmap = true
                    applyFadeInAnimation(itemBinding.pageView)
                    itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility = View.GONE

                    loadControlleresOnPage(itemBinding.overlayContainer, currentBoundPage)

                    return@launch
                }

                renderer.getPageDimensionsAsync(position) { size ->
                    if (currentBoundPage != position) return@getPageDimensionsAsync

                    TemplateManager.setPageInfo(PdfPageInfo(position, size))

                    val aspectRatio = size.width.toFloat() / size.height.toFloat()
                    val height = (displayWidth / aspectRatio).toInt()
                    itemBinding.updateLayoutParams(height)

                    renderAndApplyBitmap(position, displayWidth, height)
                }
            }

            startPersistentFallbackRender(position)

            initDrawingController()
        }

        private fun initDrawingController() {
            itemBinding.drawControllerView.isEnabled = enableDrawing
            itemBinding.drawControllerView.setColor(drawingColor)
            itemBinding.drawControllerView.setThickness(drawingThickness)

            if (doClearDraw) {
                doClearDraw=false
                itemBinding.drawControllerView.clearCanvas()
            } else if (doUndoDraw) {
                doUndoDraw = false
                itemBinding.drawControllerView.undo()
            } else if (doRedoDraw) {
                doRedoDraw = false
                itemBinding.drawControllerView.redo()
            } else if (usingPen) itemBinding.drawControllerView.usePen()
            else if(usingEraser) itemBinding.drawControllerView.useEraser()

            setDrawingControllerWithPageNo(currentBoundPage+1)
        }

        private fun setDrawingControllerWithPageNo(pageNo: Int){
            val paths = TemplateManager.getPaths(pageNo)
            val redoPaths = TemplateManager.getRedoPaths(pageNo)

            itemBinding.drawControllerView.setPathsAndRedoPaths(paths, redoPaths)
        }

        private fun renderAndApplyBitmap(page: Int, width: Int, height: Int) {
            val bitmap = CommonUtils.Companion.BitmapPool.getBitmap(width, maxOf(1, height))

            renderer.renderPage(page, bitmap) { success, pageNo, rendered ->
                scope.launch {
                    if (success && currentBoundPage == pageNo) {
                        if (DEBUG_LOGS_ENABLED) Log.d(
                            "PdfViewAdapter",
                            "✅ Render complete for page=$pageNo, width=$width, height=$height"
                        )
                        itemBinding.pageView.setImageBitmap(rendered ?: bitmap)
                        hasRealBitmap = true
                        applyFadeInAnimation(itemBinding.pageView)
                        itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility =
                            View.GONE

                        val fallbackHeight = itemBinding.pageView.height.takeIf { it > 0 }
                            ?: context.resources.displayMetrics.heightPixels

                        renderer.schedulePrefetch(
                            currentPage = pageNo,
                            width = width,
                            height = fallbackHeight,
                            direction = parentView.getScrollDirection()
                        )

                        loadControlleresOnPage(itemBinding.overlayContainer, currentBoundPage)
                    } else {
                        if (DEBUG_LOGS_ENABLED) Log.w(
                            "PdfViewAdapter",
                            "🚫 Skipping render for page $pageNo — ViewHolder now bound to $currentBoundPage"
                        )
                        CommonUtils.Companion.BitmapPool.recycleBitmap(bitmap)
                        retryRenderOnce(page, width, height)
                    }
                }
            }
        }

        private fun retryRenderOnce(page: Int, width: Int, height: Int) {
            val retryBitmap = CommonUtils.Companion.BitmapPool.getBitmap(width, height)
            renderer.renderPage(page, retryBitmap) { success, retryPageNo, rendered ->
                scope.launch {
                    if (success && retryPageNo == currentBoundPage && !hasRealBitmap) {
                        if (DEBUG_LOGS_ENABLED) Log.d(
                            "PdfViewAdapter",
                            "🔁 Retry success for page $retryPageNo"
                        )
                        itemBinding.pageView.setImageBitmap(rendered ?: retryBitmap)
                        hasRealBitmap = true
                        applyFadeInAnimation(itemBinding.pageView)
                        itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility =
                            View.GONE

                        loadControlleresOnPage(itemBinding.overlayContainer, currentBoundPage)
                    } else {
                        CommonUtils.Companion.BitmapPool.recycleBitmap(retryBitmap)
                    }
                }
            }
        }

        private fun loadControlleresOnPage(overlayContainer:FrameLayout, pageNo:Int){
            PdfPageControllerManager.loadControlleresOnPage(context, overlayContainer, pageNo)
        }

        private fun startPersistentFallbackRender(
            page: Int,
            retries: Int = 10,
            delayMs: Long = 200L
        ) {
            var attempt = 0

            lateinit var task: Runnable
            task = object : Runnable {
                override fun run() {
                    if (currentBoundPage != page || hasRealBitmap) return

                    scope.launch {
                        val cached = withContext(Dispatchers.IO) {
                            renderer.getBitmapFromCache(page)
                        }

                        if (cached != null && currentBoundPage == page) {
                            if (DEBUG_LOGS_ENABLED) Log.d(
                                "PdfViewAdapter",
                                "🕒 Fallback applied for page $page on attempt $attempt"
                            )
                            itemBinding.pageView.setImageBitmap(cached)
                            hasRealBitmap = true
                            applyFadeInAnimation(itemBinding.pageView)
                            itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility =
                                View.GONE

                            loadControlleresOnPage(itemBinding.overlayContainer, currentBoundPage)
                        } else {
                            attempt++
                            if (attempt < retries) {
                                fallbackHandler.postDelayed(task, delayMs)
                            }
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
        }

        fun cancelJobs() {
            scope.cancel()
        }

        private fun applyFadeInAnimation(view: View) {
            view.startAnimation(AlphaAnimation(0F, 1F).apply {
                interpolator = LinearInterpolator()
                duration = 300
            })
        }


    }
}