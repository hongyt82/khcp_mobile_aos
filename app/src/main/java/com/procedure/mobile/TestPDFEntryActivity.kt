package com.procedure.mobile

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.provider.OpenableColumns
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.procedure.mobile.databinding.ActivityPdfTestEntryBinding
import com.procedure.mobile.tobe.act.PdfHostDRActivity
import com.procedure.mobile.tobe.instance.TemplateManager
import com.procedure.mobile.tobe.instance.model.Template
import com.procedure.mobile.tobe.pdfviewer.util.NetworkUtil
import com.procedure.mobile.tobe.proto.fragments.PasswordDialogFragment
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.max
import kotlin.math.min

class TestPDFEntryActivity : AppCompatActivity() {
    // Sample PDF URLs (localhost 를 제외한 나머지 사항들은 테스트로 사용 가능)
    private val largePdf = "https://css4.pub/2015/usenix/example.pdf"
    private val largePdf1 = "https://research.nhm.org/pdfs/10840/10840.pdf"
    private val localPdf = "http://192.168.0.72:8001/pw.pdf"
    private val newsletterPdf = "https://css4.pub/2017/newsletter/drylab.pdf"
    private val textbookPdf = "https://css4.pub/2015/textbook/somatosensory.pdf"

    // Log Tag 상황에 맞게
    private val TAG: String = "TestPDFViewerActivity"

    private lateinit var binding: ActivityPdfTestEntryBinding
    // 진행 UI
    private lateinit var progressArea: View
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgress: TextView
    private lateinit var tvSpeed: TextView
    private lateinit var btnCancel: Button
    private lateinit var btnRetry: Button
    private lateinit var btnOpenAsset: Button
    private lateinit var btnOpenRemote: Button
    private lateinit var btnOpenAssetNormal: Button
    private lateinit var btnOpenRemoteNormal: Button

    private lateinit var tvPdfPath: TextView
    private lateinit var tvJsonPath: TextView
    private lateinit var btnPdfPathLoad: Button
    private lateinit var btnJsonPathLoad: Button
    private lateinit var btnOpenLocalPdf: Button

    // 다운로드 제어용
    private var downloadJob: Job? = null
    private var currentCall: Call? = null
    private val isCancelled = AtomicBoolean(false)
    private val MAX_RETRY = 3

    private var localPdfUri: Uri? = null
    private var localJsonUri: Uri? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    //  binding 방식을 사용해도 되고 그냥 Lagacy 방식을 사용해도 된다.
    //  setContentView(R.layout.activity_pdf_test_entry)
        binding = ActivityPdfTestEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // 데모: 여기서 모드/데이터를 세팅해서 열기
        // 실제론 인텐트/화면에서 선택된 값을 사용
        // 뷰 초기화
        progressArea = findViewById(R.id.progressArea)
        progressBar = findViewById(R.id.progressBar)
        tvProgress = findViewById(R.id.tvProgress)
        tvSpeed = findViewById(R.id.tvSpeed)
        btnCancel = findViewById(R.id.btnCancel)
        btnRetry = findViewById(R.id.btnRetry)
        btnOpenAssetNormal = findViewById(R.id.btnOpenAssetNormal)
        btnOpenAsset = findViewById(R.id.btnOpenAsset)
        btnOpenRemote = findViewById(R.id.btnOpenRemote)
        btnOpenRemoteNormal = findViewById(R.id.btnOpenRemoteNormal)

        tvJsonPath = findViewById(R.id.tvJsonPath)
        tvPdfPath = findViewById(R.id.tvPDFPath)
        btnPdfPathLoad = findViewById(R.id.btnPDFPathLoad)
        btnJsonPathLoad = findViewById(R.id.btnJsonPathLoad)
        btnOpenLocalPdf = findViewById(R.id.btnOpenLocalPdf)


        btnOpenAssetNormal.setOnClickListener {
            TemplateManager.clear()

            val json = assets.open("formatted_sample_document_analyzer_2025-10-27_overlays_1.json").bufferedReader().use { it.readText() }
            TemplateManager.loadFromJson(json)

            startOpenFlow(
                mode = "asset",
                //data = "sample_document_origin.pdf",
                //data = "formatted_sample_document_analyzer_2025-09-22.pdf",
                //data = "sample_document_analyzer.pdf",
                data = "origin_case.pdf",
                presetPassword = null,
                headers = null
            )
        }

