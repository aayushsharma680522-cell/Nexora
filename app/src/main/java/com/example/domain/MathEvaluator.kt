package com.example.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Safe recursive-descent arithmetic and scientific expression evaluator.
 * Never invokes external scripting engines or eval().
 */
object MathEvaluator {
    fun evaluate(expression: String, useDegrees: Boolean = true): Result<Double> {
        val cleaned = expression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", "pi")
            .replace("√", "sqrt")
            .replace(" ", "")
            .trim()
        if (cleaned.isEmpty()) return Result.failure(IllegalArgumentException("Empty expression"))
        return runCatching {
            val parser = Parser(cleaned, useDegrees)
            val result = parser.parse()
            if (result.isNaN() || result.isInfinite()) {
                throw ArithmeticException("Undefined result")
            }
            result
        }
    }

    fun formatResult(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val normalized = if (abs(value) < 1e-12) 0.0 else value
        return if (normalized == normalized.toLong().toDouble() && abs(normalized) < 1e12) {
            normalized.toLong().toString()
        } else {
            val raw = "%.10f".format(java.util.Locale.US, normalized).trimEnd('0').trimEnd('.')
            if (raw.length > 16) "%.6e".format(java.util.Locale.US, normalized) else raw
        }
    }

    private class Parser(private val input: String, private val useDegrees: Boolean) {
        private var pos = -1
        private var ch = 0

        private fun nextChar() {
            ch = if (++pos < input.length) input[pos].code else -1
        }

        private fun eat(charToEat: Int): Boolean {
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
            if (pos < input.length) throw IllegalArgumentException("Unexpected character: '${input[pos]}'")
            return x
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                x = when {
                    eat('+'.code) -> x + parseTerm()
                    eat('-'.code) -> x - parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                x = when {
                    eat('*'.code) -> x * parseFactor()
                    eat('/'.code) -> {
                        val denom = parseFactor()
                        if (denom == 0.0) throw ArithmeticException("Cannot divide by zero")
                        x / denom
                    }
                    eat('%'.code) -> x % parseFactor()
                    else -> return x
                }
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()

            var x: Double
            val startPos = pos
            when {
                eat('('.code) -> {
                    x = parseExpression()
                    if (!eat(')'.code)) throw IllegalArgumentException("Missing closing parenthesis")
                }
                (ch in '0'.code..'9'.code) || ch == '.'.code -> {
                    while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                    x = input.substring(startPos, pos).toDouble()
                }
                ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code -> {
                    while (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) nextChar()
                    val func = input.substring(startPos, pos).lowercase()
                    x = when (func) {
                        "pi" -> PI
                        "e" -> kotlin.math.E
                        else -> {
                            val arg = if (eat('('.code)) {
                                val v = parseExpression()
                                if (!eat(')'.code)) throw IllegalArgumentException("Missing ')' after $func")
                                v
                            } else {
                                parseFactor()
                            }
                            applyFunction(func, arg)
                        }
                    }
                }
                else -> throw IllegalArgumentException("Invalid syntax")
            }

            if (eat('!'.code)) {
                x = factorial(x)
            }
            if (eat('^'.code)) {
                x = x.pow(parseFactor())
            }
            return x
        }

        private fun applyFunction(func: String, arg: Double): Double {
            val rad = if (useDegrees) Math.toRadians(arg) else arg
            return when (func) {
                "sqrt" -> if (arg < 0) throw ArithmeticException("Negative square root") else sqrt(arg)
                "sin" -> sin(rad)
                "cos" -> cos(rad)
                "tan" -> tan(rad)
                "asin" -> if (useDegrees) Math.toDegrees(asin(arg)) else asin(arg)
                "acos" -> if (useDegrees) Math.toDegrees(acos(arg)) else acos(arg)
                "atan" -> if (useDegrees) Math.toDegrees(atan(arg)) else atan(arg)
                "log" -> if (arg <= 0) throw ArithmeticException("Log domain error") else log10(arg)
                "ln" -> if (arg <= 0) throw ArithmeticException("Ln domain error") else ln(arg)
                "abs" -> abs(arg)
                "exp" -> kotlin.math.exp(arg)
                else -> throw IllegalArgumentException("Unknown function: $func")
            }
        }

        private fun factorial(n: Double): Double {
            if (n < 0 || n != kotlin.math.floor(n) || n > 170) {
                throw ArithmeticException("Factorial domain error")
            }
            var acc = 1.0
            for (i in 2..n.toInt()) acc *= i
            return acc
        }
    }
}
