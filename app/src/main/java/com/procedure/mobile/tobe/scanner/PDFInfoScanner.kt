package com.procedure.mobile.tobe.scanner

import android.content.Context
import com.google.gson.Gson
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDDocumentInformation
import com.tom_roush.pdfbox.pdmodel.PDDocumentNameDictionary
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDFont
import com.tom_roush.pdfbox.pdmodel.graphics.PDXObject
import com.tom_roush.pdfbox.pdmodel.graphics.form.PDFormXObject
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionGoTo
import com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotation
import com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget
import com.tom_roush.pdfbox.pdmodel.interactive.digitalsignature.PDSignature
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDAcroForm
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDCheckBox
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDChoice
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDField
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDNonTerminalField
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDRadioButton
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDSignatureField
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDTextField
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.io.FileOutputStream

/**
 * PDF 파일을 스캔하여 메타/권한/페이지/리소스/주석/북마크/첨부/서명/AcroForm 정보를 JSON 으로 반환
 *
 * PDFInfoScanner
 * - 좌표 단위: pt (PDF 좌표계, 좌하(0,0) 기준)
 */
object PDFInfoScanner {
    // === Public API ================================================================================================

    fun scan(context: Context, assetPath: String, password: String? = null): PdfScanResult {
        PDFBoxResourceLoader.init(context.applicationContext)
        val tmp = copyAssetToCache(context, assetPath)
        PDDocument.load(tmp, password).use { doc ->
            return scanInternal(doc)
        }
    }

    /** 결과를 JSON 으로 바로 받고 싶을 때 */
    fun scanAssetToJson(context: Context, assetPath: String, password: String? = null): String {
        return Gson().toJson(scan(context, assetPath, password))
    }

    /**
     * assets 파일을 app cache 로 복사해서 임시 File 반환
     * - assetPath 예: "pdfbox/sample.pdf"
     * - 결과 위치: ${cacheDir}/pdfbox/sample.pdf
     */
    private fun copyAssetToCache(context: Context, assetPath: String): File {
        require(assetPath.isNotBlank()) { "assetPath is blank" }
        val name = assetPath.substringAfterLast('/')
        val outDir = File(context.cacheDir, "pdfbox-assets")
        if (!outDir.exists()) outDir.mkdirs()
        val outFile = File(outDir, name)

        // 동일 이름이 이미 있으면 덮어쓰기 (최신화 보장)
        context.assets.open(assetPath).use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        }
        return outFile
    }

    /** JSON 문자열을 앱 내부 파일로 저장. 반환: 저장된 File */
    fun writeJsonToFile(context: Context, fileName: String, json: String): File {
        require(fileName.isNotBlank()) { "fileName is blank" }
        val dir = File(context.filesDir, "pdf-scan")     // 내부 저장소 /files/pdf-scan
        if (!dir.exists()) dir.mkdirs()
        val out = File(dir, fileName)
        FileOutputStream(out, false).use { it.write(json.toByteArray(Charsets.UTF_8)) }
        return out
    }

    /** assets 내 PDF를 스캔 → JSON 생성 → 파일로 저장. 반환: 저장된 File */
    fun scanAssetToJsonFile(
        context: Context,
        assetPath: String,                   // 예: "pdfbox/sample.pdf"
        outFileName: String = "scan.json",   // 예: "scan_sample.json"
        password: String? = null,
        pretty: Boolean = true
    ): File {
        val resultJson = if (pretty) scanAssetToJsonPretty(context, assetPath, password)
        else scanAssetToJson(context, assetPath, password)
        return writeJsonToFile(context, outFileName, resultJson)
    }

    // --------- pretty JSON 지원(보기 편하게) ----------
