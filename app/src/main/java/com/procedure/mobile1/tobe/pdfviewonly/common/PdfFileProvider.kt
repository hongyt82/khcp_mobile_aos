package com.procedure.mobile1.tobe.pdfviewonly.common

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.Log
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream

/**
 * Asset 에 있는 특정 PDF 파일을 내부 저장소로 Copy 하여 해당 저장소 에서 읽어 드림
 */
class PdfFileProvider(private val context: Context) {

    /**
     * Load PDF File From Asset And Copy To Path in Device
     * Total Path >> /data/user/0/com.wiz.aoscloudnoteclient/files/sample.pdf
     */
    fun getCopyAssetToInternalStorage(ctx: Context, assetName: String): File {
        try {
            val assetList = ctx.assets.list("")
            val ctAssets = ctx.assets
            val filesDirs = ctx.filesDir
            // asset 목록에 있는지 확인 하여 있는지 없는지 확인
            if (assetList != null) {
                Log.d("AssetList", "Files in assets folder: ${assetList.joinToString()}")
                if (!assetList.contains(assetName)) {
                    Log.e("AssetError", "File not found in assets: $assetName")
                    throw FileNotFoundException("File not found in assets: $assetName")
                }
            }

            Log.d("AssetPath", "FileDir : ${filesDirs.absolutePath}")
            val file = File(ctx.filesDir, assetName)
            if (!file.exists()) {
                ctAssets.open(assetName).use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
            }

            return file
        } catch (e: Exception) {
            Log.e("CopyAssetError", "Error copying assets: $assetName", e)
            throw e // 에러를 다시 던져 호출자에게 알림
        }
    }

    /**
     * Assets PDF → File 객체 복사 반환
     */
    fun getLocalPdfFromAssets(fileName: String): File {
        val destFile = File(context.filesDir, fileName)

        if (!destFile.exists()) {
            context.assets.open(fileName).use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
        }

        return destFile
    }

    /**
     * PDF 파일 장당 전체에 대한 정보 (width / height)
     */
    fun getAllPageSizes(pdfFile: File): List<Pair<Int, Int>> {
        val sizes = mutableListOf<Pair<Int, Int>>()
        val fd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(fd)

        for (i in 0 until renderer.pageCount) {
            val page = renderer.openPage(i)
            sizes.add(Pair(page.width, page.height))
            page.close()
        }

        renderer.close()
        fd.close()
        return sizes
    }

    /**
     * PDF 파일 장당 하나에 대한 정보 (width / height)
     * page 가 변경될 때마다 사용 가능함
     */
    fun getPdfPageSize(pdfFile: File, pageIndex: Int): Pair<Int, Int> {
        val fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val pdfRenderer = PdfRenderer(fileDescriptor)

        val page = pdfRenderer.openPage(pageIndex)
        val width = page.width      // px 단위
        val height = page.height    // px 단위
        Log.d("PdfFileProvider", "$width $height")
        page.close()
        pdfRenderer.close()
        fileDescriptor.close()

        return Pair(width, height)
    }
}