package com.procedure.mobile.tobe.scanner

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

/**
 * 파일공유가 편하면 현재의 사항을 사용하여도 됨
 */
object ShareUtils {
    /** 내부 파일을 공유 시트로 보냄 (기본: application/json) */
    fun shareFile(context: Context, file: File, mime: String = "application/json") {
        require(file.exists()) { "file not found: ${file.absolutePath}" }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            putExtra(Intent.EXTRA_SUBJECT, file.name)
        }
        context.startActivity(Intent.createChooser(send, "JSON 공유"))
    }
}