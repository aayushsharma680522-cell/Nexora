package com.example.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
    fun formatDateTimeHeader(millis: Long): String =
        SimpleDateFormat("EEE, MMM d · hh:mm a", Locale.getDefault()).format(Date(millis))

    fun formatRelativeTime(millis: Long): String {
        val diff = System.currentTimeMillis() - millis
        val minutes = diff / 60_000
        val hours = minutes / 60
        val days = hours / 24
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(millis))
        }
    }

    fun formatStopwatch(millis: Long): String {
        val totalTenths = millis / 100
        val minutes = (millis / 60_000)
        val seconds = (millis / 1_000) % 60
        val centis = (millis % 1_000) / 10
        val hours = minutes / 60
        val remMin = minutes % 60
        return if (hours > 0) {
            "%02d:%02d:%02d.%02d".format(Locale.US, hours, remMin, seconds, centis)
        } else {
            val _ignore = totalTenths
            "%02d:%02d.%02d".format(Locale.US, remMin, seconds, centis)
        }
    }

    fun formatTimer(millis: Long): String {
        val totalSec = (millis + 999) / 1000
        val hours = totalSec / 3600
        val minutes = (totalSec % 3600) / 60
        val seconds = totalSec % 60
        return if (hours > 0) {
            "%02d:%02d:%02d".format(Locale.US, hours, minutes, seconds)
        } else {
            "%02d:%02d".format(Locale.US, minutes, seconds)
        }
    }

    fun greetingForHour(hour: Int): String = when (hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..21 -> "Good Evening"
        else -> "Good Night"
    }
}

data class TextStats(
    val words: Int,
    val characters: Int,
    val charsNoSpaces: Int,
    val sentences: Int,
    val paragraphs: Int,
    val readingTimeSec: Int
)

fun analyzeText(text: String): TextStats {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) {
        return TextStats(0, 0, 0, 0, 0, 0)
    }
    val words = trimmed.split(Regex("\\s+")).count { it.isNotBlank() }
    val characters = text.length
    val charsNoSpaces = text.count { !it.isWhitespace() }
    val sentences = trimmed.split(Regex("[.!?]+")).count { it.isNotBlank() }
    val paragraphs = trimmed.split(Regex("\\n\\s*\\n")).count { it.isNotBlank() }
    val readingTimeSec = ((words / 200.0) * 60.0).toInt().coerceAtLeast(1)
    return TextStats(words, characters, charsNoSpaces, sentences, paragraphs, readingTimeSec)
}

data class AgeBreakdown(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val nextBirthdayDays: Long
)

fun calculateAge(birthYear: Int, birthMonthZeroIndexed: Int, birthDay: Int): AgeBreakdown? {
    return runCatching {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val birth = Calendar.getInstance().apply {
            isLenient = false
            set(birthYear, birthMonthZeroIndexed, birthDay, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (birth.after(today)) return null

        var years = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        var months = today.get(Calendar.MONTH) - birth.get(Calendar.MONTH)
        var days = today.get(Calendar.DAY_OF_MONTH) - birth.get(Calendar.DAY_OF_MONTH)

        if (days < 0) {
            months--
            val prevMonth = (today.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
            days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        }
        if (months < 0) {
            years--
            months += 12
        }

        val totalDays = abs(today.timeInMillis - birth.timeInMillis) / 86_400_000L
        val nextBirthday = Calendar.getInstance().apply {
            set(today.get(Calendar.YEAR), birthMonthZeroIndexed, birthDay, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(today)) {
                add(Calendar.YEAR, 1)
            }
        }
        val nextBdayDays = ((nextBirthday.timeInMillis - today.timeInMillis) / 86_400_000L).coerceAtLeast(0L)
        AgeBreakdown(
            years = years,
            months = months,
            days = days,
            totalDays = totalDays,
            totalWeeks = totalDays / 7L,
            nextBirthdayDays = nextBdayDays
        )
    }.getOrNull()
}
