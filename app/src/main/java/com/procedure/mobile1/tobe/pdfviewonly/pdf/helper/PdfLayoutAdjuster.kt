package com.procedure.mobile1.tobe.pdfviewonly.pdf.helper

import android.view.View
import com.procedure.mobile1.databinding.ActivityTestMainBinding
import android.content.res.Resources
import android.util.Log
import com.procedure.mobile1.tobe.pdfviewonly.layout.main.PdfLayoutBindable
import com.procedure.mobile1.tobe.pdfviewonly.util.DisplayUtil.getScreenHeightPx

object PdfLayoutAdjuster {

    private val TAG: String = "PdfLayoutAdjuster"

    /**
     * PDF 및 상단/하단 컨트롤 높이 비율 조정 (고정 수동 으로 사용 할때)
     * @param binding MainLayoutBinding 또는 필요한 View 참조
     * @param pdfRatio 화면 비율 중 PDFView 차지할 비율 (0.0 ~ 1.0)
     */
    fun adjustMainLayoutForManual(binding: ActivityTestMainBinding, pdfRatio: Float = 0.9f) {
        val topLayout: View = binding.top
        val controlBar: View = binding.controlButtonBar
        val pdfView: View = binding.pdfview

        val screenHeightPx = getScreenHeightPx()
        val pdfHeight = (screenHeightPx * pdfRatio).toInt()
        val controlHeight = screenHeightPx - pdfHeight

        Log.d(TAG, "screen: $screenHeightPx, pdf: $pdfHeight, control: $controlHeight")
        topLayout.layoutParams = topLayout.layoutParams.apply { height = pdfHeight }
        pdfView.layoutParams = pdfView.layoutParams.apply { height = pdfHeight }
        controlBar.layoutParams = controlBar.layoutParams.apply { height = controlHeight }
    }

    /**
     * ViewModel 연동 하여 LiveData 와 연동이 되어 특정 UI 이벤트 상에서 이벤트 발생시
     * 자동 반영 적용
     * @param PdfLayoutBindable 재활용을 위해서 인터페이스 선언
     * @param pdfRatio
     */
    fun adjustMainLayoutForObserver(binding: PdfLayoutBindable, pdfRatio: Float){
        val screenHeight = Resources.getSystem().displayMetrics.heightPixels
        val pdfHeight = (screenHeight * pdfRatio).toInt()
        val controlHeight = screenHeight - pdfHeight

        binding.topView.layoutParams.height = pdfHeight
        binding.pdfView.layoutParams.height = pdfHeight
        binding.controlBar.layoutParams.height = controlHeight

        binding.topView.requestLayout()
        binding.pdfView.requestLayout()
        binding.controlBar.requestLayout()
    }
}