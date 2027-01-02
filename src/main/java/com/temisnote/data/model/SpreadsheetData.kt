package com.temisnote.data.model

import android.graphics.Color

data class SpreadsheetData(
    val rows: Int = 20,
    val columns: Int = 10,
    val cells: MutableMap<String, CellData> = mutableMapOf()
) {
    fun getCellData(row: Int, col: Int): CellData? {
        return cells["${getColumnName(col)}:${row + 1}"]
    }
    
    fun setCellData(row: Int, col: Int, data: CellData) {
        cells["${getColumnName(col)}:${row + 1}"] = data
    }
    
    fun getColumnName(index: Int): String {
        var result = ""
        var current = index
        while (current >= 0) {
            val remainder = current % 26
            result = ('A' + remainder) + result
            current = current / 26 - 1
        }
        return result
    }
}

data class CellData(
    val value: String = "",
    val formula: String? = null,
    val type: CellType = CellType.TEXT,
    val format: CellFormat = CellFormat()
)

enum class CellType {
    TEXT, NUMBER, CURRENCY, PERCENTAGE, DATE, FORMULA
}

data class CellFormat(
    val bold: Boolean = false,
    val italic: Boolean = false,
    val alignment: TextAlignment = TextAlignment.LEFT,
    val backgroundColor: Int = Color.WHITE,
    val textColor: Int = Color.BLACK,
    val fontSize: Float = 14f
)

enum class TextAlignment {
    LEFT, CENTER, RIGHT
}