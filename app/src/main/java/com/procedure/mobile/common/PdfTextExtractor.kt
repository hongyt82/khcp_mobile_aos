package com.procedure.mobile.common

import android.content.Context
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper

class PdfTextExtractor(private val context: Context) {

    // PDF 전체 텍스트 추출
    fun extractTextFromAsset(assetFileName: String): String {
        val asset = context.assets.open(assetFileName)
        val document = PDDocument.load(asset)
        val text = PDFTextStripper().getText(document)
        document.close()
        return text
    }

    // 페이지별 텍스트 추출
    fun extractTextByPage(assetFileName: String): Map<Int, String> {
        val asset = context.assets.open(assetFileName)
        val document = PDDocument.load(asset)
        val stripper = PDFTextStripper()
        val pageTextMap = mutableMapOf<Int, String>()

        for (page in 1..document.numberOfPages) {
            stripper.startPage = page
            stripper.endPage = page
            val pageText = stripper.getText(document)
            pageTextMap[page] = pageText
        }

        document.close()
        return pageTextMap
    }
}