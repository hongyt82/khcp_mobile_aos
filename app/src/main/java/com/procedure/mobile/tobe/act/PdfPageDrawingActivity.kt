package com.procedure.mobile.tobe.act

import android.app.AlertDialog
import android.graphics.*
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.appcompat.app.AppCompatActivity
import com.procedure.mobile.databinding.ActivityPdfPageDrawingBinding
import com.procedure.mobile.tobe.controller.DrawingToolbar
import android.graphics.BitmapFactory
import android.util.Log
import android.widget.FrameLayout
import androidx.compose.foundation.layout.IntrinsicSize
import com.procedure.mobile.tobe.instance.TemplateManager
import com.procedure.mobile.tobe.pdfPageControllerManager.PdfPageControllerManager

class PdfPageDrawingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPdfPageDrawingBinding

    private lateinit var scaleGestureDetector: ScaleGestureDetector
    private lateinit var gestureDetector: GestureDetector

    private var scaleFactor = 1.0f
    private var translateX = 0f
    private var translateY = 0f

    private var pdfPageBitmap: Bitmap? = null
    private var currentPage = 0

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

        initSizePdfPageContainer()

        binding.pdfPageContainer.getOverlayContainer().isEnabled = false
        PdfPageControllerManager.loadControlleresOnPage(this, binding.pdfPageContainer.getOverlayContainer(), currentPage)

        // 제스처 초기화 (Container 전체)
        scaleGestureDetector = ScaleGestureDetector(this, ScaleListener())
        gestureDetector = GestureDetector(this, GestureListener())

        binding.pdfPageContainer.setOnTouchListener { _, event ->
            scaleGestureDetector.onTouchEvent(event)
            gestureDetector.onTouchEvent(event)
            if (event.action == MotionEvent.ACTION_UP || event.action == MotionEvent.ACTION_CANCEL) {
                adjustTranslationBounds()
            }
            true
        }

        initDrawingTools()
        loadDrawPaths()
    }

    private fun initSizePdfPageContainer() {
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
            binding.pdfPageContainer.layoutParams = layoutParams
        }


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
                    binding.pdfPageContainer.getDrawingController().clearCanvas()
                }
                .setNegativeButton("취소", null)
                .show()
        }

        binding.drawingToolbar.onRedoClicked = {
            binding.pdfPageContainer.getDrawingController().redo()
        }

        binding.drawingToolbar.onUndoClicked = {
            binding.pdfPageContainer.getDrawingController().undo()
        }

        binding.drawingToolbar.onChangeMode = { enabled ->
            binding.pdfPageContainer.getDrawingController().isEnabled = enabled
        }

        binding.drawingToolbar.onCloseClicked = {
            finish()
        }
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

        val paths = binding.pdfPageContainer.getDrawingController().paths
        val redoPaths = binding.pdfPageContainer.getDrawingController().redoPaths

        TemplateManager.setPagePath(currentPage+1, paths)
        TemplateManager.setPageRedoPath(currentPage+1, redoPaths)

        return true
    }

    /** 핀치 줌 */
    private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val prevScale = scaleFactor
            scaleFactor *= detector.scaleFactor
            scaleFactor = scaleFactor.coerceIn(1.0f, 3.0f)

            val focusX = detector.focusX
            val focusY = detector.focusY

            // 줌 중심 기준 translation 재계산
            translateX = (translateX - focusX) * (scaleFactor / prevScale) + focusX
            translateY = (translateY - focusY) * (scaleFactor / prevScale) + focusY

            applyMatrix()
            return true
        }
    }

    /** 드래그 */
    private inner class GestureListener : GestureDetector.SimpleOnGestureListener() {
        override fun onScroll(e1: MotionEvent?, e2: MotionEvent, dx: Float, dy: Float): Boolean {
            translateX -= dx
            translateY -= dy
            applyMatrix()
            return true
        }
    }

    /** 이미지 + 드로잉 매트릭스 적용 */
    private fun applyMatrix() {
        val matrix = Matrix()
        matrix.postScale(scaleFactor, scaleFactor)
        matrix.postTranslate(translateX, translateY)

        // PdfPageContainer 내부에서 pageView, DrawingControllerView, overlayView 모두 갱신
        binding.pdfPageContainer.setMatrix(matrix)
    }

    /** 이동 경계 보정 */
    private fun adjustTranslationBounds(matrix: Matrix? = null) {
        val drawable = binding.pdfPageContainer.getPageView().drawable ?: return
        val imageWidth = drawable.intrinsicWidth * scaleFactor
        val imageHeight = drawable.intrinsicHeight * scaleFactor

        val viewWidth = binding.pdfPageContainer.width.toFloat()
        val viewHeight = binding.pdfPageContainer.height.toFloat()

        val minTransX = if (imageWidth > viewWidth) viewWidth - imageWidth else (viewWidth - imageWidth) / 2
        val minTransY = if (imageHeight > viewHeight) viewHeight - imageHeight else (viewHeight - imageHeight) / 2
        val maxTransX = if (imageWidth > viewWidth) 0f else (viewWidth - imageWidth) / 2
        val maxTransY = if (imageHeight > viewHeight) 0f else (viewHeight - imageHeight) / 2

        translateX = translateX.coerceIn(minTransX, maxTransX)
        translateY = translateY.coerceIn(minTransY, maxTransY)
    }
}
