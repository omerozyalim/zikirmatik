package com.example.counter.platform

import kotlinx.datetime.LocalDate
import java.time.format.TextStyle

actual fun monthName(date: LocalDate, short: Boolean): String =
    java.time.Month.of(date.monthNumber)
        .getDisplayName(if (short) TextStyle.SHORT else TextStyle.FULL, currentLocale())

actual fun weekdayShortName(date: LocalDate): String =
    java.time.LocalDate.of(date.year, date.monthNumber, date.dayOfMonth)
        .dayOfWeek.getDisplayName(TextStyle.SHORT, currentLocale())

actual fun formatTime(minutesOfDay: Int): String {
    val t = java.time.LocalTime.of(minutesOfDay / 60, minutesOfDay % 60)
    return t.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
}

actual fun weekdayFullName(date: LocalDate): String =
    java.time.LocalDate.of(date.year, date.monthNumber, date.dayOfMonth)
        .dayOfWeek.getDisplayName(TextStyle.FULL, currentLocale())
