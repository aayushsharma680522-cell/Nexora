package com.example.utils

import java.security.SecureRandom
import kotlin.math.log2

data class PasswordOptions(
    val length: Int = 16,
    val includeUpper: Boolean = true,
    val includeLower: Boolean = true,
    val includeDigits: Boolean = true,
    val includeSymbols: Boolean = true,
    val excludeAmbiguous: Boolean = false
)

data class PasswordStrength(
    val label: String,
    val score: Float, // 0f..1f
    val entropyBits: Int
)

object PasswordGeneratorUtil {
    private val random = SecureRandom()

    fun generate(options: PasswordOptions): String {
        val upper = if (options.excludeAmbiguous) "ABCDEFGHJKLMNPQRSTUVWXYZ" else "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        val lower = if (options.excludeAmbiguous) "abcdefghijkmnopqrstuvwxyz" else "abcdefghijklmnopqrstuvwxyz"
        val digits = if (options.excludeAmbiguous) "23456789" else "0123456789"
        val symbols = "!@#$%^&*()-_=+[]{}?"

        val pools = mutableListOf<String>()
        if (options.includeUpper) pools.add(upper)
        if (options.includeLower) pools.add(lower)
        if (options.includeDigits) pools.add(digits)
        if (options.includeSymbols) pools.add(symbols)
        if (pools.isEmpty()) pools.add(lower + digits)

        val combined = pools.joinToString("")
        val length = options.length.coerceIn(6, 64)
        val chars = mutableListOf<Char>()
        // Ensure at least one char from each selected pool
        for (pool in pools) {
            if (chars.size < length) {
                chars.add(pool[random.nextInt(pool.length)])
            }
        }
        while (chars.size < length) {
            chars.add(combined[random.nextInt(combined.length)])
        }
        chars.shuffle(random)
        return chars.joinToString("")
    }

    fun evaluateStrength(password: String): PasswordStrength {
        if (password.isEmpty()) return PasswordStrength("Empty", 0f, 0)
        var charset = 0
        if (password.any { it.isLowerCase() }) charset += 26
        if (password.any { it.isUpperCase() }) charset += 26
        if (password.any { it.isDigit() }) charset += 10
        if (password.any { !it.isLetterOrDigit() }) charset += 24
        val entropy = if (charset > 0) (password.length * log2(charset.toDouble())).toInt() else 0
        val score = (entropy / 100f).coerceIn(0f, 1f)
        val label = when {
            entropy < 36 -> "Weak"
            entropy < 55 -> "Fair"
            entropy < 75 -> "Strong"
            else -> "Fortress"
        }
        return PasswordStrength(label, score, entropy)
    }
}