        btnOpenAsset.setOnClickListener {
            TemplateManager.clear()
            // 예) asset 케이스
            // startOpenFlow(mode = "asset", data = "test_35_page.pdf", presetPassword = null)

            // 예) 로컬 파일 경로
            // startOpenFlow(mode = "file_path", data = "/sdcard/Download/sample.pdf", presetPassword = null)

            // 예) content uri
            // startOpenFlow(mode = "content_uri", data = "content://....", presetPassword = null)

            // 예) 원격 URL
            // startOpenFlow(mode = "remote_url", data = largePdf1, presetPassword = null)
            // startOpenFlow 에서 presetPassword 는 이미 정해진 암호가 있을경우에 여기에 바로 기입하면 바로 pdf 파일이 열린다.
            // presetPassword null 인 경우에는 암호가 걸려 있는 pdf 인지 판독후 암호가 걸려 있으면 암호 입력값 받고 / 암호가 틀리면 다시 재입력 받도록 한다.
            // 다이얼로그 입력 암호 owner
            // out_sample_document_enc
            startOpenFlow(
                mode = "asset",
                data = "out_sample_document_enc.pdf",
                presetPassword = null,
                headers = null
            )
        }

        btnOpenRemote.setOnClickListener {
            TemplateManager.clear()
            if (NetworkUtil.checkInternetConnection(this)) {
                startOpenFlow(
                    mode = "remote_url",
                    data = largePdf1,
                    presetPassword = null,
                    headers = mapOf(
                        // 예) "Authorization" to "Bearer ...",
                        // 예) "User-Agent" to "MyApp/1.0"
                    )
                )
            } else {
                toast("네트워크를 확인하세요")
            }
        }

        btnOpenRemoteNormal.setOnClickListener {
            TemplateManager.clear()
            if (NetworkUtil.checkInternetConnection(this)) {
                startOpenFlow(
                    mode = "remote_url",
                    data = largePdf,
                    presetPassword = null,
                    headers = mapOf(
                        // 예) "Authorization" to "Bearer ...",
                        // 예) "User-Agent" to "MyApp/1.0"
                    )
                )
            } else {
                toast("네트워크를 확인하세요")
            }
        }

        btnCancel.setOnClickListener {
            if (NetworkUtil.checkInternetConnection(this)) {
                cancelDownload()
            } else {
                toast("네트워크를 확인하세요")
            }
        }

        btnRetry.setOnClickListener {
            btnRetry.visibility = View.GONE
            toast("다시 '열기'를 눌러 재시도하세요.")
        }

