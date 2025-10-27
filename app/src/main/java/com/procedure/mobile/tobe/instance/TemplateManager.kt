package com.procedure.mobile.tobe.instance

import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.procedure.mobile.tobe.instance.model.Template
import com.google.gson.Gson
import com.procedure.mobile.tobe.instance.model.PageTpl
import com.procedure.mobile.tobe.instance.model.PathData
import com.procedure.mobile.tobe.instance.model.PathsAndRedos
import com.procedure.mobile.tobe.instance.model.PdfPageInfo

/**
 * Template 싱글턴 매니저.
 *
 * - Gson으로 파싱한 Template를 메모리에 보관
 * - 어디서든 즉시 참조 가능
 * - 스레드 세이프(동기화) 처리
 *
 * ⚠️ 주의: 프로세스가 종료되면 메모리 값은 사라짐.
 *        영속 보관이 필요하면 파일/DB/Datastore와 함께 사용이 필요한 부분은 인지함.
 *        해당 부분을 위한 부분은 염두해 두고 있음
 *
 */
object TemplateManager {

    @Volatile
    private var cached: Template? = null

    @Volatile
    private var pdfPageInfos = ArrayList<PdfPageInfo>()

    val templateChangedEvent = MutableLiveData<Unit>()

    /** 값이 세팅되어 있는지 여부 */
    val isInitialized: Boolean
        get() = cached != null

    /**
     * JSON 문자열을 파싱해서 보관하고 즉시 반환.
     * @throws IllegalArgumentException 파싱 실패 시
     */
    @Synchronized
    fun loadFromJson(json: String, gson: Gson = Gson()): Template {
        try {
            val parsed = gson.fromJson(json, Template::class.java)
                ?: throw IllegalArgumentException("Parsed Template is null")
            cached = parsed
            return parsed
        } catch (e: Exception) {
            Log.d("TemplateManager","${e.message}")
            throw IllegalArgumentException("Failed to parse Template from JSON: ${e.message}", e)
        }
    }

    /** 이미 만들어진 Template를 직접 주입 */
    @Synchronized
    fun set(template: Template) {
        cached = template
    }

    /** null 허용 조회 */
    fun getOrNull(): Template? = cached

    /**
     * null 비허용 조회.
     * @throws IllegalStateException 값이 아직 없음
     */
    fun require(): Template = cached ?: throw IllegalStateException("Template is not initialized")

    /** 값 제거 */
    @Synchronized
    fun clear() {
        cached = null
        pdfPageInfos.clear()
    }

    fun setPageInfo(pageInfo: PdfPageInfo) {
        for(pi in pdfPageInfos) {
            if(pageInfo.pageNo == pi.pageNo) return
        }

        pdfPageInfos.add(pageInfo)
    }

    fun getPageInfo(no:Int):PdfPageInfo? {
        for(pi in pdfPageInfos) {
            if(no == pi.pageNo) return pi
        }
        return null
    }

    fun getPageTpl(no:Int):PageTpl? {
        if (cached != null) {
            for (pt in cached!!.pages) {
                if (no == pt.page) return pt
            }
        }
        return null
    }

    private fun Pair<Path, Paint>.toPathData(): PathData {
        val path = this.first
        val paint = this.second

        val points = mutableListOf<PointF>()
        val pm = PathMeasure(path, false)

        val coords = FloatArray(2)
        val step = 5f // 점 간격 조절 (작을수록 정밀)

        var distance = 0f
        while (distance < pm.length) {
            pm.getPosTan(distance, coords, null)
            points.add(PointF(coords[0], coords[1]))
            distance += step
        }

        val isEraser = paint.xfermode != null

        return PathData(
            points = points,
            color = paint.color,
            strokeWidth = paint.strokeWidth,
            isEraser = isEraser
        )
    }

    private fun List<Pair<Path, Paint>>.toPathDataList(): List<PathData> =
        this.map { it.toPathData() }

    private fun PathData.toPair(): Pair<Path, Paint> {
        val path = Path().apply {
            if (points.isNotEmpty()) {
                moveTo(points[0].x, points[0].y)
                for (i in 1 until points.size) {
                    lineTo(points[i].x, points[i].y)
                }
            }
        }

        val paint = Paint().apply {
            color = this@toPair.color
            strokeWidth = this@toPair.strokeWidth
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
            if (this@toPair.isEraser) {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
            }
        }

        return Pair(path, paint)
    }

   private fun List<PathData>.toPathPaintList(): List<Pair<Path, Paint>> =
        this.map { it.toPair() }

    fun setPagePath(no:Int, paths:List<Pair<Path, Paint>>) {
        val pageTpl = getPageTpl(no)
        if (pageTpl != null) {
            if (pageTpl.paths == null){
                pageTpl.paths = mutableListOf()
            }

            pageTpl.paths!!.clear()
            pageTpl.paths!!.addAll(paths.toPathDataList())
        }
    }

    fun setPageRedoPath(no:Int, paths:List<Pair<Path, Paint>>) {
        val pageTpl = getPageTpl(no)
        if (pageTpl != null) {
            if (pageTpl.redoPaths == null){
                pageTpl.redoPaths = mutableListOf()
            }

            pageTpl.redoPaths!!.clear()
            pageTpl.redoPaths!!.addAll(paths.toPathDataList())
        }
    }

    fun getPaths(no:Int):List<Pair<Path, Paint>>? {
        val pageTpl = getPageTpl(no)
        if (pageTpl != null) {
            return pageTpl.paths?.toPathPaintList()
        }
        return null
    }

    fun getRedoPaths(no: Int):List<Pair<Path, Paint>>? {
        val pageTpl = getPageTpl(no)
        if (pageTpl != null) {
            return pageTpl.redoPaths?.toPathPaintList()
        }
        return null
    }

    fun jsonStringFromPathsAndRedos(paths: List<Pair<Path, Paint>>, redos: List<Pair<Path, Paint>>, cleared:Boolean):String{
        val pathsAndRedos = PathsAndRedos(
            cleared,
            paths = paths.toPathDataList() as MutableList<PathData>,
            redoPaths = redos.toPathDataList() as MutableList<PathData>
        )
        return Gson().toJson(pathsAndRedos)
    }

    fun getPageCount():Int{
        cached?.let {
            return cached!!.pages.size
        }
        return 0
    }
}
