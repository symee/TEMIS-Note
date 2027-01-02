package com.temisnote.engine.formula

class FormulaParser {
    private var pos = 0
    private lateinit var tokens: List<Token>
    
    fun parse(formula: String): FormulaNode {
        tokens = tokenize(formula)
        pos = 0
        val node = parseExpression()
        if (pos < tokens.size) {
            throw IllegalArgumentException("Unexpected token at position $pos")
        }
        return node
    }
    
    private fun parseExpression(): FormulaNode {
        var left = parseTerm()
        while (pos < tokens.size) {
            val token = tokens[pos]
            if (token is Token.Operator && token.value in listOf("+", "-")) {
                pos++
                val right = parseTerm()
                left = FormulaNode.BinaryOperation(left, token.value, right)
            } else {
                break
            }
        }
        return left
    }
    
    private fun parseTerm(): FormulaNode {
        var left = parseFactor()
        while (pos < tokens.size) {
            val token = tokens[pos]
            if (token is Token.Operator && token.value in listOf("*", "/")) {
                pos++
                val right = parseFactor()
                left = FormulaNode.BinaryOperation(left, token.value, right)
            } else {
                break
            }
        }
        return left
    }
    
    private fun parseFactor(): FormulaNode {
        if (pos >= tokens.size) throw IllegalArgumentException("Unexpected end of formula")
        
        when (val token = tokens[pos]) {
            is Token.Number -> {
                pos++
                return FormulaNode.Number(token.value)
            }
            is Token.CellRef -> {
                pos++
                return FormulaNode.CellReference(token.value)
            }
            is Token.Range -> {
                pos++
                return FormulaNode.Range(token.value)
            }
            is Token.Function -> {
                pos++
                if (pos >= tokens.size || tokens[pos] != Token.Operator("(")) {
                    throw IllegalArgumentException("Expected '(' after function name")
                }
                pos++ // skip '('
                val args = mutableListOf<FormulaNode>()
                if (pos < tokens.size && tokens[pos] != Token.Operator(")")) {
                    args.add(parseExpression())
                    while (pos < tokens.size && tokens[pos] == Token.Operator(",")) {
                        pos++ // skip ','
                        args.add(parseExpression())
                    }
                }
                if (pos >= tokens.size || tokens[pos] != Token.Operator(")")) {
                    throw IllegalArgumentException("Expected ')'")
                }
                pos++ // skip ')'
                return FormulaNode.Function(token.value, args)
            }
            is Token.Operator -> {
                when (token.value) {
                    "(" -> {
                        pos++
                        val expr = parseExpression()
                        if (pos >= tokens.size || tokens[pos] != Token.Operator(")")) {
                            throw IllegalArgumentException("Expected ')'")
                        }
                        pos++
                        return expr
                    }
                    "+" -> {
                        pos++
                        val factor = parseFactor()
                        if (factor is FormulaNode.Number) {
                            return factor
                        }
                        throw IllegalArgumentException("Unary plus only supported on numbers")
                    }
                    "-" -> {
                        pos++
                        val factor = parseFactor()
                        if (factor is FormulaNode.Number) {
                            return FormulaNode.Number(-factor.value)
                        }
                        throw IllegalArgumentException("Unary minus only supported on numbers")
                    }
                    else -> throw IllegalArgumentException("Unexpected operator ${token.value}")
                }
            }
            else -> throw IllegalArgumentException("Unexpected token")
        }
    }
    
    private fun tokenize(formula: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < formula.length) {
            val c = formula[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    var j = i
                    while (j < formula.length && (formula[j].isDigit() || formula[j] == '.')) j++
                    val numStr = formula.substring(i, j)
                    tokens.add(Token.Number(numStr.toDouble()))
                    i = j
                }
                c.isLetter() -> {
                    var j = i
                    while (j < formula.length && formula[j].isLetter()) j++
                    val word = formula.substring(i, j)
                    if (j < formula.length && formula[j] == '(') {
                        tokens.add(Token.Function(word))
                        i = j
                    } else {
                        var k = j
                        while (k < formula.length && formula[k].isDigit()) k++
                        if (k < formula.length && formula[k] == ':') {
                            var l = k + 1
                            while (l < formula.length && formula[l].isLetter()) l++
                            var m = l
                            while (m < formula.length && formula[m].isDigit()) m++
                            val rangeStr = formula.substring(i, m)
                            tokens.add(Token.Range(rangeStr))
                            i = m
                        } else if (k > j) {
                            val cellRef = formula.substring(i, k)
                            tokens.add(Token.CellRef(cellRef))
                            i = k
                        } else {
                            tokens.add(Token.Function(word))
                            i = j
                        }
                    }
                }
                c in "+-*/%^()," -> {
                    tokens.add(Token.Operator(c.toString()))
                    i++
                }
                else -> {
                    throw IllegalArgumentException("Invalid character '$c' at position $i")
                }
            }
        }
        return tokens
    }
}

sealed class Token {
    data class Number(val value: Double) : Token()
    data class CellRef(val value: String) : Token()
    data class Range(val value: String) : Token()
    data class Function(val value: String) : Token()
    data class Operator(val value: String) : Token()
}