        btnPdfPathLoad.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/pdf"
            }
            pdfPickerLauncher.launch(intent)
        }

        btnJsonPathLoad.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                //addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"  // ✅ 모든 파일 표시
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/json", "text/plain"))
            }
            jsonPickerLauncher.launch(intent)
        }

        btnOpenLocalPdf.setOnClickListener {
            TemplateManager.clear()

            localJsonUri?.let{ uri ->
                val json = contentResolver.openInputStream(uri)?.bufferedReader().use { it?.readText() }
                json?.let {
                    TemplateManager.loadFromJson(json)
                }
            }

            localPdfUri?.let { uri ->
                handlePdfUri(uri)
            }
        }
    }

    private val pdfPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data ?: return@registerForActivityResult
            tvPdfPath.text = getFileNameFromUri(uri)
            localPdfUri = uri
        }
    }

    private val jsonPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data ?: return@registerForActivityResult
            tvJsonPath.text = getFileNameFromUri(uri)
            localJsonUri = uri
        }
    }

    private fun handlePdfUri(uri: Uri) {
        val fileName = getFileNameFromUri(uri) ?: "temp.pdf"
        val file = File(cacheDir, fileName)

        try {
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            Log.d("PDF", "로컬 PDF 복사 완료: ${file.absolutePath}")

            openPdfHost(
                file = file,
                password = null,
                mode = "cached_file",
                data = file.absolutePath
            )

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "PDF 파일 복사 실패", Toast.LENGTH_SHORT).show()
        }
    }

    fun getFileNameFromUri(uri: Uri): String? {
        var name: String? = null
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    name = it.getString(nameIndex)
                }
            }
        }

        // 만약 DISPLAY_NAME이 null이면, URI 경로의 마지막 segment 사용
        if (name == null) {
            name = uri.lastPathSegment?.substringAfterLast('/')
        }

        return name
    }

    /** 암호 여부 판별 → 필요 시 복호화 작업본(비번 제거) 생성 */
    private fun ensureDecryptedIfNeeded(src: File, password: String?): DecryptResult {
        val mem = MemoryUsageSetting.setupTempFileOnly().apply {
            tempDir = File(cacheDir, "pdfbox_scratch").apply { mkdirs() }
        }

        // 1) 비번 없이 열어봄 (암호 없으면 바로 통과)
        runCatching { PDDocument.load(src, mem).use { /* OK */ } }
            .onSuccess { return DecryptResult(src, null, false) }

        // 2) 암호 필요 → 비번 있으면 시도
        if (!password.isNullOrEmpty()) {
            runCatching {
                PDDocument.load(src, password, mem).use { doc ->
                    doc.isAllSecurityToBeRemoved = true // 암호 제거
                    val out = createWorkingFile(src, "decrypted")
                    doc.save(out)
                    return DecryptResult(out, password, true)
                }
            }.onFailure {
                // 비번 틀렸음 → UI에서 다시 받게 던짐
                throw IllegalStateException("비밀번호가 올바르지 않습니다.")
            }
        }

        // 3) 여기 도달하면 비번 필요하지만 미입력 → UI로 넘김
        throw NeedPasswordException(src)
    }

    /** 비밀번호 입력 UI(콜백으로 비번 받은 뒤 재시작) */
    private fun askPasswordAndOpen(srcFileNeedingPw: File) {
        PasswordDialogFragment.show(this, onEntered = {
            Log.d(TAG, "PasswordDialogFragment : $srcFileNeedingPw $it")
            lifecycleScope.launch(Dispatchers.IO) {
                runCatching {
                    // cache 저장 상위 경로 => /data/user/0/com.procedure.mobile/cache
                    Log.d(TAG, "askPasswordAndOpen : $srcFileNeedingPw $it")
                    val result = ensureDecryptedIfNeeded(srcFileNeedingPw, it)
                    Log.d(
                        TAG,
                        "Result : ${result.file} ${result.usedPassword} ${result.file.absolutePath}"
                    )
                    withContext(Dispatchers.Main) {
                        openPdfHost(
                            result.file,
                            result.usedPassword,
                            "cached_file",
                            result.file.absolutePath
                        )
                    }
                }.onFailure { e ->
                    withContext(Dispatchers.Main) { toast("암호 해제 실패: ${e.message}") }
                }
            }
        })
    }

    // 진행률 표시 (퍼센트 & 속도)
    private fun showProgress(visible: Boolean, percent: Int, speed: String) {
        progressArea.visibility = if (visible) View.VISIBLE else View.GONE
        progressBar.isIndeterminate = false
        progressBar.progress = percent.coerceIn(0, 100)
        tvProgress.text = "${percent.coerceIn(0, 100)}%"
        tvSpeed.text = "속도: $speed"
    }

    // 불확정 진행 표시
    private fun showIndeterminate(visible: Boolean) {
        progressArea.visibility = if (visible) View.VISIBLE else View.GONE
        progressBar.isIndeterminate = true
        tvProgress.text = "..."
        tvSpeed.text = "속도: 계산 중"
    }

    // 다운로드 중 취소
    private fun cancelDownload() {
        isCancelled.set(true)
        currentCall?.cancel()
        downloadJob?.cancel()
    }

    // KB/s 또는 MB/s 표기
    private fun formatSpeed(bytesPerSec: Long?): String {
        if (bytesPerSec == null || bytesPerSec <= 0L) return "-"
        val kb = 1024.0
        val mb = kb * 1024.0
        return when {
            bytesPerSec < mb -> String.format("%.1f KB/s", bytesPerSec / kb)
            else -> String.format("%.1f MB/s", bytesPerSec / mb)
        }
    }

    // ───────────── 파일/네트워크 유틸 ─────────────

    private fun copyAssetToCache(assetPath: String): File {
        val out = File.createTempFile("asset_", ".pdf", cacheDir)
        assets.open(assetPath).use { input -> out.outputStream().use { input.copyTo(it) } }
        return out
    }

    private fun copyUriToCache(uri: Uri): File {
        val out = File.createTempFile("uri_", ".pdf", cacheDir)
        contentResolver.openInputStream(uri)
            ?.use { input -> out.outputStream().use { input.copyTo(it) } }
            ?: error("content uri 열기 실패")
        return out
    }

    private fun createWorkingFile(src: File, tag: String): File {
        val workDir = File(filesDir, "pdf_work").apply { mkdirs() }
        val out = File(workDir, src.nameWithoutExtension + "_$tag.pdf")
        if (out.exists()) out.delete()
        return out
    }

    private fun openPdfHost(file: File, password: String?, mode: String, data: String) {
        val intent = Intent(this, PdfHostDRActivity::class.java).apply {
            putExtra("MODE", "cached_file")     // Host 는 항상 파일만 연다
            putExtra("DATA", file.absolutePath)
            Log.d(TAG, "openPdfHost :: $password , $mode, $data")
            // password는 감사/로그용으로 넘길 수 있으나, Host 에서는 평문 파일만 연도록 구성
        }
        startActivity(intent)
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    /**
     * 모든 소스에 대해 캐시 확보 → 암호 검사(복호화) → PdfHostActivity 이동
     * 상황에 따라 SSL / TLS 인증서 같은 부분 발생 하면 대응 필요
     * @param presetPassword 비밀번호가 미리 알려진 경우(없으면 null)
     * @param headers remote_url 모드에서만 유효한 HTTP 헤더
     */
    private fun startOpenFlow(
        mode: String,
        data: String?,
        presetPassword: String?,
        headers: Map<String, String>?
    ) {
        // 이전 진행 중인 다운로드 취소
        downloadJob?.cancel()
        isCancelled.set(false)
        btnRetry.visibility = View.GONE

        // 초기 UI 세팅 (remote_url은 indeterminate progress)
        if (mode == "remote_url") showIndeterminate(true) else showProgress(false, 0, "-")

        downloadJob = lifecycleScope.launch {
            try {
                // 1) 모든 소스 → 캐시 파일로 통일 (remote는 진행률/헤더 적용, 다른 모드는 바로)
                val cachedFile = withContext(Dispatchers.IO) {
                    resolveToCacheWithRetry(
                        mode,
                        data,
                        if (mode == "remote_url") headers else null
                    ) { percent, downloaded, total, speed ->
                        withContext(Dispatchers.Main) {
                            if (percent == null) {
                                showIndeterminate(true)
                                tvSpeed.text = "속도: ${formatSpeed(speed)}"
                            } else {
                                showProgress(true, percent, formatSpeed(speed))
                            }
                        }
                    }
                }
                Log.d(TAG, "==========cachedFile======= $cachedFile")
                // 2) 캐시 파일에 대해 암호 여부 검사 → 복호화 작업본 준비
                val result = withContext(Dispatchers.IO) {
                    ensureDecryptedIfNeeded(
                        src = cachedFile,
                        password = presetPassword?.takeUnless { it.isBlank() }
                    )
                }

                // 3) 진행 닫고 Host 호출
                withContext(Dispatchers.Main) {
                    showProgress(false, 0, "-")
                    openPdfHost(
                        file = result.file,
                        password = result.usedPassword,
                        mode = "cached_file",
                        data = result.file.absolutePath
                    )
                }

            } catch (e: NeedPasswordException) {
                Log.d(TAG, "==========NeedPasswordException=======")
                showProgress(false, 0, "-")
                askPasswordAndOpen(e.src)

            } catch (e: CancellationException) {
                Log.d(TAG, "==========DownloadCancel=======")
                showProgress(false, 0, "-")
                toast("다운로드가 취소되었습니다.")
                btnRetry.visibility = View.VISIBLE

            } catch (e: Throwable) {
                Log.d(TAG, "==========DownloadRetry=======")
                showProgress(false, 0, "-")
                toast("열기 실패: ${e.message}")
                btnRetry.visibility = View.VISIBLE
            }
        }
    }

    // 캐시 정규화(다운로드 재시도 포함) 추가본
    private suspend fun resolveToCacheWithRetry(
        mode: String,
        data: String?,
        headers: Map<String, String>?,
        onProgress: suspend (percent: Int?, downloaded: Long, total: Long?, bytesPerSec: Long?) -> Unit
    ): File {
        require(!data.isNullOrBlank()) { "DATA 값이 필요합니다." }
        // remote가 아니면 재시도/진행률 불필요
        if (mode != "remote_url") {
            return when (mode) {
                "asset" -> copyAssetToCache(data)
                "file_path" -> File(data).also { require(it.exists()) { "파일 없음: $data" } }
                "content_uri" -> copyUriToCache(Uri.parse(data))
                else -> error("지원하지 않는 MODE: $mode")
            }
        }

        var lastError: Throwable? = null
        for (attempt in 1..MAX_RETRY) {
            if (isCancelled.get()) throw CancellationException("사용자 취소")
            try {
                return downloadToCache(data, headers, onProgress)
            } catch (e: Throwable) {
                lastError = e
                if (attempt < MAX_RETRY) {
                    val backoff = min(4000L, 500L * (1 shl (attempt - 1)))
                    withContext(Dispatchers.Main) {
                        tvSpeed.text = "재시도 대기 ${backoff}ms..."
                    }
                    delay(backoff)
                }
            }
        }
        throw lastError ?: IOException("다운로드 실패(원인 불명)")
    }

    // 다운로드 함수 (진행률, 속도, 헤더, 취소 지원)
    private fun downloadToCache(
        url: String,
        headers: Map<String, String>?,
        onProgress: suspend (percent: Int?, downloaded: Long, total: Long?, bytesPerSec: Long?) -> Unit
    ): File {
        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.MINUTES)
            .build()

        val reqBuilder = Request.Builder().url(url).get()
        headers?.forEach { (k, v) -> reqBuilder.addHeader(k, v) }
        val request = reqBuilder.build()

        val call = client.newCall(request)
        currentCall = call

        val startTime = SystemClock.elapsedRealtime()
        call.execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("다운로드 실패: HTTP ${resp.code}")

            val body = resp.body ?: throw IOException("응답 본문 없음")
            val totalBytes = body.contentLength().takeIf { it > 0L }
            val input = body.byteStream()

            val out = File.createTempFile("net_", ".pdf", cacheDir)
            out.outputStream().use { output ->
                val buf = ByteArray(512 * 1024) // 512KB 버퍼
                var downloaded = 0L
                var read: Int

                // 초기 표시
                runBlocking { onProgress(totalBytes?.let { 0 }, 0L, totalBytes, 0L) }

                while (true) {
                    if (isCancelled.get()) throw CancellationException("사용자 취소")
                    read = input.read(buf)
                    if (read == -1) break
                    output.write(buf, 0, read)
                    downloaded += read

                    // 평균 속도 계산
                    val elapsedMs = max(1L, SystemClock.elapsedRealtime() - startTime)
                    val speed = (downloaded * 1000L) / elapsedMs

                    if (totalBytes != null && totalBytes > 0) {
                        val percent = ((downloaded * 100L) / totalBytes).toInt()
                        runBlocking {
                            onProgress(percent.coerceIn(0, 100), downloaded, totalBytes, speed)
                        }
                    } else {
                        runBlocking {
                            onProgress(null, downloaded, null, speed)
                        }
                    }
                }
                output.flush()
            }
            runBlocking {
                onProgress(totalBytes?.let { 100 }, totalBytes ?: -1L, totalBytes, null)
            }
            return out
        }
    }

//    private fun receivedStringExtra() {
// 외부에서 넘겨온 인텐트로 바로 열고 싶을 때 (선택)
//        intent.getStringExtra("MODE")?.let { mode ->
//            intent.getStringExtra("DATA")?.let { data ->
//                val pw = intent.getStringExtra("password")
//                openFlow(mode, data, pw)
//            }
//        }


}

// 결과/예외 타입
data class DecryptResult(val file: File, val usedPassword: String?, val decrypted: Boolean)
class NeedPasswordException(val src: File) : RuntimeException("비밀번호 필요")