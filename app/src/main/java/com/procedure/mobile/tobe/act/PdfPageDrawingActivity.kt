package com.procedure.mobile.tobe.act

import android.app.AlertDialog
import android.content.res.Configuration
import android.graphics.*
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.appcompat.app.AppCompatActivity
import com.procedure.mobile.databinding.ActivityPdfPageDrawingBinding
import com.procedure.mobile.tobe.controller.DrawingToolbar
import android.graphics.BitmapFactory
import android.os.Build
import android.util.Log
import android.util.Size
import android.util.SizeF
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.FrameLayout.LayoutParams
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.IntrinsicSize
import com.procedure.mobile.tobe.instance.TemplateManager
import com.procedure.mobile.tobe.instance.model.PageTpl
import com.procedure.mobile.tobe.instance.model.PdfPageInfo
import com.procedure.mobile.tobe.pdfPageControllerManager.PdfPageControllerManager

class PdfPageDrawingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPdfPageDrawingBinding

    private var pdfPageBitmap: Bitmap? = null
    private var currentPage = 0

    private var clearedDrawing = false
    private var workedDrawing = false

    private var pdfPageSize: SizeF? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPdfPageDrawingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentPage = intent.getIntExtra("page_no", 0)
        val imagePath = intent.getStringExtra("image_path")

        // PDF 페이지 비트맵 설정
        if (imagePath != null && imagePath.isNotEmpty()) {
            binding.pdfPageContainer.setBitmap(imagePath)
        }else{
            finish()
        }

        val containerSize = initSizePdfPageContainer()

        initPageBaseSize()

        binding.pdfPageContainer.getOverlayContainer().isEnabled = false
        PdfPageControllerManager.loadControlleresOnPage(this, binding.pdfPageContainer.getOverlayContainer(), currentPage, containerSize)

        binding.backGroundPageContainer.setZoomEnabled(false)

        initDrawingTools()
        loadDrawPaths()
    }

    private fun initPageBaseSize() {
        val pdfPageInfo:PageTpl? = TemplateManager.getPageTpl(currentPage + 1)
        pdfPageInfo?.let {
            val baseWith: Float = pdfPageInfo.width.toFloat()
            val baseHeight: Float = pdfPageInfo.height.toFloat()
            pdfPageSize = SizeF(baseWith, baseHeight)
            binding.pdfPageContainer.getDrawingController().setBasePageSize(baseWith, baseHeight)
        }
    }

    private fun initSizePdfPageContainer(): Size {
        val bitmapSize = binding.pdfPageContainer.bitmapSize
        val display = this.applicationContext?.resources?.displayMetrics
        val deviceWidth = display?.widthPixels
        val deviceHeight = display?.heightPixels

        var containerWidth = 0f
        var containerHeight = 0f

        if (deviceWidth != null && deviceHeight != null && bitmapSize != null) {
            Log.d("TAG","bitmapSize: ${binding.pdfPageContainer.bitmapSize}, activityRoot: ${deviceWidth}, ${deviceHeight} ")

            if(deviceWidth <= Math.max(1, deviceHeight)){
                containerWidth = deviceWidth.toFloat()
                containerHeight = deviceWidth.toFloat() *(bitmapSize.second.toFloat()/bitmapSize.first.toFloat())
            } else {
                containerHeight = deviceHeight.toFloat()
                containerWidth = containerHeight *(bitmapSize.first.toFloat()/bitmapSize.second.toFloat())
            }

            val layoutParams = binding.pdfPageContainer.layoutParams as FrameLayout.LayoutParams
            layoutParams.width = containerWidth.toInt()
            layoutParams.height = containerHeight.toInt()
            layoutParams.gravity = Gravity.CENTER
            binding.pdfPageContainer.layoutParams = layoutParams


        }

        return Size(containerWidth.toInt(), containerHeight.toInt())
    }

    /** 드로잉 툴 초기화 */
    private fun initDrawingTools() {
        binding.drawingToolbar.onThicknessChanged = { thickness ->
            val outThickness = when (thickness) {
                DrawingToolbar.THICKNESS.T1 -> 5f
                DrawingToolbar.THICKNESS.T2 -> 10f
                DrawingToolbar.THICKNESS.T3 -> 20f
                DrawingToolbar.THICKNESS.T4 -> 40f
                DrawingToolbar.THICKNESS.T5 -> 80f
                else -> 5f
            }
            binding.pdfPageContainer.getDrawingController().setThickness(outThickness)
        }

        binding.drawingToolbar.onColorChanged = { color ->
            val icolor = when (color) {
                DrawingToolbar.COLOR.BLACK -> Color.BLACK
                DrawingToolbar.COLOR.GRAY -> Color.GRAY
                DrawingToolbar.COLOR.BLUE -> Color.BLUE
                DrawingToolbar.COLOR.RED -> Color.RED
                DrawingToolbar.COLOR.GREEN -> Color.GREEN
                DrawingToolbar.COLOR.YELLOW -> Color.YELLOW
                else -> Color.BLACK
            }
            binding.pdfPageContainer.getDrawingController().setColor(icolor)
        }

        binding.drawingToolbar.onPenSelected = {
            binding.pdfPageContainer.getDrawingController().usePen()
        }

        binding.drawingToolbar.onEraserSelected = {
            binding.pdfPageContainer.getDrawingController().useEraser()
        }

        binding.drawingToolbar.onClearClicked = {
            AlertDialog.Builder(this)
                .setTitle("알림")
                .setMessage("현재 페이지의 전체 드로잉을 지우겠습니까?")
                .setPositiveButton("확인") { _, _ ->
                    if(binding.pdfPageContainer.getDrawingController().clearCanvas()) {
                        clearedDrawing = true
                        workedDrawing = true
                    }
                }
                .setNegativeButton("취소", null)
                .show()
        }

        binding.drawingToolbar.onRedoClicked = {
            if(binding.pdfPageContainer.getDrawingController().redo()) workedDrawing = true
        }

        binding.drawingToolbar.onUndoClicked = {
            if(binding.pdfPageContainer.getDrawingController().undo()) workedDrawing = true
        }

        binding.drawingToolbar.onChangeMode = { enabled ->
            binding.pdfPageContainer.getDrawingController().isEnabled = enabled
            binding.backGroundPageContainer.setZoomEnabled(!enabled)
        }

        binding.drawingToolbar.onCloseClicked = {
            if (binding.pdfPageContainer.getDrawingController().doEditing)
                workedDrawing = true

            if (workedDrawing) {
                PdfPageControllerManager.sendDrawingEvent(currentPage, jsonFromDrawingPath())
            }

            finish()
        }
    }


    private fun jsonFromDrawingPath():String {
        val paths = binding.pdfPageContainer.getDrawingController().getPaths()
        val redoPaths = binding.pdfPageContainer.getDrawingController().getRedoPaths()
        return TemplateManager.jsonStringFromPathsAndRedos(paths, redoPaths, clearedDrawing)
    }

    override fun onDestroy() {
        super.onDestroy()
        val saved = saveDrawPaths()
        if (saved){
            TemplateManager.templateChangedEvent.postValue(Unit)
        }
    }

    private fun loadDrawPaths() {
        val paths = TemplateManager.getPaths(currentPage+1)
        val redoPaths = TemplateManager.getRedoPaths(currentPage+1)

        binding.pdfPageContainer.getDrawingController().setPathsAndRedoPaths(paths, redoPaths)
    }

    private fun saveDrawPaths() : Boolean{
        if (!binding.pdfPageContainer.getDrawingController().doEditing) return false

        val paths = binding.pdfPageContainer.getDrawingController().getPaths()
        val redoPaths = binding.pdfPageContainer.getDrawingController().getRedoPaths()

        TemplateManager.setPagePath(currentPage+1, paths)
        TemplateManager.setPageRedoPath(currentPage+1, redoPaths)

        return true
    }


    @RequiresApi(Build.VERSION_CODES.R)
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        recalculatePageSizes()
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun recalculatePageSizes(){
        if (pdfPageSize == null) return

        val windowMetrics = windowManager.currentWindowMetrics
        val bounds = windowMetrics.bounds
        val width = bounds.width()
        val height = bounds.height()

        Log.d("TAG", "PdfPageDrawingActivity onConfigurationChanged width=${width}, height=${height}")
        if (width <= height) {
            val newWidth = width
            val newHeight = (width.toFloat() * pdfPageSize!!.height / pdfPageSize!!.width).toInt()
            binding.pdfPageContainer.setViewSize(newWidth, newHeight)
        }else {
            val newHeight = height
            val newWidth = (height.toFloat()*pdfPageSize!!.width/pdfPageSize!!.height).toInt()
            binding.pdfPageContainer.setViewSize(newWidth, newHeight)
        }
    }
}
