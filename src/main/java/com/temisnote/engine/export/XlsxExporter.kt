package com.temisnote.engine.export

import android.content.Context
import com.temisnote.data.local.entity.Document
import com.temisnote.data.model.SpreadsheetData
import com.temisnote.engine.spreadsheet.SpreadsheetEngine
import org.apache.poi.ss.usermodel.*
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class XlsxExporter @Inject constructor(private val context: Context) {
    
    suspend fun exportSpreadsheet(document: Document, data: SpreadsheetData): Result<File> {
        return try {
            val workbook = XSSFWorkbook()
            val sheet = workbook.createSheet(document.title)
            
            val headerRow = sheet.createRow(0)
            for (col in 0 until data.columns) {
                val cell = headerRow.createCell(col)
                cell.setCellValue(SpreadsheetEngine().getColumnName(col))
                val style = workbook.createCellStyle()
                style.fillForegroundColor = IndexedColors.GREY_25_PERCENT.index
                style.fillPattern = FillPatternType.SOLID_FOREGROUND
                cell.cellStyle = style
            }
            
            for (row in 0 until data.rows) {
                val dataRow = sheet.createRow(row + 1)
                for (col in 0 until data.columns) {
                    val cell = dataRow.createCell(col)
                    val cellData = data.getCellData(row, col)
                    if (cellData != null) {
                        when (cellData.type) {
                            com.temisnote.data.model.CellType.NUMBER -> cell.setCellValue(cellData.value.toDoubleOrNull() ?: 0.0)
                            com.temisnote.data.model.CellType.FORMULA -> cell.cellFormula = cellData.formula ?: ""
                            else -> cell.setCellValue(cellData.value)
                        }
                    }
                }
            }
            
            for (col in 0 until data.columns) {
                sheet.autoSizeColumn(col)
            }
            
            val outputDir = File(context.filesDir, "exports")
            if (!outputDir.exists()) outputDir.mkdirs()
            val file = File(outputDir, "${sanitizeFilename(document.title)}.xlsx")
            FileOutputStream(file).use { fos ->
                workbook.write(fos)
            }
            workbook.close()
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun sanitizeFilename(name: String): String {
        return name.replace(Regex("[^a-zA-Z0-9_-]"), "_")
    }
}