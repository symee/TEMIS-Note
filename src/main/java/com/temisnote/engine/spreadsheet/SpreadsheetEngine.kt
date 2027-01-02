package com.temisnote.engine.spreadsheet

import com.temisnote.data.model.CellData
import com.temisnote.data.model.CellType
import com.temisnote.engine.formula.CalculationContext
import com.temisnote.engine.formula.FormulaEngine

class SpreadsheetEngine(
    initialRows: Int = 20,
    initialColumns: Int = 10
) {
    var rowCount = initialRows
        private set
    var columnCount = initialColumns
        private set
    private val cells = mutableMapOf<String, CellData>()
    private val formulaEngine = FormulaEngine()
    
    fun setCell(row: Int, col: Int, value: String, isFormula: Boolean = false) {
        val cellId = getCellId(row, col)
        val cellData = if (isFormula || value.startsWith("=")) {
            CellData(value = value, formula = value, type = CellType.FORMULA)
        } else {
            CellData(value = value, type = inferType(value))
        }
        cells[cellId] = cellData
    }
    
    fun getCellDisplayValue(row: Int, col: Int): String {
        val cellData = cells[getCellId(row, col)] ?: return ""
        if (cellData.type == CellType.FORMULA && cellData.formula != null) {
            return evaluateFormula(cellData.formula)
        }
        return cellData.value
    }
    
    fun getCellRawValue(row: Int, col: Int): String? {
        return cells[getCellId(row, col)]?.value
    }
    
    fun evaluateFormula(formula: String): String {
        val context = CalculationContext(this)
        val result = formulaEngine.evaluate(formula, context)
        return when (result) {
            is Double -> if (result == result.toLong().toDouble()) result.toLong().toString() else result.toString()
            is Int -> result.toString()
            is String -> result
            is com.temisnote.engine.formula.ErrorValue -> "#ERROR: ${result.message}"
            else -> result.toString()
        }
    }
    
    fun addRow() {
        rowCount++
    }
    
    fun deleteRow(rowIndex: Int) {
        val toRemove = cells.keys.filter { key ->
            val parts = key.split(":")
            parts.getOrNull(1)?.toIntOrNull() == rowIndex + 1
        }
        toRemove.forEach { cells.remove(it) }
        
        val toShift = cells.filter { (key, _) ->
            val parts = key.split(":")
            (parts.getOrNull(1)?.toIntOrNull() ?: 0) > rowIndex + 1
        }
        toShift.forEach { (key, value) ->
            val parts = key.split(":")
            val newRow = parts[1].toInt() - 1
            cells["${parts[0]}:$newRow"] = value
            cells.remove(key)
        }
        rowCount--
    }
    
    fun addColumn() {
        columnCount++
    }
    
    fun deleteColumn(colIndex: Int) {
        val colName = getColumnName(colIndex)
        val toRemove = cells.keys.filter { key -> key.startsWith("$colName:") }
        toRemove.forEach { cells.remove(it) }
        
        for (col in colIndex until columnCount - 1) {
            val currentName = getColumnName(col)
            val nextName = getColumnName(col + 1)
            val keysToMove = cells.keys.filter { it.startsWith("$nextName:") }
            keysToMove.forEach { key ->
                val rowPart = key.substringAfter(":")
                cells["$currentName:$rowPart"] = cells[key]!!
                cells.remove(key)
            }
        }
        columnCount--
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
    
    fun getColumnIndex(name: String): Int {
        var result = 0
        for (char in name) {
            result = result * 26 + (char - 'A' + 1)
        }
        return result - 1
    }
    
    fun getCellId(row: Int, col: Int): String {
        return "${getColumnName(col)}:${row + 1}"
    }
    
    fun getAllCells(): Map<String, CellData> = cells.toMap()
    
    fun toSpreadsheetData(): com.temisnote.data.model.SpreadsheetData {
        val data = com.temisnote.data.model.SpreadsheetData(rowCount, columnCount)
        cells.forEach { (key, value) -> data.cells[key] = value }
        return data
    }
    
    companion object {
        fun fromSpreadsheetData(data: com.temisnote.data.model.SpreadsheetData): SpreadsheetEngine {
            val engine = SpreadsheetEngine(data.rows, data.columns)
            data.cells.forEach { (key, value) -> engine.cells[key] = value }
            return engine
        }
    }
    
    private fun inferType(value: String): CellType {
        return when {
            value.toDoubleOrNull() != null -> CellType.NUMBER
            value.startsWith("=") -> CellType.FORMULA
            value.contains("%") -> CellType.PERCENTAGE
            value.contains("$") || value.contains("€") || value.contains("£") || value.contains("₦") -> CellType.CURRENCY
            else -> CellType.TEXT
        }
    }
}