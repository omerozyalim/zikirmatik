package com.example.counter.platform

import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

/** Bugünün tarihi (telefonun saat dilimine göre). */
fun today(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

/** O haftanın pazartesisi. */
fun LocalDate.mondayOf(): LocalDate = minus(DatePeriod(days = (dayOfWeek.isoDayNumber1() - 1)))

private fun DayOfWeek.isoDayNumber1(): Int = when (this) {
    DayOfWeek.MONDAY -> 1
    DayOfWeek.TUESDAY -> 2
    DayOfWeek.WEDNESDAY -> 3
    DayOfWeek.THURSDAY -> 4
    DayOfWeek.FRIDAY -> 5
    DayOfWeek.SATURDAY -> 6
    else -> 7
}

/** İki tarih arası gün farkı. */
fun daysBetween(from: LocalDate, to: LocalDate): Int = from.daysUntil(to)

/** Bir sonraki ayın ilk günü. */
fun LocalDate.firstDayOfNextMonth(): LocalDate =
    LocalDate(year, monthNumber, 1).plus(DatePeriod(months = 1))

/** Epoch gününden tarihe. */
fun dateOfEpochDay(epochDay: Long): LocalDate = LocalDate.fromEpochDays(epochDay.toInt())

/** Ayın adı (kullanıcının dilinde). */
expect fun monthName(date: LocalDate, short: Boolean = false): String

/** Haftanın gününün kısa adı (Pzt, Sal...). */
expect fun weekdayShortName(date: LocalDate): String

/** Saat biçimi (21:00). */
expect fun formatTime(minutesOfDay: Int): String

/** Yıl-ay çifti (takvim ekranı için). */
data class YearMonth(val year: Int, val month: Int) : Comparable<YearMonth> {
    fun atDay(day: Int): LocalDate = LocalDate(year, month, day)
    fun lengthOfMonth(): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        else -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
    }
    fun plusMonths(n: Int): YearMonth {
        val total = (year * 12 + (month - 1)) + n
        return YearMonth(total / 12, total % 12 + 1)
    }
    fun minusMonths(n: Int): YearMonth = plusMonths(-n)
    override fun compareTo(other: YearMonth): Int =
        (year * 12 + month).compareTo(other.year * 12 + other.month)

    companion object {
        fun from(date: LocalDate) = YearMonth(date.year, date.monthNumber)
    }
}

/** Ayın adı (yıl-ay için). */
fun monthName(ym: YearMonth): String = monthName(ym.atDay(1))

/** Tarihe ay ekler (gün ay sonunu aşarsa son güne kırpılır). */
fun LocalDate.plusMonths(n: Int): LocalDate {
    val ym = YearMonth(year, monthNumber).plusMonths(n)
    return LocalDate(ym.year, ym.month, dayOfMonth.coerceAtMost(ym.lengthOfMonth()))
}

/** Haftanın günlerinin kısa adları, pazartesiden başlayarak. */
fun weekdayShortNames(): List<String> {
    val monday = today().mondayOf()
    return (0..6).map { weekdayShortName(monday.plus(DatePeriod(days = it))) }
}

/** Haftanın gününün tam adı. */
expect fun weekdayFullName(date: LocalDate): String

/** Pazartesi = 1 ... Pazar = 7. */
fun kotlinx.datetime.DayOfWeek.isoNumber(): Int = when (this) {
    kotlinx.datetime.DayOfWeek.MONDAY -> 1
    kotlinx.datetime.DayOfWeek.TUESDAY -> 2
    kotlinx.datetime.DayOfWeek.WEDNESDAY -> 3
    kotlinx.datetime.DayOfWeek.THURSDAY -> 4
    kotlinx.datetime.DayOfWeek.FRIDAY -> 5
    kotlinx.datetime.DayOfWeek.SATURDAY -> 6
    else -> 7
}
