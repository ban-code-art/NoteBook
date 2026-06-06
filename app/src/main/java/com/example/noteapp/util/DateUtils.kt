package com.example.noteapp.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object DateUtils {

    private val zoneId: ZoneId = ZoneId.systemDefault()

    private val dateFormatter = DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINESE)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    private val monthDayFormatter = DateTimeFormatter.ofPattern("M月d日", Locale.CHINESE)

    /** "6月5日 周四" */
    fun formatDate(timestamp: Long): String {
        val date = toLocalDate(timestamp)
        return date.format(dateFormatter)
    }

    /** "15:30" */
    fun formatTime(timestamp: Long): String {
        val dateTime = toLocalDateTime(timestamp)
        return dateTime.format(timeFormatter)
    }

    /** "今天 15:30" / "昨天 09:15" / "6月3日" */
    fun formatRelative(timestamp: Long): String {
        val date = toLocalDate(timestamp)
        val today = LocalDate.now(zoneId)

        return when {
            date == today -> "今天 ${formatTime(timestamp)}"
            date == today.minusDays(1) -> "昨天 ${formatTime(timestamp)}"
            else -> date.format(monthDayFormatter)
        }
    }

    fun isToday(timestamp: Long): Boolean {
        return toLocalDate(timestamp) == LocalDate.now(zoneId)
    }

    fun isTomorrow(timestamp: Long): Boolean {
        return toLocalDate(timestamp) == LocalDate.now(zoneId).plusDays(1)
    }

    fun isOverdue(timestamp: Long): Boolean {
        return toLocalDate(timestamp).isBefore(LocalDate.now(zoneId))
    }

    /** 当天 00:00:00.000 的时间戳 */
    fun startOfDay(timestamp: Long): Long {
        return toLocalDate(timestamp)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()
    }

    private fun toLocalDate(timestamp: Long): LocalDate {
        return Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()
    }

    private fun toLocalDateTime(timestamp: Long): LocalDateTime {
        return Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDateTime()
    }
}
