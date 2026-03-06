package com.daon.pdf_frame.common

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.util.AttributeSet
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.MutableLiveData
import com.daon.pdf_frame.R
import com.daon.pdf_frame.interface_class.OverlayControl
import androidx.core.view.isVisible

class DO_EditableCameraBox @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : DO_EditableContainerView(context, attrs), OverlayControl {
    override lateinit var controlId: String
    override var isReadOnly: Boolean = false


    var listenerRequestCameraOpen: ((DO_EditableCameraBox)-> Unit)? = null
    var listenerRequestGalleryOpen: ((DO_EditableCameraBox)-> Unit)? = null

    override fun getValue(): String {
        TODO("Not yet implemented")
    }

    override fun setValue(value: String) {
        TODO("Not yet implemented")
    }

    override fun reset() {
        TODO("Not yet implemented")
    }

    private val imageView = ImageView(context).apply {
        scaleType = ImageView.ScaleType.FIT_CENTER
        layoutParams = LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        )
        setBackgroundColor(Color.LTGRAY)

        setOnClickListener {
            if (editMode || this.drawable == null) return@setOnClickListener
            if (cameraButton.isVisible) {
                cameraButton.visibility = GONE
            }else{
                cameraButton.visibility = VISIBLE
            }
        }
    }

    private val cameraButton = ImageButton(context).apply {
        setImageResource(android.R.drawable.ic_menu_camera)
        background = null
        layoutParams = LayoutParams(80.dp, 80.dp, Gravity.CENTER)
        visibility = VISIBLE

        setOnClickListener {
            onClickedCameraButton()
        }
    }

    /** ⭐ 가장 중요: 편집 UI를 그릴 오버레이 뷰 (ImageView 위로 올라감) */
    private val overlayView = EditorOverlayView(context)

    init {
        addView(imageView)
        addView(cameraButton)
        addView(overlayView)   // ⭐ 항상 제일 위 레이어
    }

    private fun onClickedCameraButton(){
        AlertDialog.Builder(context)
            .setTitle("이미지 선택")
            .setItems(arrayOf("촬영", "앨범")) { _, which ->
                when (which) {
                    0 -> {
                        listenerRequestCameraOpen?.invoke(this@DO_EditableCameraBox)
                    }
                    1 -> {
                        listenerRequestGalleryOpen?.invoke(this@DO_EditableCameraBox)
                    }
                }
            }
            .setNegativeButton("취소", null)
            .show()
    }


    /** 촬영된 사진을 박스에 표시 */
    fun setImage(bitmap: Bitmap) {
        imageView.setImageBitmap(bitmap)
        cameraButton.visibility = GONE
        invalidate()
    }

    /** 혹은 Uri도 지원할 수 있음 */
    fun setImage(uri: Uri) {
        imageView.setImageURI(uri)
        cameraButton.visibility = GONE
        invalidate()
    }

    fun setFilePath(path:String) {
        val rawBitmap = BitmapFactory.decodeFile(path)
        val fixedBitmap = fixBitmapOrientation(path, rawBitmap)
        imageView.setImageBitmap(fixedBitmap)
        cameraButton.visibility = GONE
        invalidate()
    }

    override var editMode: Boolean
        get() = super.editMode
        set(value) {
            super.editMode = value
            overlayView.visible = value
            overlayView.invalidate()
        }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        // 편집모드는 DO_EditableContainerView가 처리
        return super.onTouchEvent(event)
    }

    /** ⭐ 내부 클래스: 편집 UI 전용 View (가장 위) */
    inner class EditorOverlayView(context: Context) : View(context) {

        var visible = true

        private val borderPaint = Paint().apply {
            color = Color.BLUE
            strokeWidth = 4f.dp
            style = Paint.Style.STROKE
            isAntiAlias = true
        }

        private val deletePaint = Paint().apply {
            color = Color.RED
            isAntiAlias = true
        }

        private val xPaint = Paint().apply {
            color = Color.WHITE
            strokeWidth = 6f.dp
            isAntiAlias = true
        }

        private val resizeBitmap =
            BitmapFactory.decodeResource(resources, R.drawable.ic_expand)

        override fun onDraw(canvas: Canvas) {
            if (!visible) return

            val w = width.toFloat()
            val h = height.toFloat()

            // 테두리
            canvas.drawRect(0f, 0f, w, h, borderPaint)

            // 삭제버튼
            val size = 48.dp
            canvas.drawCircle(size/2f, size/2f, size/2f, deletePaint)
            canvas.drawLine(10f.dp, 10f.dp, size - 10f.dp, size - 10f.dp, xPaint)
            canvas.drawLine(10f.dp, size - 10f.dp, size - 10f.dp, 10f.dp, xPaint)

            // 리사이즈 핸들
            val handle = 40.dp
            canvas.drawBitmap(
                resizeBitmap,
                null,
                RectF(w - handle, h - handle, w, h),
                null
            )
        }
    }

    fun fixBitmapOrientation(path: String, bitmap: Bitmap): Bitmap {
        val exif = ExifInterface(path)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        val matrix = Matrix()

        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            else -> return bitmap
        }

        return Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true
        )
    }

    private val Int.dp get() = (this * resources.displayMetrics.density).toInt()
    private val Float.dp get() = (this * resources.displayMetrics.density)
}