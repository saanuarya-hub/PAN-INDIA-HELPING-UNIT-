package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.EnquiryRecord
import com.example.data.model.MarketplaceProduct
import com.example.data.model.MemberRegistration
import com.example.data.model.VillageMotherGroup
import com.example.data.model.VmgMeeting
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object CardAndExportManager {

    private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun renderMemberIdCardBitmap(context: Context, member: MemberRegistration): Bitmap {
        val width = 1080
        val height = 660
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background card
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Saffron top band & Green bottom band (Tricolor institutional border)
        val saffronPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#8D4B00") }
        val greenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#006D30") }
        canvas.drawRect(0f, 0f, width.toFloat(), 118f, saffronPaint)
        canvas.drawRect(0f, height - 56f, width.toFloat(), height.toFloat(), greenPaint)

        // Official PIHU logo
        val logoBmp = BitmapFactory.decodeResource(context.resources, R.drawable.pihu_logo)
        if (logoBmp != null) {
            val logoRect = Rect(28, 16, 114, 102)
            canvas.drawBitmap(logoBmp, null, logoRect, null)
        }

        // Header Text
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFDCC3")
            textSize = 20f
        }
        canvas.drawText("PIHU – PAN INDIA HELPING UNIT", 136f, 54f, titlePaint)
        canvas.drawText("Digital Community Member Card (Concept-Stage Initiative)", 136f, 88f, subHeaderPaint)

        // Member ID & Doc ID pill
        val idLabel = member.memberId.ifBlank { "PENDING-VERIFICATION" }
        val docId = member.id.ifBlank { idLabel }
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (member.status == "APPROVED") Color.parseColor("#E6F4EA") else Color.parseColor("#FFF3E0")
        }
        canvas.drawRoundRect(RectF(36f, 140f, 730f, 194f), 14f, 14f, pillPaint)
        val idTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (member.status == "APPROVED") Color.parseColor("#006D30") else Color.parseColor("#8D4B00")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("ID: $idLabel  •  Doc: ${docId.take(12)}", 54f, 176f, idTextPaint)

        // Member details
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4B554E")
            textSize = 22f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111C2D")
            textSize = 25f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        var y = 242f
        fun drawRow(label: String, value: String) {
            canvas.drawText(label, 38f, y, labelPaint)
            canvas.drawText(value.take(36), 230f, y, valuePaint)
            y += 46f
        }

        drawRow("Name:", member.fullName)
        drawRow("S/o / W/o:", member.guardianName)
        drawRow("Category:", member.membershipCategory)
        drawRow("SHG:", member.shgName ?: "Individual / Community")
        drawRow("Village / Block:", "${member.village}, ${member.block}")
        drawRow("District / State:", "${member.district}, ${member.state} - ${member.pinCode}")
        drawRow("Mobile / Status:", "${member.mobile} • ${member.status}")

        // QR Code generated from unique Firestore document ID
        val qrBmp = QrCodeGenerator.generateQrBitmap(docId, 260)
        canvas.drawBitmap(qrBmp, 770f, 155f, null)

        val qrCaption = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4B554E")
            textSize = 18f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Doc ID QR Verification", 900f, 442f, qrCaption)
        canvas.drawText("Contact: +91 9308686273", 900f, 470f, qrCaption)

        // Footer disclaimer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 19f
        }
        canvas.drawText(
            "Note: Community initiative card (pre-registration stage); not a government or legal NGO certificate.",
            32f,
            height - 20f,
            footerPaint
        )

        return bitmap
    }

    fun printMemberIdCard(context: Context, member: MemberRegistration): Result<Unit> = runCatching {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: error("Print service unavailable on this device")
        val cardBitmap = renderMemberIdCardBitmap(context, member)
        val jobName = "PIHU_Member_Card_${member.memberId.ifBlank { member.id }}"

        val adapter = object : PrintDocumentAdapter() {
            private var attributes: PrintAttributes? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                attributes = newAttributes
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val attrs = attributes ?: PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .build()
                val pdf = PrintedPdfDocument(context, attrs)
                try {
                    val page = pdf.startPage(0)
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onWriteCancelled()
                        return
                    }
                    val pageCanvas = page.canvas
                    val margin = 36f
                    val availableWidth = pageCanvas.width - margin * 2f
                    val scale = availableWidth / cardBitmap.width.toFloat()
                    val destHeight = cardBitmap.height * scale
                    val destRect = RectF(margin, margin, margin + availableWidth, margin + destHeight)
                    pageCanvas.drawBitmap(cardBitmap, null, destRect, null)
                    pdf.finishPage(page)
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        pdf.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage ?: "Failed to write PDF")
                } finally {
                    pdf.close()
                }
            }
        }

        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    fun exportAndShareMemberIdCard(context: Context, member: MemberRegistration): Result<File> =
        runCatching {
            val bitmap = renderMemberIdCardBitmap(context, member)
            val idLabel = member.memberId.ifBlank { member.id.ifBlank { "PENDING-VERIFICATION" } }
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = idLabel.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val outFile = File(dir, "PIHU_ID_$safeName.png")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            shareFile(context, outFile, "image/png", "PIHU Digital Member ID Card - ${member.fullName}")
            outFile
        }

    fun exportAndShareSixSheetWorkbook(
        context: Context,
        members: List<MemberRegistration>,
        vmgs: List<VillageMotherGroup>,
        meetings: List<VmgMeeting>,
        products: List<MarketplaceProduct>,
        enquiries: List<EnquiryRecord>
    ): Result<File> = runCatching {
        val sheets = listOf(
            "Member Database" to buildMemberRows(members),
            "Village Mother Group Database" to buildVmgRows(vmgs),
            "Group Membership" to buildGroupMembershipRows(vmgs),
            "Meeting and Attendance Records" to buildMeetingRows(vmgs, meetings),
            "Product and Entrepreneur DB" to buildProductRows(products),
            "Enquiry and Partnership" to buildEnquiryRows(enquiries)
        )

        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val outFile = File(dir, "PIHU_Central_Database_$stamp.xlsx")

        writeXlsxWorkbook(outFile, sheets)
        shareFile(
            context,
            outFile,
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "PIHU 6-Sheet Excel Export ($stamp)"
        )
        outFile
    }

    fun exportSingleCsv(
        context: Context,
        filePrefix: String,
        rows: List<List<String>>
    ): Result<File> = runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val outFile = File(dir, "${filePrefix}_$stamp.csv")
        val csvContent = rows.joinToString("\n") { row ->
            row.joinToString(",") { cell ->
                "\"${cell.replace("\"", "\"\"")}\""
            }
        }
        outFile.writeText(csvContent, Charsets.UTF_8)
        shareFile(context, outFile, "text/csv", "PIHU CSV Export - $filePrefix")
        outFile
    }

    fun buildMemberRows(members: List<MemberRegistration>): List<List<String>> {
        val header = listOf(
            "PIHU Member ID", "Status", "Full Name", "Father/Husband Name", "Gender", "DOB",
            "Mobile", "Email", "State", "District", "Block", "Gram Panchayat", "Village",
            "PIN Code", "Occupation", "SHG Name", "Category", "Skills & Interests",
            "Aadhaar Consent", "Bank Consent", "Approval Note"
        )
        val body = members.map {
            listOf(
                it.memberId.ifBlank { "PENDING" },
                it.status,
                it.fullName,
                it.guardianName,
                it.gender,
                it.dob,
                it.mobile,
                it.email.orEmpty(),
                it.state,
                it.district,
                it.block,
                it.panchayat,
                it.village,
                it.pinCode,
                it.occupation,
                it.shgName.orEmpty(),
                it.membershipCategory,
                it.skillsInterests,
                if (it.aadhaarConsent) "Yes (Last4: ${it.aadhaarLast4.orEmpty()})" else "No",
                if (it.bankDetailsConsent) "Yes" else "No",
                it.approvalNote.orEmpty()
            )
        }
        return listOf(header) + body
    }

    fun buildVmgRows(vmgs: List<VillageMotherGroup>): List<List<String>> {
        val header = listOf(
            "VMG ID", "Status", "Group Name", "Formation Date", "State", "District", "Block",
            "Panchayat", "Village", "Member Count", "President (Proposed)", "Secretary (Proposed)",
            "Treasurer (Proposed)", "Production Coord.", "Marketing Coord.", "Logistics Coord.",
            "Objectives", "Activities"
        )
        val body = vmgs.map {
            listOf(
                it.vmgCode.ifBlank { "PENDING" },
                it.status,
                it.groupName,
                it.formationDate,
                it.state,
                it.district,
                it.block,
                it.panchayat,
                it.village,
                it.memberCount.toString(),
                it.presidentName,
                it.secretaryName,
                it.treasurerName,
                it.productionCoordinator.orEmpty(),
                it.marketingCoordinator.orEmpty(),
                it.logisticsCoordinator.orEmpty(),
                it.objectives,
                it.activities
            )
        }
        return listOf(header) + body
    }

    fun buildGroupMembershipRows(vmgs: List<VillageMotherGroup>): List<List<String>> {
        val header = listOf("VMG ID", "Group Name", "Village", "Block", "Member Entry / Linked ID")
        val body = vmgs.flatMap { vmg ->
            if (vmg.memberSummary.isEmpty()) {
                listOf(listOf(vmg.vmgCode.ifBlank { "PENDING" }, vmg.groupName, vmg.village, vmg.block, "President: ${vmg.presidentName}"))
            } else {
                vmg.memberSummary.map { member ->
                    listOf(vmg.vmgCode.ifBlank { "PENDING" }, vmg.groupName, vmg.village, vmg.block, member)
                }
            }
        }
        return listOf(header) + body
    }

    fun buildMeetingRows(vmgs: List<VillageMotherGroup>, meetings: List<VmgMeeting>): List<List<String>> {
        val vmgMap = vmgs.associateBy { it.id }
        val header = listOf("VMG Name", "Meeting Date", "Agenda", "Attendee Count", "Attendees Note", "Minutes", "Resolutions")
        val body = meetings.map { m ->
            val vmgName = vmgMap[m.vmgId]?.groupName ?: m.vmgId
            listOf(vmgName, m.meetingDate, m.agenda, m.attendeeCount.toString(), m.attendeesNote, m.minutes, m.resolutions)
        }
        return listOf(header) + body
    }

    fun buildProductRows(products: List<MarketplaceProduct>): List<List<String>> {
        val header = listOf(
            "Product Name", "Category", "SHG / Seller", "Village", "District",
            "Price (INR)", "Unit", "Stock", "Requires FSSAI", "FSSAI Compliant",
            "Licence Info", "Approval Status"
        )
        val body = products.map {
            listOf(
                it.name,
                it.category,
                it.shgName,
                it.village,
                it.district,
                it.priceInr.toString(),
                it.unit,
                it.stock.toString(),
                it.requiresFssai.toString(),
                it.fssaiCompliant.toString(),
                it.licenceInfo,
                it.approvalStatus
            )
        }
        return listOf(header) + body
    }

    fun buildEnquiryRows(enquiries: List<EnquiryRecord>): List<List<String>> {
        val header = listOf("Type", "Sender Name", "Phone", "Email", "Subject", "Message", "Status", "Admin Reply")
        val body = enquiries.map {
            listOf(
                it.enquiryType,
                it.senderName,
                it.senderPhone,
                it.senderEmail.orEmpty(),
                it.subject,
                it.message,
                it.status,
                it.adminReply.orEmpty()
            )
        }
        return listOf(header) + body
    }

    // Minimal valid OpenXML .xlsx generator using inline strings (no external POI needed)
    private fun writeXlsxWorkbook(outFile: File, sheets: List<Pair<String, List<List<String>>>>) {
        ZipOutputStream(FileOutputStream(outFile)).use { zip ->
            fun addEntry(name: String, content: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            val sheetOverrides = sheets.indices.joinToString("\n") { i ->
                """<Override PartName="/xl/worksheets/sheet${i + 1}.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>"""
            }
            addEntry(
                "[Content_Types].xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  $sheetOverrides
</Types>"""
            )

            addEntry(
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
            )

            val sheetEntries = sheets.mapIndexed { idx, (name, _) ->
                val cleanName = escapeXml(name).take(31)
                """<sheet name="$cleanName" sheetId="${idx + 1}" r:id="rId${idx + 1}"/>"""
            }.joinToString("\n    ")

            addEntry(
                "xl/workbook.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    $sheetEntries
  </sheets>
</workbook>"""
            )

            val relEntries = sheets.indices.joinToString("\n  ") { idx ->
                """<Relationship Id="rId${idx + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet${idx + 1}.xml"/>"""
            }
            addEntry(
                "xl/_rels/workbook.xml.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  $relEntries
</Relationships>"""
            )

            sheets.forEachIndexed { idx, (_, rows) ->
                val rowsXml = rows.mapIndexed { rIdx, cols ->
                    val cellsXml = cols.mapIndexed { cIdx, value ->
                        val colRef = colName(cIdx) + (rIdx + 1)
                        """<c r="$colRef" t="inlineStr"><is><t>${escapeXml(value)}</t></is></c>"""
                    }.joinToString("")
                    """<row r="${rIdx + 1}">$cellsXml</row>"""
                }.joinToString("\n    ")

                addEntry(
                    "xl/worksheets/sheet${idx + 1}.xml",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetData>
    $rowsXml
  </sheetData>
</worksheet>"""
                )
            }
        }
    }

    private fun colName(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.insert(0, ('A' + (n % 26)))
            n = (n / 26) - 1
        }
        return sb.toString()
    }

    private fun escapeXml(input: String): String =
        input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
}
