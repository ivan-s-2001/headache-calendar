package ru.headaches.diary

import java.time.LocalDate
import java.time.YearMonth

data class Entry(val intensity: Int? = null, val note: String = "") {
    init { require(intensity == null || intensity in 1..10); require(note.length <= 500) }
}
object Diary {
    fun count(entries: Map<LocalDate, Entry>, month: YearMonth): Int =
        entries.keys.count { YearMonth.from(it) == month }
    fun dateAllowed(date: LocalDate, now: LocalDate): Boolean = !date.isAfter(now)
    fun daysText(n: Int): String = when {
        n % 100 in 11..14 -> "$n дней"
        n % 10 == 1 -> "$n день"
        n % 10 in 2..4 -> "$n дня"
        else -> "$n дней"
    }
}
