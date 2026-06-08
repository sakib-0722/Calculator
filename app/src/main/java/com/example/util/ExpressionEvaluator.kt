package com.example.util

import java.math.BigDecimal
import java.math.RoundingMode

object ExpressionEvaluator {
    fun evaluate(str: String): Double {
        var expr = str
            .replace("×", "*")
            .replace("÷", "/")
            .replace(" ", "")

        if (expr.isEmpty()) return 0.0

        return object {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < expr.length) expr[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < expr.length) throw RuntimeException("Unexpected character: " + ch.toChar())
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.code)) x += parseTerm()
                    else if (eat('-'.code)) x -= parseTerm()
                    else break
                }
                return x
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('*'.code)) x *= parseFactor()
                    else if (eat('/'.code)) {
                        val next = parseFactor()
                        if (next == 0.0) throw ArithmeticException("Division by zero")
                        x /= next
                    } else break
                }
                return x
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor()
                if (eat('-'.code)) return -parseFactor()

                var x: Double
                val startPos = pos
                if (eat('('.code)) {
                    x = parseExpression()
                    if (!eat(')'.code)) throw RuntimeException("Missing closing parenthesis")
                } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
                    while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
                        nextChar()
                    }
                    val numStr = expr.substring(startPos, pos)
                    x = numStr.toDoubleOrNull() ?: throw RuntimeException("Invalid number: $numStr")
                } else {
                    throw RuntimeException("Unexpected character: " + ch.toChar())
                }

                while (eat('%'.code)) {
                    x /= 100.0
                }

                return x
            }
        }.parse()
    }

    fun formatResult(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        
        try {
            if (value == value.toLong().toDouble()) {
                return value.toLong().toString()
            }
            val bd = BigDecimal(value.toString())
                .setScale(8, RoundingMode.HALF_UP)
                .stripTrailingZeros()
            val formatted = bd.toPlainString()
            return if (formatted.contains(".")) {
                formatted.trimEnd('0').trimEnd('.')
            } else {
                formatted
            }
        } catch (e: Exception) {
            return value.toString()
        }
    }
}
