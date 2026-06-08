package com.example.calculator

import kotlin.math.*

object CalculatorParser {
    fun evaluate(expression: String, isDegrees: Boolean = true): Double {
        if (expression.isBlank()) return 0.0
        val cleanExpr = preprocess(expression)
        return ExpressionEvaluator(cleanExpr, isDegrees).parse()
    }

    private fun preprocess(expr: String): String {
        var result = expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace(":", "/")
            .replace("%", "/100")
            .replace("π", PI.toString())
            .replace("e", E.toString())

        // Insert implicit multiplication: digits/constants before parenthesis or scientific functions
        // E.g. "2(3+4)" -> "2*(3+4)" or "5sin(30)" -> "5*sin(30)"
        result = result.replace(Regex("(\\d)(?=[a-zA-Z(√])"), "$1*")
        
        // E.g. "(3+4)2" -> "(3+4)*2" or "(3+4)(5)" -> "(3+4)*(5)"
        result = result.replace(Regex("(?<=\\))(?=[\\d(a-zA-Z√])"), "*")
        
        return result
    }
}

private class ExpressionEvaluator(private val str: String, private val isDegrees: Boolean) {
    private var pos = -1
    private var ch = 0

    private fun nextChar() {
        pos++
        ch = if (pos < str.length) str[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
        while (ch == ' '.code) {
            nextChar()
        }
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    fun parse(): Double {
        nextChar()
        val x = parseExpression()
        while (ch == ' '.code) nextChar()
        if (pos < str.length) {
            throw IllegalArgumentException("Karakter tidak dikenal: '" + ch.toChar() + "'")
        }
        return x
    }

    // Expression = Term | Expression `+` Term | Expression `-` Term
    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            if (eat('+'.code)) {
                x += parseTerm()
            } else if (eat('-'.code)) {
                x -= parseTerm()
            } else {
                return x
            }
        }
    }

    // Term = Factor | Term `*` Factor | Term `/` Factor
    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            if (eat('*'.code)) {
                x *= parseFactor()
            } else if (eat('/'.code)) {
                val next = parseFactor()
                if (abs(next) < 1e-15) {
                    throw ArithmeticException("Pembagian dengan nol tidak diperbolehkan")
                }
                x /= next
            } else {
                return x
            }
        }
    }

    // Factor = `+` Factor | `-` Factor | `(` Expression `)` | Number | Function Name Factor | Factor `^` Factor
    private fun parseFactor(): Double {
        if (eat('+'.code)) return parseFactor()
        if (eat('-'.code)) return -parseFactor()

        var x: Double
        val startPos = pos
        if (eat('('.code)) {
            x = parseExpression()
            if (!eat(')'.code)) {
                throw IllegalArgumentException("Kurung penutup ')' tidak ditemukan")
            }
        } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
            while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
                nextChar()
            }
            val numStr = str.substring(startPos, pos)
            x = numStr.toDoubleOrNull() ?: throw IllegalArgumentException("Format angka tidak valid: $numStr")
        } else if ((ch >= 'a'.code && ch <= 'z'.code) || ch == '√'.code) {
            if (ch == '√'.code) {
                nextChar()
                x = parseFactor()
                if (x < 0.0) {
                    throw ArithmeticException("Akar kuadrat dari bilangan negatif tidak valid")
                }
                x = sqrt(x)
            } else {
                while (ch >= 'a'.code && ch <= 'z'.code) {
                    nextChar()
                }
                val funcStr = str.substring(startPos, pos)
                // Consume argument factor
                x = parseFactor()
                x = when (funcStr) {
                    "sin" -> {
                        val angle = if (isDegrees) Math.toRadians(x) else x
                        sin(angle)
                    }
                    "cos" -> {
                        val angle = if (isDegrees) Math.toRadians(x) else x
                        cos(angle)
                    }
                    "tan" -> {
                        if (isDegrees) {
                            val modAngle = abs(x) % 180.0
                            if (abs(modAngle - 90.0) < 1e-9) {
                                throw ArithmeticException("tan($x°) tidak terdefinisi")
                            }
                            tan(Math.toRadians(x))
                        } else {
                            tan(x)
                        }
                    }
                    "log" -> {
                        if (x <= 0.0) throw ArithmeticException("log dari nilai ≤ 0 tidak valid")
                        log10(x)
                    }
                    "ln" -> {
                        if (x <= 0.0) throw ArithmeticException("ln dari nilai ≤ 0 tidak valid")
                        ln(x)
                    }
                    else -> throw IllegalArgumentException("Fungsi tidak dikenal: $funcStr")
                }
            }
        } else {
            throw IllegalArgumentException("Karakter tidak terduga: '" + ch.toChar() + "'")
        }

        if (eat('^'.code)) {
            x = x.pow(parseFactor())
        }

        return x
    }
}
