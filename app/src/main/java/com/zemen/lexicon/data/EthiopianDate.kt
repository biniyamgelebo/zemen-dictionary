package com.zemen.lexicon.data

import java.util.Calendar

/** Gregorian -> Ethiopian calendar conversion for the local date line. */
object EthiopianDate {

    val months = listOf(
        "መስከረም", "ጥቅምት", "ኅዳር", "ታኅሣሥ", "ጥር", "የካቲት",
        "መጋቢት", "ሚያዝያ", "ግንቦት", "ሰኔ", "ሐምሌ", "ነሐሴ", "ጳጉሜ",
    )

    fun fromGregorian(year: Int, month: Int, day: Int): Triple<Int, String, Int> {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        val jdn = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        val r = jdn - 1723856
        val n = r % 1461
        val ethiopianYear = 4 * (r / 1461) + n / 365
        val monthIndex = ((n % 365) / 30).coerceIn(0, months.lastIndex)
        val ethiopianDay = (n % 365) % 30 + 1
        return Triple(ethiopianYear, months[monthIndex], ethiopianDay)
    }

    fun today(calendar: Calendar = Calendar.getInstance()): Triple<Int, String, Int> =
        fromGregorian(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH),
        )
}
