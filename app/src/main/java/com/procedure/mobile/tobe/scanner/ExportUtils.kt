package com.procedure.mobile.tobe.scanner

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File

object ExportUtils {
    /** API 29+ : MediaStore로 Downloads에 복사. 성공 시 content Uri 반환 */
    /** 해당 경로 sdcard/Download/PdfScan/[생성파일명.json] **/
    fun copyToDownloads(
        context: Context,
        source: File,
        displayName: String = source.name
    ): android.net.Uri? {
        if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, displayName)
                put(MediaStore.Downloads.MIME_TYPE, "application/json")
                put(
                    MediaStore.Downloads.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/PdfScan"
                )
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri =
                resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
            resolver.openOutputStream(uri)?.use { out ->
                source.inputStream().use { it.copyTo(out) }
            }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return uri
        } else {
            // API 28 이하는 SAF 권장 (아래 참고)
            return null
        }
    }
}