package com.example.counter.platform

import kotlinx.datetime.LocalDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale

private fun nsDate(date: LocalDate): platform.Foundation.NSDate? {
    val c = NSDateComponents()
    c.year = date.year.toLong()
    c.month = date.monthNumber.toLong()
    c.day = date.dayOfMonth.toLong()
    return NSCalendar.currentCalendar.dateFromComponents(c)
}

actual fun monthName(date: LocalDate, short: Boolean): String {
    val f = NSDateFormatter()
    f.locale = NSLocale.currentLocale
    f.setLocalizedDateFormatFromTemplate(if (short) "MMM" else "MMMM")
    val d = nsDate(date) ?: return date.monthNumber.toString()
    return f.stringFromDate(d)
}

actual fun weekdayShortName(date: LocalDate): String {
    val f = NSDateFormatter()
    f.locale = NSLocale.currentLocale
    f.setLocalizedDateFormatFromTemplate("EEE")
    val d = nsDate(date) ?: return ""
    return f.stringFromDate(d)
}

actual fun formatTime(minutesOfDay: Int): String {
    val h = minutesOfDay / 60
    val m = minutesOfDay % 60
    return (if (h < 10) "0$h" else "$h") + ":" + (if (m < 10) "0$m" else "$m")
}

actual fun weekdayFullName(date: LocalDate): String {
    val f = NSDateFormatter()
    f.locale = NSLocale.currentLocale
    f.setLocalizedDateFormatFromTemplate("EEEE")
    val d = nsDate(date) ?: return ""
    return f.stringFromDate(d)
}
