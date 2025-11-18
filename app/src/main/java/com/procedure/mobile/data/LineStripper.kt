package com.procedure.mobile.data;

import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition


data class CharInfo(
        val char: String,
        val x: Float,
        val y: Float,
        val width: Float,
        val height: Float
)

data class LineInfo(
        val page: Int,
        val lineText: String,
        val chars:List<CharInfo>,

        val x: Float,
        val y: Float,
        val width: Float,
        val height: Float
)

class LineStripper : PDFTextStripper() {

    val lines = mutableListOf<LineInfo>()

    // 현재 라인 버퍼
    private val lineChars = mutableListOf<TextPosition>()
    private var lastY: Float? = null

    init { sortByPosition = true }

    override fun processTextPosition(text: TextPosition) {
        val currentY = text.yDirAdj

        if (lastY == null) {
            lastY = currentY
        }

        // y 변화가 크면 새로운 라인
        if (Math.abs(currentY - lastY!!) > text.heightDir) {
            flushLine()
            lastY = currentY
        }

        lineChars.add(text)
    }

    override fun endPage(page: PDPage?) {
        flushLine()
        lineChars.clear()
        lastY = null
        super.endPage(page)
    }

    private fun flushLine() {
        if (lineChars.isEmpty()) return

        // x 순서로 정렬
        val sorted = lineChars.sortedBy { it.xDirAdj }

        // 라인 전체 텍스트
        val text = sorted.joinToString("") { it.unicode }

        // 문자 상세 정보
        val chars = sorted.map {
            CharInfo(
                char = it.unicode,
                x = it.xDirAdj,
                y = it.yDirAdj,
                width = it.widthDirAdj,
                height = it.heightDir
            )
        }

        // ===== 라인 bounding box 계산 =====
        val minX = sorted.minOf { it.xDirAdj }
        val minY = sorted.minOf { it.yDirAdj }
        val maxX = sorted.maxOf { it.xDirAdj + it.widthDirAdj }
        val maxH = sorted.maxOf { it.heightDir }

        val lineWidth = maxX - minX
        val lineHeight = maxH

        // 저장
        lines.add(
            LineInfo(
                page = currentPageNo,
                lineText = text,
                chars = chars,
                x = minX,
                y = minY,
                width = lineWidth,
                height = lineHeight
            )
        )

        lineChars.clear()
    }
}
