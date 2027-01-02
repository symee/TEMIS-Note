package com.temisnote.engine.export

import android.content.Context
import com.temisnote.data.local.entity.Document
import org.apache.poi.xwpf.usermodel.*
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocxExporter @Inject constructor(private val context: Context) {
    
    suspend fun exportDocument(document: Document, content: String): Result<File> {
        return try {
            val xwpfDocument = XWPFDocument()
            
            val titleParagraph = xwpfDocument.createParagraph()
            titleParagraph.alignment = ParagraphAlignment.CENTER
            val titleRun = titleParagraph.createRun()
            titleRun.text = document.title
            titleRun.isBold = true
            titleRun.fontSize = 24
            
            val dateParagraph = xwpfDocument.createParagraph()
            dateParagraph.alignment = ParagraphAlignment.RIGHT
            val dateRun = dateParagraph.createRun()
            dateRun.text = "Created: ${formatDate(document.createdAt)}"
            dateRun.fontSize = 10
            dateRun.setTextColor("888888")
            
            val contentParagraph = xwpfDocument.createParagraph()
            val contentRun = contentParagraph.createRun()
            contentRun.text = content
            contentRun.fontSize = 12
            
            val outputDir = File(context.filesDir, "exports")
            if (!outputDir.exists()) outputDir.mkdirs()
            val file = File(outputDir, "${sanitizeFilename(document.title)}.docx")
            FileOutputStream(file).use { fos ->
                xwpfDocument.write(fos)
            }
            xwpfDocument.close()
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