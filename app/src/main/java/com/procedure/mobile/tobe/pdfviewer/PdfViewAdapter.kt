package com.procedure.mobile.tobe.pdfviewer

import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import androidx.recyclerview.widget.RecyclerView
import com.procedure.mobile.databinding.ListItemPdfPageBinding
import com.procedure.mobile.tobe.instance.TemplateManager
import com.procedure.mobile.tobe.instance.model.PageTpl
import com.procedure.mobile.tobe.instance.model.PdfPageInfo
import com.procedure.mobile.tobe.pdfPageControllerManager.PdfPageControllerManager
import com.procedure.mobile.tobe.pdfviewer.util.CommonUtils
import kotlinx.coroutines.*

internal class PdfViewAdapter(
    private val context: Context,
    private val renderer: PdfRendererCore,
    private val parentView: PdfRendererView,
    private val pageSpacing: Rect,
    private val enableLoadingForPages: Boolean
) : RecyclerView.Adapter<PdfViewAdapter.PdfPageViewHolder>() {

    var enableDrawing = false
        set(value) { field = value; notifyDataSetChanged() }

    var drawingColor = Color.BLACK
        set(value) { field = value; notifyDataSetChanged() }

    var drawingThickness = 5f
        set(value) { field = value; notifyDataSetChanged() }

    var usingPen = true
        set(value) { field = value; notifyDataSetChanged() }

    var usingEraser = false
        set(value) { field = value; notifyDataSetChanged() }

    private var doClearDraw = false
    private var doUndoDraw = false
    private var doRedoDraw = false

    fun clearDrawing() { doClearDraw = true; notifyDataSetChanged() }
    fun undoDrawing() { doUndoDraw = true; notifyDataSetChanged() }
    fun redoDrawing() { doRedoDraw = true; notifyDataSetChanged() }
    fun reDrawing() { notifyDataSetChanged() }

    //override fun getItemCount(): Int = renderer.getPageCount() //기존 pdf페이지로 페이지 설정
    override fun getItemCount(): Int = if(TemplateManager.isInitialized) TemplateManager.getPageCount() else renderer.getPageCount() //템플릿 json 페이지로 페이지 설정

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

    inner class PdfPageViewHolder(private val itemBinding: ListItemPdfPageBinding) :
        RecyclerView.ViewHolder(itemBinding.root) {

        private var currentBoundPage = -1
        private var hasRealBitmap = false
        private val fallbackHandler = Handler(Looper.getMainLooper())
        private var scope = MainScope()
        private val DEBUG_LOGS_ENABLED = true

        fun bind(position: Int) {
            cancelJobs()
            hasRealBitmap = false
            scope = MainScope()

            itemBinding.pageView.setImageBitmap(null)
            itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility =
                if (enableLoadingForPages) View.VISIBLE else View.GONE

            val pageTpl = TemplateManager.getPageTpl(position+1)

            if(pageTpl!=null && pageTpl.pdfPageNo > 0){
                currentBoundPage = pageTpl.pdfPageNo-1
                if (pageTpl.pdfPageNo > 0) {
                    loadPage(pageTpl.pdfPageNo - 1)
                }
                //loadControllersOnPage(itemBinding.overlayContainer, position)
            }else{
                currentBoundPage = position
                loadPage(position)
            }


            initDrawingController()
        }

        private fun loadPage(position: Int) {
            scope.launch {
                val cached = withContext(Dispatchers.IO) { renderer.getBitmapFromCache(position) }

                renderer.getPageDimensionsAsync(position) { size ->
                    if (currentBoundPage != position) return@getPageDimensionsAsync

                    TemplateManager.setPageInfo(PdfPageInfo(position, size))
                    loadControllersOnPage(itemBinding.overlayContainer, position)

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
                            renderAndApplyBitmap(position, actualWidth, height)
                        }

                        Log.d("PdfViewAdapter", "page=$position size=$size → width=$actualWidth, height=$height (recalculated)")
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

        private fun initDrawingController() {
            itemBinding.drawControllerView.isEnabled = enableDrawing
            itemBinding.drawControllerView.setColor(drawingColor)
            itemBinding.drawControllerView.setThickness(drawingThickness)
            itemBinding.drawControllerView.matrix = itemBinding.pageView.matrix

            when {
                doClearDraw -> { doClearDraw=false; itemBinding.drawControllerView.clearCanvas() }
                doUndoDraw  -> { doUndoDraw=false; itemBinding.drawControllerView.undo() }
                doRedoDraw  -> { doRedoDraw=false; itemBinding.drawControllerView.redo() }
                usingPen    -> itemBinding.drawControllerView.usePen()
                usingEraser -> itemBinding.drawControllerView.useEraser()
            }

            setDrawingControllerWithPageNo(currentBoundPage + 1)
        }

        private fun setDrawingControllerWithPageNo(pageNo: Int) {
            val paths = TemplateManager.getPaths(pageNo)
            val redoPaths = TemplateManager.getRedoPaths(pageNo)
            itemBinding.drawControllerView.setPathsAndRedoPaths(paths, redoPaths)
            val pdfPageInfo:PageTpl? = TemplateManager.getPageTpl(pageNo)
            pdfPageInfo?.let{
                itemBinding.drawControllerView.setBasePageSize(pdfPageInfo.width.toFloat(), pdfPageInfo.height.toFloat())
            }
        }

        private fun renderAndApplyBitmap(page: Int, width: Int, height: Int) {
            val bitmap = CommonUtils.Companion.BitmapPool.getBitmap(width, maxOf(1, height))
            renderer.renderPage(page, bitmap) { success, pageNo, rendered ->
                scope.launch {
                    if (success && currentBoundPage == pageNo) {
                        itemBinding.pageView.setImageBitmap(rendered ?: bitmap)
                        hasRealBitmap = true
                        applyFadeInAnimation(itemBinding.pageView)
                        itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility = View.GONE

                        renderer.schedulePrefetch(
                            currentPage = pageNo,
                            width = width,
                            height = height,
                            direction = parentView.getScrollDirection()
                        )

                        //loadControllersOnPage(itemBinding.overlayContainer, currentBoundPage)
                    } else {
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
                        itemBinding.pageView.setImageBitmap(rendered ?: retryBitmap)
                        hasRealBitmap = true
                        applyFadeInAnimation(itemBinding.pageView)
                        itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility = View.GONE
                        //loadControllersOnPage(itemBinding.overlayContainer, currentBoundPage)
                    } else {
                        CommonUtils.Companion.BitmapPool.recycleBitmap(retryBitmap)
                    }
                }
            }
        }

        private fun loadControllersOnPage(overlayContainer: FrameLayout, pageNo: Int) {
            PdfPageControllerManager.loadControlleresOnPage(context, overlayContainer, pageNo)
        }

        private fun startPersistentFallbackRender(page: Int, retries: Int = 10, delayMs: Long = 200L) {
            var attempt = 0
            lateinit var task: Runnable
            task = object : Runnable {
                override fun run() {
                    if (currentBoundPage != page || hasRealBitmap) return
                    scope.launch {
                        val cached = withContext(Dispatchers.IO) { renderer.getBitmapFromCache(page) }
                        if (cached != null && currentBoundPage == page) {
                            itemBinding.pageView.setImageBitmap(cached)
                            hasRealBitmap = true
                            applyFadeInAnimation(itemBinding.pageView)
                            itemBinding.pageLoadingLayout.pdfViewPageLoadingProgress.visibility = View.GONE
                            //loadControllersOnPage(itemBinding.overlayContainer, currentBoundPage)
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

        fun cancelJobs() = scope.cancel()

        private fun applyFadeInAnimation(view: View) {
            view.startAnimation(AlphaAnimation(0F, 1F).apply {
                interpolator = LinearInterpolator()
                duration = 300
            })
        }
    }
}