//    fun scanToJsonPretty(context: Context, input: File, password: String? = null): String {
//        val gson = com.google.gson.GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()
//        val result = scan(context, input, password)
//        return gson.toJson(result)
//    }

    fun scanAssetToJsonPretty(
        context: Context,
        assetPath: String,
        password: String? = null
    ): String {
        val gson = com.google.gson.GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()
        val result = scan(context, assetPath, password)
        return gson.toJson(result)
    }

    // === Internal ==================================================================================================

    private fun scanInternal(doc: PDDocument): PdfScanResult {
        val basic = extractBasic(doc)
        val security = extractSecurity(doc)
        val pageIndexMap = buildPageIndexMap(doc)
        val pages = extractPages(doc)
        val annotations = extractAnnotations(doc)
        val acroForm = extractAcroForm(doc, pageIndexMap)
        val outline = extractOutline(doc, pageIndexMap)
        val attachments = extractAttachments(doc)
        val signatures = extractSignatures(doc)
        val hasStructureTree = doc.documentCatalog.structureTreeRoot != null

        return PdfScanResult(
            basic = basic,
            security = security,
            pages = pages,
            annotations = annotations,
            acroForm = acroForm,
            outline = outline,
            attachments = attachments,
            signatures = signatures,
            hasStructureTree = hasStructureTree
        )
    }

    // --- Basic/Info -------------------------------------------------------------------------------------------------

    private fun extractBasic(doc: PDDocument): BasicInfo {
        val info: PDDocumentInformation = doc.documentInformation
        return BasicInfo(
            pdfVersion = doc.version,
            pageCount = doc.numberOfPages,
            title = info.title,
            author = info.author,
            subject = info.subject,
            keywords = info.keywords,
            creator = info.creator,
            producer = info.producer,
            created = info.creationDate?.let { formatCal(it) },
            modified = info.modificationDate?.let { formatCal(it) })
    }

    private fun formatCal(cal: Calendar): String {
        val tz = cal.timeZone
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
        sdf.timeZone = tz
        return sdf.format(cal.time)
    }

    // --- Security/Permissions --------------------------------------------------------------------------------------

    private fun extractSecurity(doc: PDDocument): SecurityInfo {
        val ap = doc.currentAccessPermission
        return SecurityInfo(
            isEncrypted = doc.isEncrypted,
            canAssembleDocument = ap.canAssembleDocument(),
            canExtractForAccessibility = ap.canExtractForAccessibility(),
            canExtractContent = ap.canExtractContent(),
            canFillInForm = ap.canFillInForm(),
            canModify = ap.canModify(),
            canModifyAnnotations = ap.canModifyAnnotations(),
            canPrint = ap.canPrint(),
            canPrintDegraded = ap.canPrintDegraded()
        )
    }

    // --- Page/Boxes/Resources --------------------------------------------------------------------------------------

    private fun extractPages(doc: PDDocument): List<PageInfo> {
        val list = mutableListOf<PageInfo>()
        val pages = doc.documentCatalog.pages
        for ((idx, page) in pages.withIndex()) {
            val media = page.mediaBox
            val crop = page.cropBox
            val bleed = page.bleedBox
            val trim = page.trimBox
            val art = page.artBox

            val res = page.resources
            val fonts = mutableListOf<FontInfo>()
            val xobjs = mutableListOf<XObjectInfo>()

            if (res != null) {
                for (name: COSName in res.fontNames) {
                    val f: PDFont? = res.getFont(name)
                    fonts += FontInfo(
                        name = name.name,
                        baseName = runCatching { f?.name }.getOrNull(),
                        subtype = runCatching { f?.subType }.getOrNull()
                    )
                }
                for (name: COSName in res.xObjectNames) {
                    val xo: PDXObject? = runCatching { res.getXObject(name) }.getOrNull()
                    when (xo) {
                        is PDImageXObject -> {
                            xobjs += XObjectInfo(
                                name = name.name,
                                kind = "Image",
                                width = xo.width,
                                height = xo.height,
                                bitsPerComponent = xo.bitsPerComponent
                            )
                        }

                        is PDFormXObject -> {
                            xobjs += XObjectInfo(
                                name = name.name,
                                kind = "FormXObject",
                                width = runCatching { xo.bBox?.width?.toInt() }.getOrNull(),
                                height = runCatching { xo.bBox?.height?.toInt() }.getOrNull(),
                                bitsPerComponent = null
                            )
                        }

                        else -> {
                            xobjs += XObjectInfo(
                                name = name.name,
                                kind = xo?.javaClass?.simpleName ?: "Unknown",
                                width = null,
                                height = null,
                                bitsPerComponent = null
                            )
                        }
                    }
                }
            }

            list += PageInfo(
                index = idx,
                rotation = page.rotation,
                mediaBox = box(media),
                cropBox = box(crop),
                bleedBox = box(bleed),
                trimBox = box(trim),
                artBox = box(art),
                resourceFonts = fonts,
                resourceXObjects = xobjs
            )
        }
        return list
    }

    private fun box(rect: PDRectangle?): Box? =
        rect?.let { Box(it.lowerLeftX, it.lowerLeftY, it.width, it.height) }

    // --- Annotations ------------------------------------------------------------------------------------------------

    private fun extractAnnotations(doc: PDDocument): List<PageAnnotations> {
        val result = mutableListOf<PageAnnotations>()
        val pages = doc.documentCatalog.pages
        for ((idx, page) in pages.withIndex()) {
            val annList = mutableListOf<AnnotationInfo>()
            for (ann: PDAnnotation in page.annotations) {
                val rect = ann.rectangle
                annList += AnnotationInfo(
                    subType = runCatching { ann.subtype }.getOrNull(),
                    flags = ann.annotationFlags,
                    pageIndex = idx,
                    rect = box(rect),
                    isWidget = ann is PDAnnotationWidget
                )
            }
            result += PageAnnotations(pageIndex = idx, annotations = annList)
        }
        return result
    }

    // --- AcroForm ---------------------------------------------------------------------------------------------------

    private fun extractAcroForm(doc: PDDocument, pageIndexMap: Map<PDPage, Int>): AcroFormInfo? {
        val acro = doc.documentCatalog.acroForm ?: return null

        val fields = mutableListOf<FieldInfo>()
        fun walk(field: PDField) {
            when (field) {
                is PDNonTerminalField -> field.children?.forEach { walk(it) }
                else -> fields += toFieldInfo(field, pageIndexMap)
            }
        }
        acro.fields?.forEach { walk(it) }

        val sigFlags: Int? = reflectGetSigFlags(acro) // 버전 호환용(없으면 null)
        val signaturesCount = doc.signatureDictionaries.size

        return AcroFormInfo(
            needAppearances = acro.getNeedAppearances(),
            sigFlags = sigFlags,
            signaturesCount = signaturesCount,
            fields = fields
        )
    }

    /** getSigFlags()가 있는 버전만 런타임에 읽는다(없으면 null). */
    private fun reflectGetSigFlags(acro: PDAcroForm): Int? {
        return try {
            val m = acro.javaClass.getMethod("getSigFlags")
            (m.invoke(acro) as? Int)
        } catch (_: Throwable) {
            null
        }
    }

    private fun toFieldInfo(field: PDField, pageIndexMap: Map<PDPage, Int>): FieldInfo {
        val widgets = (field.widgets ?: emptyList())
        val widgetRects = widgets.map { w ->
            val rect = w.rectangle
            val pageIdx =
                w.page?.let { p -> pageIndexMap[p] } ?: findWidgetPageIndexFallback(w, pageIndexMap)
            WidgetRect(
                pageIndex = pageIdx ?: -1, rect = box(rect)
            )
        }

        val common = CommonFieldInfo(
            name = field.fullyQualifiedName,
            altName = field.alternateFieldName,
            partialName = field.partialName,
            isRequired = field.isRequired,
            value = runCatching { field.valueAsString }.getOrNull(),
            widgets = widgetRects
        )

        return when (field) {
            is PDCheckBox -> FieldInfo.CheckBox(
                common = common,
                onValue = runCatching { field.onValue }.getOrNull(),
                checked = runCatching { field.isChecked }.getOrNull()
            )

            is PDRadioButton -> FieldInfo.RadioButton(
                common = common, exportValues = runCatching { field.exportValues }.getOrNull()
            )

            is PDTextField -> FieldInfo.Text(
                common = common,
                multiline = runCatching { field.isMultiline }.getOrNull(),
                password = runCatching { field.isPassword }.getOrNull(),
                richText = runCatching { field.isRichText }.getOrNull(),
                maxLen = runCatching { field.maxLen }.getOrNull()
            )

            is PDChoice -> FieldInfo.Choice(
                common = common,
                options = runCatching { field.optionsDisplayValues }.getOrNull(),
                multiSelect = runCatching { field.isMultiSelect }.getOrNull()
            )

            is PDSignatureField -> FieldInfo.Signature(
                common = common, hasSignature = runCatching { field.signature != null }.getOrNull()
            )

            else -> FieldInfo.Other(common = common, type = field.javaClass.simpleName)
        }
    }

    /**
     * 위젯.page가 null인 PDF 대비: 페이지 트리를 순회해 동일 객체 매칭.
     */
    private fun findWidgetPageIndexFallback(
        widget: PDAnnotationWidget, pageIndexMap: Map<PDPage, Int>
    ): Int? {
        for ((page, idx) in pageIndexMap) {
            if (page.annotations.any { it === widget }) return idx
        }
        return null
    }

    // --- Outline (Bookmarks) ---------------------------------------------------------------------------------------

    private fun extractOutline(
        doc: PDDocument, pageIndexMap: Map<PDPage, Int>
    ): List<OutlineItemInfo> {
        val outline: PDDocumentOutline = doc.documentCatalog.documentOutline ?: return emptyList()
        val out = mutableListOf<OutlineItemInfo>()

        fun pageIndexOf(item: PDOutlineItem): Int? {
            val page: PDPage? = runCatching { item.findDestinationPage(doc) }.getOrNull()
            if (page != null) return pageIndexMap[page]

            val action = item.action
            if (action is PDActionGoTo) {
                val dest = action.destination
                if (dest is PDPageDestination) {
                    val idx = dest.pageNumber
                    if (idx >= 0) return idx
                }
            }
            return null
        }

        fun walk(item: PDOutlineItem) {
            out += OutlineItemInfo(
                title = item.title ?: "", pageIndex = pageIndexOf(item)
            )
            var child = item.firstChild
            while (child != null) {
                walk(child)
                child = child.nextSibling
            }
        }

        var it = outline.firstChild
        while (it != null) {
            walk(it)
            it = it.nextSibling
        }
        return out
    }

    // --- Attachments (Embedded Files) ------------------------------------------------------------------------------

    private fun extractAttachments(doc: PDDocument): List<EmbeddedFileInfo> {
        val names = PDDocumentNameDictionary(doc.documentCatalog)
        val efTree = names.embeddedFiles ?: return emptyList()

        val out = mutableListOf<EmbeddedFileInfo>()

        efTree.names?.forEach { (filename, spec) ->
            val ef = spec.embeddedFile
            out += EmbeddedFileInfo(
                filename = filename,
                subtype = runCatching { ef.subtype }.getOrNull(),
                size = runCatching { ef.length.toLong() }.getOrNull(),
                creationDate = runCatching { ef.creationDate?.let { formatCal(it) } }.getOrNull(),
                modDate = runCatching { ef.modDate?.let { formatCal(it) } }.getOrNull()
            )
        }

        efTree.kids?.forEach { kid ->
            kid.names?.forEach { (filename, spec) ->
                val ef = spec.embeddedFile
                out += EmbeddedFileInfo(
                    filename = filename,
                    subtype = runCatching { ef.subtype }.getOrNull(),
                    size = runCatching { ef.length.toLong() }.getOrNull(),
                    creationDate = runCatching { ef.creationDate?.let { formatCal(it) } }.getOrNull(),
                    modDate = runCatching { ef.modDate?.let { formatCal(it) } }.getOrNull()
                )
            }
        }
        return out
    }

    // --- Signatures -------------------------------------------------------------------------------------------------

    private fun extractSignatures(doc: PDDocument): List<SignatureInfo> {
        val sigs: List<PDSignature> = doc.signatureDictionaries
        return sigs.map { sig ->
            SignatureInfo(
                name = runCatching { sig.name }.getOrNull(),
                subFilter = runCatching { sig.subFilter }.getOrNull(),
                signDate = runCatching { sig.signDate?.let { formatCal(it) } }.getOrNull(),
                filter = runCatching { sig.filter }.getOrNull(),
                reason = runCatching { sig.reason }.getOrNull(),
                location = runCatching { sig.location }.getOrNull(),
                contactInfo = runCatching { sig.contactInfo }.getOrNull()
            )
        }
    }

    // --- Helpers ----------------------------------------------------------------------------------------------------

    /** PDPage → index 맵 (동일성 기준) */
    private fun buildPageIndexMap(doc: PDDocument): Map<PDPage, Int> {
        val map = LinkedHashMap<PDPage, Int>()
        val pages = doc.documentCatalog.pages
        for ((idx, page) in pages.withIndex()) {
            map[page] = idx
        }
        return map
    }
}

