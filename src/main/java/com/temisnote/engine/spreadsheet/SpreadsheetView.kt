package com.temisnote.engine.spreadsheet

import android.content.Context
import android.graphics.Color
import android.text.InputType
import android.util.AttributeSet
import android.view.Gravity
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AlertDialog

class SpreadsheetView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    var isAccountingMode: Boolean = false
) : ScrollView(context, attrs, defStyleAttr) {
    
    private val tableLayout = TableLayout(context)
    private var selectedRow = -1
    private var selectedCol = -1
    private var engine = SpreadsheetEngine()
    
    init {
        setupTable()
    }
    
    private fun setupTable() {
        val horizontalScroll = HorizontalScrollView(context)
        val verticalScroll = ScrollView(context)
        val container = LinearLayout(context)
        container.orientation = LinearLayout.VERTICAL
        container.addView(createHeaderRow())
        container.addView(tableLayout)
        verticalScroll.addView(container)
        horizontalScroll.addView(verticalScroll)
        addView(horizontalScroll)
        rebuildTable()
    }
    
    private fun createHeaderRow(): TableRow {
        val headerRow = TableRow(context)
        headerRow.addView(createCellView("", true))
        for (col in 0 until engine.columnCount) {
            headerRow.addView(createCellView(engine.getColumnName(col), true))
        }
        return headerRow
    }
    
    private fun rebuildTable() {
        tableLayout.removeAllViews()
        for (row in 0 until engine.rowCount) {
            val tableRow = TableRow(context)
            tableRow.addView(createCellView((row + 1).toString(), true))
            for (col in 0 until engine.columnCount) {
                val cellView = createCellView(engine.getCellDisplayValue(row, col), false, row, col)
                tableRow.addView(cellView)
            }
            tableLayout.addView(tableRow)
        }
    }
    
    private fun createCellView(text: String, isHeader: Boolean, row: Int = -1, col: Int = -1): TextView {
        val cell = TextView(context)
        cell.text = text
        cell.gravity = Gravity.CENTER
        cell.setPadding(8, 8, 8, 8)
        cell.setBackgroundColor(if (isHeader) Color.LTGRAY else Color.WHITE)
        cell.setTextColor(Color.BLACK)
        cell.textSize = if (isHeader) 12f else 14f
        cell.layoutParams = TableRow.LayoutParams(
            if (isHeader) 60 else 120,
            TableRow.LayoutParams.WRAP_CONTENT
        )
        if (!isHeader) {
            cell.setOnClickListener {
                selectedRow = row
                selectedCol = col
                editCell(row, col)
            }
        }
        return cell
    }
    
    private fun editCell(row: Int, col: Int) {
        val dialog = EditText(context)
        dialog.setText(engine.getCellRawValue(row, col) ?: "")
        dialog.inputType = InputType.TYPE_CLASS_TEXT
        dialog.hint = "Enter value or formula (=SUM(...))"
        
        AlertDialog.Builder(context)
            .setTitle("Edit Cell ${engine.getColumnName(col)}${row + 1}")
            .setView(dialog)
            .setPositiveButton("OK") { _, _ ->
                val input = dialog.text.toString()
                engine.setCell(row, col, input)
                rebuildTable()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    fun enterFormula(formula: String) {
        if (selectedRow >= 0 && selectedCol >= 0) {
            engine.setCell(selectedRow, selectedCol, formula)
            rebuildTable()
        }
    }
    
    fun addRow() {
        engine.addRow()
        rebuildTable()
    }
    
    fun deleteRow() {
        if (selectedRow >= 0) {
            engine.deleteRow(selectedRow)
            rebuildTable()
        }
    }
    
    fun addColumn() {
        engine.addColumn()
        rebuildTable()
    }
    
    fun deleteColumn() {
        if (selectedCol >= 0) {
            engine.deleteColumn(selectedCol)
            rebuildTable()
        }
    }
    
    fun getEngine(): SpreadsheetEngine = engine
}