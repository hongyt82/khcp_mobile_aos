package com.procedure.mobile1.tobe.proto.viewmodel

import android.app.Application
import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import com.procedure.mobile1.tobe.proto.interop.PdfInterOp

/**
 * 파일 복사/경로/PDDocument 수명 관리.
 * - 회전 등 구성변경에도 파일 경로는 유지하고, PDDocument는 재오픈 가능하게 설계.
 */
class PdfViewModel(app: Application) : AndroidViewModel(app) {

    private var tempFile: File? = null
    private var uri: Uri? = null
    private var password: String? = null
    private var pd: PDDocument? = null

    suspend fun open(contentResolver: ContentResolver, source: Uri, password: String?): PdfInterOp =
        withContext(Dispatchers.IO) {
            PDFBoxResourceLoader.init(getApplication())
            uri = source
            this@PdfViewModel.password = password

            // PdfRendererView는 seekable 파일이 유리하므로 cache에 복사
            val tmp = File.createTempFile("doc", ".pdf", getApplication<Application>().cacheDir)
            contentResolver.openInputStream(source)?.use { input ->
                tmp.outputStream().use { output -> input.copyTo(output) }
            }
            tempFile = tmp

            val doc = if (password.isNullOrEmpty()) PDDocument.load(tmp) else PDDocument.load(
                tmp,
                password
            )
            pd = doc
            PdfInterOp(doc)
        }

    fun currentTmpPath(): String? = tempFile?.absolutePath
    fun sourceUri(): Uri? = uri
    fun currentPassword(): String? = password

    suspend fun reopen(): PdfInterOp? = withContext(Dispatchers.IO) {
        val file = tempFile ?: return@withContext null
        val newDoc =
            if (password.isNullOrEmpty()) PDDocument.load(file) else PDDocument.load(file, password)
        pd?.close()
        pd = newDoc
        PdfInterOp(newDoc)
    }

    override fun onCleared() {
        super.onCleared()
        try {
            pd?.close()
        } catch (_: Throwable) {
        }
    }
}
