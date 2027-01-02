package com.temisnote.engine.export

import android.content.Context
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.properties.TextAlignment
import com.temisnote.data.local.entity.Document
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PdfExporter @Inject constructor(private val context: Context) {
    
    suspend fun exportDocument(document: Document, content: String): Result<File> {
        return try {
            val outputDir = File(context.filesDir, "exports")
            if (!outputDir.exists()) outputDir.mkdirs()
            val file = File(outputDir, "${sanitizeFilename(document.title)}.pdf")
            
            val pdfDocument = PdfDocument(PdfWriter(file))
            val doc = Document(pdfDocument)
            
            val title = Paragraph(document.title)
                .setFontSize(24)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
            doc.add(title)
            
            val date = Paragraph("Created: ${formatDate(document.createdAt)}")
                .setFontSize(10)
                .setFontColor(ColorConstants.GRAY)
                .setTextAlignment(TextAlignment.RIGHT)
            doc.add(date)
            
            doc.add(Paragraph("\n"))
            
            val contentParagraph = Paragraph(content).setFontSize(12)
            doc.add(contentParagraph)
            
            doc.close()
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun formatDate(timestamp: Long): String {
        return SimpleDateFormat("MMMM d, yyyy h:mm a", Locale.getDefault()).format(Date(timestamp))
    }
    
    private fun sanitizeFilename(name: String): String {
        return name.replace(Regex("[^a-zA-Z0-9_-]"), "_")
    }
}