// === Data Models ===================================================================================================

data class PdfScanResult(
    val basic: BasicInfo,
    val security: SecurityInfo,
    val pages: List<PageInfo>,
    val annotations: List<PageAnnotations>,
    val acroForm: AcroFormInfo?,
    val outline: List<OutlineItemInfo>,
    val attachments: List<EmbeddedFileInfo>,
    val signatures: List<SignatureInfo>,
    val hasStructureTree: Boolean
)

data class BasicInfo(
    val pdfVersion: Float,
    val pageCount: Int,
    val title: String?,
    val author: String?,
    val subject: String?,
    val keywords: String?,
    val creator: String?,
    val producer: String?,
    val created: String?,
    val modified: String?
)

data class SecurityInfo(
    val isEncrypted: Boolean,
    val canAssembleDocument: Boolean,
    val canExtractForAccessibility: Boolean,
    val canExtractContent: Boolean,
    val canFillInForm: Boolean,
    val canModify: Boolean,
    val canModifyAnnotations: Boolean,
    val canPrint: Boolean,
    val canPrintDegraded: Boolean
)

data class PageInfo(
    val index: Int,
    val rotation: Int,
    val mediaBox: Box?,
    val cropBox: Box?,
    val bleedBox: Box?,
    val trimBox: Box?,
    val artBox: Box?,
    val resourceFonts: List<FontInfo>,
    val resourceXObjects: List<XObjectInfo>
)

