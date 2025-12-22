package com.procedure.mobile.data

import android.content.Context
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.File

class PdfRepository(private val context: Context) {

    private val extractor = PdfTextExtractor(context)
    private var pdfFile: File? = null

    private val pageCache = LinkedHashMap<Int, PageTextInfo>(3)

    fun openPdf(file: File) {
        pdfFile = file
        pageCache.clear()
    }

    fun loadPage(page: Int): PageTextInfo {
        pageCache[page]?.let { return it }

        val pageInfo = extractor.extractPage(pdfFile!!, page)
        pageCache[page] = pageInfo

        if (pageCache.size > 3) {
            pageCache.remove(pageCache.keys.first())
        }
        return pageInfo
    }

    fun buildSearchIndex(): List<SearchIndexLine> {
        val result = mutableListOf<SearchIndexLine>()

        PDDocument.load(pdfFile!!).use { doc ->
            val stripper = PDFTextStripper()
            for (i in 1..doc.numberOfPages) {
                stripper.startPage = i
                stripper.endPage = i
                val text = stripper.getText(doc)
                    .replace(Regex("[\\s\\p{Cntrl}]+"), "")
                result.add(SearchIndexLine(i, text))
            }
        }
        return result
    }
}