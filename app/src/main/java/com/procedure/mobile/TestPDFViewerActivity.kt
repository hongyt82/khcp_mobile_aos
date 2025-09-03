package com.procedure.mobile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.procedure.mobile.databinding.ActivityTestMainBinding

/**
 * PDF (AndroidPDFViewer) 관련 사항 기본 테스트 클래스
 */
class TestPDFViewerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTestMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTestMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}