data class Box(val x: Float, val y: Float, val w: Float, val h: Float)
data class FontInfo(val name: String, val baseName: String?, val subtype: String?)
data class XObjectInfo(
    val name: String, val kind: String,           // Image | FormXObject | 기타
    val width: Int?, val height: Int?, val bitsPerComponent: Int?
)

data class PageAnnotations(val pageIndex: Int, val annotations: List<AnnotationInfo>)
data class AnnotationInfo(
    val subType: String?, val flags: Int, val pageIndex: Int, val rect: Box?, val isWidget: Boolean
)

data class AcroFormInfo(
    val needAppearances: Boolean, val sigFlags: Int?,          // 일부 버전에만 존재. 없으면 null.
    val signaturesCount: Int,    // 문서 내 서명 개수 요약
    val fields: List<FieldInfo>
)

data class WidgetRect(val pageIndex: Int, val rect: Box?)
data class CommonFieldInfo(
    val name: String?,             // fullyQualifiedName
    val altName: String?,          // alternateFieldName
    val partialName: String?,
    val isRequired: Boolean,
    val value: String?,            // valueAsString
    val widgets: List<WidgetRect>
)

sealed class FieldInfo {
    data class CheckBox(
        val common: CommonFieldInfo, val onValue: String?, val checked: Boolean?
    ) : FieldInfo()

    data class RadioButton(
        val common: CommonFieldInfo, val exportValues: List<String>?
    ) : FieldInfo()

    data class Text(
        val common: CommonFieldInfo,
        val multiline: Boolean?,
        val password: Boolean?,
        val richText: Boolean?,
        val maxLen: Int?
    ) : FieldInfo()

    data class Choice(
        val common: CommonFieldInfo, val options: List<String>?, val multiSelect: Boolean?
    ) : FieldInfo()

    data class Signature(
        val common: CommonFieldInfo, val hasSignature: Boolean?
    ) : FieldInfo()

    data class Other(
        val common: CommonFieldInfo, val type: String
    ) : FieldInfo()
}

data class OutlineItemInfo(
    val title: String, val pageIndex: Int?
)

data class EmbeddedFileInfo(
    val filename: String,
    val subtype: String?,
    val size: Long?,
    val creationDate: String?,
    val modDate: String?
)

data class SignatureInfo(
    val name: String?,
    val subFilter: String?,
    val signDate: String?,
    val filter: String?,
    val reason: String?,
    val location: String?,
    val contactInfo: String?
)
