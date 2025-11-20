package com.procedure.mobile.data

import android.content.Context
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.File

data class PageTextInfo(
    val pageIndex: Int,
    val chars: List<TextPositionStripper.CharInfo>
)

class PdfTextExtractor(private val context: Context) {
    init {
        PDFBoxResourceLoader.init(context)
    }

    // PDF 전체 텍스트 추출
    fun extractTextFromAsset(assetFileName: String): String {
        val asset = context.assets.open(assetFileName)
        val document = PDDocument.load(asset)
        val text = PDFTextStripper().getText(document)
        document.close()
        return text
    }

    fun extractAllPages(assetFileName: String): List<PageTextInfo>{
        val asset = context.assets.open(assetFileName)
        val document = PDDocument.load(asset)
        return extractAllPages(document)
    }

    fun extractAllPages(pdfFile: File): List<PageTextInfo> {
        val document = PDDocument.load(pdfFile)
        return extractAllPages(document)
    }

    // 페이지별 텍스트 추출
    fun extractAllPages(doc: PDDocument): List<PageTextInfo> {
        val pageCount = doc.numberOfPages

        val result = mutableListOf<PageTextInfo>()

        for (i in 0 until pageCount) {
            val stripper = TextPositionStripper()
            stripper.startPage = i + 1
            stripper.endPage = i + 1

            // 실제 텍스트 추출 (이 호출이 있어야 좌표 수집됨)
            stripper.getText(doc)

            val pageChars = stripper.chars.filter { it.page == i + 1 }

            result.add(
                PageTextInfo(
                    pageIndex = i,
                    chars = pageChars
                )
            )
        }

        doc.close()
        return result
    }

    fun extractAllWordLocations(assetFileName: String):List<WordInfo> {
        val asset = context.assets.open(assetFileName)
        return extractAllWordLocations(asset.readBytes())
    }

    private fun extractAllWordLocations(pdfBytes: ByteArray): List<WordInfo> {
        val doc = PDDocument.load(pdfBytes)
        val stripper = WordLocationStripper()

        stripper.startPage = 1
        stripper.endPage = doc.numberOfPages

        stripper.getText(doc)   // 여기서 자동으로 processTextPosition 호출됨

        doc.close()
        return stripper.wordList
    }

    fun extractLinesAndChars(assetFileName: String):List<SearchLineInfo> {
        val asset = context.assets.open(assetFileName)
        return extractLinesAndChars(asset.readBytes())
    }

    fun extractLinesAndChars(pdfBytes: ByteArray): List<SearchLineInfo> {
        val doc = PDDocument.load(pdfBytes)
        return extractLinesAndChars(doc)
    }

    fun extractLinesAndChars(pdffile: File): List<SearchLineInfo> {
        val doc = PDDocument.load(pdffile)
        return extractLinesAndChars(doc)
    }


    fun extractLinesAndChars(doc: PDDocument): List<SearchLineInfo> {
        val stripper = LineStripper()

        stripper.startPage = 1
        stripper.endPage = doc.numberOfPages

        stripper.getText(doc)

        doc.close()

        return stripper.lines
    }
}