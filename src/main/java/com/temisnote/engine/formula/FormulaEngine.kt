package com.temisnote.engine.formula

import com.temisnote.engine.spreadsheet.SpreadsheetEngine

sealed class FormulaNode {
    data class Number(val value: Double) : FormulaNode()
    data class CellReference(val ref: String) : FormulaNode()
    data class Range(val range: String) : FormulaNode()
    data class BinaryOperation(val left: FormulaNode, val operator: String, val right: FormulaNode) : FormulaNode()
    data class Function(val name: String, val arguments: List<FormulaNode>) : FormulaNode()
    data class Percentage(val value: FormulaNode) : FormulaNode()
}

sealed class ErrorValue(val message: String) {
    object INVALID_FORMULA : ErrorValue("Invalid formula")
    object DIVISION_BY_ZERO : ErrorValue("Division by zero")
    object UNKNOWN_FUNCTION : ErrorValue("Unknown function")
    object CELL_ERROR : ErrorValue("Cell error")
}

class FormulaEngine {
    private val parser = FormulaParser()
    
    fun evaluate(formula: String, context: CalculationContext): Any {
        return try {
            val parsed = parser.parse(formula.trimStart('='))
            evaluateNode(parsed, context)
        } catch (e: Exception) {
            ErrorValue.INVALID_FORMULA
        }
    }
    
    private fun evaluateNode(node: FormulaNode, context: CalculationContext): Any {
        return when (node) {
            is FormulaNode.Number -> node.value
            is FormulaNode.CellReference -> context.getCellValue(node.ref)
            is FormulaNode.Range -> context.getRangeValues(node.range)
            is FormulaNode.BinaryOperation -> {
                val left = evaluateNode(node.left, context)
                val right = evaluateNode(node.right, context)
                performOperation(node.operator, left, right)
            }
            is FormulaNode.Function -> {
                val args = node.arguments.map { evaluateNode(it, context) }
                executeFunction(node.name, args)
            }
            is FormulaNode.Percentage -> {
                val value = evaluateNode(node.value, context)
                if (value is Double) value / 100.0 else ErrorValue.INVALID_FORMULA
            }
        }
    }
    
    private fun performOperation(operator: String, left: Any, right: Any): Any {
        if (left is ErrorValue) return left
        if (right is ErrorValue) return right
        
        val l = (left as? Double) ?: (left as? Int)?.toDouble() ?: return ErrorValue.INVALID_FORMULA
        val r = (right as? Double) ?: (right as? Int)?.toDouble() ?: return ErrorValue.INVALID_FORMULA
        
        return when (operator) {
            "+" -> l + r
            "-" -> l - r
            "*" -> l * r
            "/" -> if (r != 0.0) l / r else ErrorValue.DIVISION_BY_ZERO
            "%" -> l % r
            "^" -> Math.pow(l, r)
            else -> ErrorValue.INVALID_FORMULA
        }
    }
    
    private fun executeFunction(name: String, args: List<Any>): Any {
        return when (name.uppercase()) {
            "SUM" -> {
                val numbers = flattenNumbers(args)
                numbers.sum()
            }
            "SUBTOTAL" -> {
                val numbers = flattenNumbers(args)
                numbers.sum()
            }
            "AVERAGE" -> {
                val numbers = flattenNumbers(args)
                if (numbers.isEmpty()) 0.0 else numbers.average()
            }
            "MIN" -> {
                val numbers = flattenNumbers(args)
                numbers.minOrNull() ?: 0.0
            }
            "MAX" -> {
                val numbers = flattenNumbers(args)
                numbers.maxOrNull() ?: 0.0
            }
            "COUNT" -> {
                val numbers = flattenNumbers(args)
                numbers.size.toDouble()
            }
            "IF" -> {
                if (args.size >= 3) {
                    val condition = args[0] as? Boolean ?: false
                    if (condition) args[1] else args[2]
                } else ErrorValue.INVALID_FORMULA
            }
            "ROUND" -> {
                if (args.isNotEmpty()) {
                    val value = args[0] as? Double ?: return ErrorValue.INVALID_FORMULA
                    val digits = (args.getOrNull(1) as? Double)?.toInt() ?: 0
                    Math.round(value * Math.pow(10.0, digits.toDouble())) / Math.pow(10.0, digits.toDouble())
                } else ErrorValue.INVALID_FORMULA
            }
            "UPPER" -> {
                args.firstOrNull()?.toString()?.uppercase() ?: ErrorValue.INVALID_FORMULA
            }
            "LOWER" -> {
                args.firstOrNull()?.toString()?.lowercase() ?: ErrorValue.INVALID_FORMULA
            }
            "CONCATENATE", "CONCAT" -> {
                args.joinToString("") { it.toString() }
            }
            else -> ErrorValue.UNKNOWN_FUNCTION
        }
    }
    
    private fun flattenNumbers(args: List<Any>): List<Double> {
        return args.flatMap { arg ->
            when (arg) {
                is Double -> listOf(arg)
                is Int -> listOf(arg.toDouble())
                is List<*> -> arg.filterIsInstance<Double>()
                else -> emptyList()
            }
        }
    }
}

class CalculationContext(private val spreadsheet: SpreadsheetEngine) {
    fun getCellValue(ref: String): Any {
        val cellId = parseCellRef(ref)
        val value = spreadsheet.getCellRawValue(cellId.first, cellId.second)
        return value?.toDoubleOrNull() ?: value ?: 0.0
    }
    
    fun getRangeValues(range: String): List<Any> {
        val (start, end) = parseRange(range)
        val values = mutableListOf<Any>()
        for (row in start.second..end.second) {
            for (col in start.first..end.first) {
                val cellValue = spreadsheet.getCellRawValue(col, row)
                if (cellValue != null) {
                    values.add(cellValue.toDoubleOrNull() ?: cellValue)
                }
            }
        }
        return values
    }
    
    private fun parseCellRef(ref: String): Pair<Int, Int> {
        val colName = ref.takeWhile { it.isLetter() }
        val rowNum = ref.dropWhile { it.isLetter() }.toInt() - 1
        val colIndex = columnNameToIndex(colName)
        return Pair(colIndex, rowNum)
    }
    
    private fun parseRange(range: String): Pair<Pair<Int, Int>, Pair<Int, Int>> {
        val parts = range.split(":")
        return Pair(parseCellRef(parts[0]), parseCellRef(parts[1]))
    }
    
    private fun columnNameToIndex(name: String): Int {
        var result = 0
        for (char in name) {
            result = result * 26 + (char - 'A' + 1)
        }
        return result - 1
    }
}