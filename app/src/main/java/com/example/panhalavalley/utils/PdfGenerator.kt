package com.example.panhalavalley.utils

import android.content.Context
import android.os.Environment
import com.example.panhalavalley.models.Result
import com.example.panhalavalley.models.Fee
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object PdfGenerator {

    private const val SCHOOL_NAME = "PANHALA VALLEY SCHOOL"

    fun generateResultPdf(context: Context, studentName: String, results: List<Result>): String? {
        val fileName = "Result_${studentName.replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
        val filePath = getFilePath(context, fileName)

        try {
            val writer = PdfWriter(filePath)
            val pdfDoc = PdfDocument(writer)
            val document = Document(pdfDoc)

            // Header
            document.add(Paragraph(SCHOOL_NAME).setTextAlignment(TextAlignment.CENTER).setFontSize(22f))
            document.add(Paragraph("Academic Result Report").setTextAlignment(TextAlignment.CENTER).setFontSize(16f))
            document.add(Paragraph("Student: $studentName").setMarginTop(10f))
            document.add(Paragraph("Date: ${getCurrentDate()}"))

            // Table
            val table = Table(UnitValue.createPercentArray(floatArrayOf(3f, 2f, 2f)))
            table.useAllAvailableWidth()
            table.addHeaderCell(Cell().add(Paragraph("Subject")).setBackgroundColor(ColorConstants.LIGHT_GRAY))
            table.addHeaderCell(Cell().add(Paragraph("Marks Obtained")).setBackgroundColor(ColorConstants.LIGHT_GRAY))
            table.addHeaderCell(Cell().add(Paragraph("Total Marks")).setBackgroundColor(ColorConstants.LIGHT_GRAY))

            results.forEach { result ->
                table.addCell(Paragraph(result.subject))
                table.addCell(Paragraph(result.marksObtained.toString()))
                table.addCell(Paragraph(result.totalMarks.toString()))
            }

            document.add(table.setMarginTop(20f))
            document.close()
            return filePath
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun generateFeePdf(context: Context, studentName: String, fee: Fee): String? {
        val fileName = "Fee_Report_${studentName.replace(" ", "_")}.pdf"
        val filePath = getFilePath(context, fileName)

        try {
            val writer = PdfWriter(filePath)
            val pdfDoc = PdfDocument(writer)
            val document = Document(pdfDoc)

            document.add(Paragraph(SCHOOL_NAME).setTextAlignment(TextAlignment.CENTER).setFontSize(22f))
            document.add(Paragraph("Fee Statement").setTextAlignment(TextAlignment.CENTER).setFontSize(16f))
            document.add(Paragraph("Student: $studentName").setMarginTop(10f))
            document.add(Paragraph("Date Generated: ${getCurrentDate()}"))

            val table = Table(UnitValue.createPercentArray(floatArrayOf(3f, 2f)))
            table.useAllAvailableWidth()
            table.addCell(Cell().add(Paragraph("Description")))
            table.addCell(Cell().add(Paragraph("Amount ($)")))

            table.addCell(Paragraph("Total Fees"))
            table.addCell(Paragraph(fee.totalFees.toString()))

            table.addCell(Paragraph("Paid Amount"))
            table.addCell(Paragraph(fee.paidFees.toString()))

            table.addCell(Paragraph("Balance Pending"))
            table.addCell(Paragraph(fee.pendingFees.toString()).setFontColor(ColorConstants.RED))

            document.add(table.setMarginTop(20f))
            document.close()
            return filePath
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun getFilePath(context: Context, fileName: String): String {
        val folder = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "PanhalaValleyReports")
        if (!folder.exists()) folder.mkdirs()
        return File(folder, fileName).absolutePath
    }

    private fun getCurrentDate(): String {
        return SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date())
    }
}