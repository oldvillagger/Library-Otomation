package com.example.libraryotomation.utils

import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object DateUtils {
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR"))
    private val dateTimeFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR"))

    fun formatDate(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long): String {
        return dateTimeFormat.format(Date(timestamp))
    }

    fun parseDate(dateString: String): Long? {
        return try {
            dateFormat.parse(dateString)?.time
        } catch (e: Exception) {
            null
        }
    }

    fun daysBetween(startMs: Long, endMs: Long): Long {
        val diff = endMs - startMs
        return TimeUnit.MILLISECONDS.toDays(diff)
    }

    fun daysFromNow(timestampMs: Long): Long {
        return daysBetween(System.currentTimeMillis(), timestampMs)
    }

    fun isOverdue(dueDateMs: Long): Boolean {
        return System.currentTimeMillis() > dueDateMs
    }

    fun addDays(baseMs: Long, days: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = baseMs
        calendar.add(Calendar.DAY_OF_YEAR, days)
        return calendar.timeInMillis
    }

    fun todayAtMidnight(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun getRemainingText(dueDateMs: Long): String {
        val now = System.currentTimeMillis()
        return if (now > dueDateMs) {
            val days = daysBetween(dueDateMs, now)
            "$days gün geç"
        } else {
            val days = daysBetween(now, dueDateMs)
            "$days gün kaldı"
        }
    }
}
