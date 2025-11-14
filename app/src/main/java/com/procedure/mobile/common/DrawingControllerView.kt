package com.procedure.mobile.common

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelStoreOwner
import com.procedure.mobile.data.DRAW_MODE
import com.procedure.mobile.data.DrawingSettings
import com.procedure.mobile.data.PathData

class DrawingControllerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private var drawingMode = DRAW_MODE.pen
    private var baseThickness = 5f
    private var currentPath = Path()
    private var currentPaint = Paint()
    private val originPaths = mutableListOf<Pair<Path, Paint>>()
    private val paths = mutableListOf<Pair<Path, Paint>>()
    private var basePageWidth:Float = 0f  //공통 기준 크기
    private var basePageHeight:Float = 0f //공통 기준 크기

    private var transformMatrix: Matrix? = null // 외부 Matrix 적용용
    private var pageNo:Int = 0

    private lateinit var drawingSettings: DrawingSettings
    val eventChangePaths:MutableLiveData<Pair<Int, List<Pair<Path, Paint>>>> = MutableLiveData()

    var doEditing:Boolean = false
        private set(value) {
            field = value
        }

    init {
        setupPaint()
        setLayerType(LAYER_TYPE_HARDWARE, null)
    }

    fun bindViewModel(owner: ViewModelStoreOwner, lifecycleOwner: LifecycleOwner, inDrawingSettings: DrawingSettings, pageNo:Int) {
        this.pageNo = pageNo
        drawingSettings = inDrawingSettings
        drawingSettings.enableDrawing.observe(lifecycleOwner) { enable ->
            isEnabled = enable
        }
        drawingSettings.drawingMode.observe(lifecycleOwner) { drawingMode ->
            setDrawingMode(drawingMode)
            setThickness(drawingSettings.thickness.value!!)
            setColor(drawingSettings.color.value!!)
        }
        drawingSettings.thickness.observe(lifecycleOwner) { thickness ->
            setThickness(thickness)
        }
        drawingSettings.color.observe(lifecycleOwner) { color ->
            setColor(color)
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        paths.clear()
        paths.addAll(originPaths.toView())
        invalidate()
    }

    fun setBasePageSize(width:Float, height:Float){
        basePageWidth = width
        basePageHeight = height

        Log.d("size", "setBasePageSize width:${width} height:${height}")
    }

    private fun setupPaint() {
        currentPaint = Paint().apply {
            color = Color.BLACK
            strokeWidth = baseThickness
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }
    }

    private fun setColor(color: Int) {
        if (drawingMode == DRAW_MODE.pen)
            currentPaint.color = (color and 0x00FFFFFF) or 0xFF000000.toInt()
        else if (drawingMode == DRAW_MODE.highlighter){
            currentPaint.color = (color and 0x00FFFFFF) or 0x66000000.toInt()
        }

        currentPaint.xfermode = null
    }

    private fun setThickness(thickness: Float) {
        baseThickness = thickness
        if (drawingMode == DRAW_MODE.pen)
            currentPaint.strokeWidth = thickness
        else if (drawingMode == DRAW_MODE.highlighter)
            currentPaint.strokeWidth = (thickness+6)*5
    }

    private fun setDrawingMode(mode: DRAW_MODE) {
        drawingMode = mode
    }

    fun clearCanvas():Boolean {
        if (paths.isNotEmpty()) {
            doEditing = true
            originPaths.clear()
            paths.clear()
            invalidate()
            Log.d("tset", "DrawingControllerView clearCanvas pageNo:${pageNo}")
            return true
        }
        return false
    }

    fun setPaths(inpaths: List<Pair<Path, Paint>>?){
        originPaths.clear()
        paths.clear()
        if (inpaths!=null) {
            originPaths.addAll(inpaths)
            paths.addAll(inpaths.toView())
            invalidate()
        }
    }

    fun getPaths():List<Pair<Path, Paint>>{
        return paths.toModel()
    }

    private fun List<Pair<Path, Paint>>.toView():List<Pair<Path, Paint>>{
        val currentWidth = this@DrawingControllerView.width
        val currentHeight = this@DrawingControllerView.height

        if (currentWidth == 0 || currentHeight == 0) return emptyList()

        // 비율 계산
        val scaleX = currentWidth / basePageWidth
        val scaleY = currentHeight / basePageHeight
        val avgScale = (scaleX + scaleY) / 2f   // 선 두께용 평균 비율

        // 변환된 리스트 생성
        return this.map { (path, paint) ->
            val newPath = Path(path) // 원본 Path 복사
            val matrix = Matrix().apply {
                setScale(scaleX, scaleY)
            }
            newPath.transform(matrix)

            // Paint 복제 및 선 두께 스케일링
            val newPaint = Paint(paint).apply {
                strokeWidth = paint.strokeWidth * avgScale
            }

            newPath to newPaint
        }
    }

    private fun List<Pair<Path, Paint>>.toModel():List<Pair<Path, Paint>>{
        val currentWidth = this@DrawingControllerView.width
        val currentHeight = this@DrawingControllerView.height

        if (currentWidth == 0 || currentHeight == 0) return emptyList()

        val scaleX = basePageWidth / currentWidth
        val scaleY = basePageHeight / currentHeight
        val avgScale = (scaleX + scaleY) / 2f   // strokeWidth용 평균 스케일

        return this.map { (path, paint) ->
            val newPath = Path(path)
            val matrix = Matrix().apply {
                setScale(scaleX, scaleY)
            }
            newPath.transform(matrix)

            val newPaint = Paint(paint).apply {
                strokeWidth = paint.strokeWidth * avgScale
            }

            newPath to newPaint
        }
    }

    /** 외부에서 Matrix 적용 */
    fun setMatrix(matrix: Matrix) {
        transformMatrix = Matrix(matrix)
        invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false

        val invMatrix = Matrix()
        transformMatrix?.invert(invMatrix)
        val touchPoint = floatArrayOf(event.x, event.y)
        invMatrix.mapPoints(touchPoint)

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                doEditing = true
                if (drawingMode != DRAW_MODE.eraser) {
                    currentPath = Path().apply { moveTo(touchPoint[0], touchPoint[1]) }
                    paths.add(Pair(currentPath, Paint(currentPaint)))
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (drawingMode != DRAW_MODE.eraser) {
                    currentPath.lineTo(touchPoint[0], touchPoint[1])
                } else {
                    erasingDrawLines(touchPoint[0], touchPoint[1])
                }
            }
            MotionEvent.ACTION_UP -> {
                if (doEditing) {
                    originPaths.clear()
                    originPaths.addAll(getPaths())
                    eventChangePaths.postValue(Pair(pageNo, getPaths()))
                    Log.d("test", "DrawingControllerView onTouchEvent ACTION_UP pageNo:${pageNo},paths:${getPaths().toPathDataList()}")
                }
                doEditing = false
            }
        }
        invalidate()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        transformMatrix?.let { canvas.concat(it) }
        paths.forEach { (path, paint) ->
            canvas.drawPath(path, paint)
        }
    }

    fun erasingDrawLines(x: Float, y: Float) {
        val eraseRadius = baseThickness * 2

        // 처음 맞닿은 Path만 삭제하고 종료
        val iterator = paths.iterator()
        while (iterator.hasNext()) {
            val (path, paint) = iterator.next()
            val measure = PathMeasure(path, false)
            val coords = FloatArray(2)
            var distance = 0f
            val step = 5f

            while (distance < measure.length) {
                measure.getPosTan(distance, coords, null)
                val dx = coords[0] - x
                val dy = coords[1] - y
                val dist = Math.hypot(dx.toDouble(), dy.toDouble())
                if (dist <= eraseRadius) {
                    iterator.remove()  // 해당 Path만 삭제
                    doEditing = true
                    invalidate()
                    return  // 첫 번째 매칭된 Path만 지우고 종료
                }
                distance += step
            }
        }
    }

    private fun Pair<Path, Paint>.toPathData(): PathData {
        val path = this.first
        val paint = this.second

        val points = mutableListOf<PointF>()
        val pm = PathMeasure(path, false)

        val coords = FloatArray(2)
        val step = 5f // 점 간격 조절 (작을수록 정밀)

        var distance = 0f
        while (distance < pm.length) {
            pm.getPosTan(distance, coords, null)
            points.add(PointF(coords[0], coords[1]))
            distance += step
        }

        val isEraser = paint.xfermode != null

        return PathData(
            points = points,
            color = paint.color,
            strokeWidth = paint.strokeWidth,
            isEraser = isEraser
        )
    }

    private fun List<Pair<Path, Paint>>.toPathDataList(): List<PathData> =
        this.map { it.toPathData() }

    private fun List<PathData>.toPathPaintList(): List<Pair<Path, Paint>> =
        this.map { it.toPair() }

    private fun PathData.toPair(): Pair<Path, Paint> {
        val path = Path().apply {
            if (points.isNotEmpty()) {
                moveTo(points[0].x, points[0].y)
                for (i in 1 until points.size) {
                    lineTo(points[i].x, points[i].y)
                }
            }
        }

        val paint = Paint().apply {
            color = this@toPair.color
            strokeWidth = this@toPair.strokeWidth
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
            if (this@toPair.isEraser) {
                //Paint.setXfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
            }
        }

        return Pair(path, paint)
    }
}
