package com.procedure.mobile.tobe.pdfPageControllerManager

import android.content.Context
import android.graphics.Bitmap
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.procedure.mobile.R

class SignatureBox @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private var tvHint: TextView
    private var imageView: ImageView
    private var imageUrl: String? = null

    // 이미지 등록 이벤트
    var onSignatureSaved: ((Bitmap) -> Unit)? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.view_signature_box, this, true)
        imageView = findViewById(R.id.signature_image)
        tvHint = findViewById(R.id.tvHint)
        this.setOnClickListener { openSignatureDialog() }
    }

    fun setImage(url: String?) {
        imageUrl = url
        if (url != null) {
            // Glide 또는 Coil로 이미지 로드
            Glide.with(context).load(url).into(imageView)
            tvHint.visibility = GONE
        } else {
            tvHint.visibility = VISIBLE
            imageView.setImageResource(R.drawable.ic_placeholder) // 기본 빈 박스 이미지
        }
    }

    private fun openSignatureDialog() {
        val dialog = SignatureDialog { bitmap ->
            if (bitmap == null) {
                tvHint.visibility = VISIBLE
                imageView.setImageResource(R.drawable.ic_placeholder)
                return@SignatureDialog
            }
            tvHint.visibility = GONE
            imageView.setImageBitmap(bitmap)
            onSignatureSaved?.invoke(bitmap)
        }
        dialog.show((context as AppCompatActivity).supportFragmentManager, "signatureDialog")
    }
}
