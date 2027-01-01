package ru.headaches.diary
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
class DiaryTest {
    @Test fun countOnlyCurrentMonth() {
        val dates=mapOf(LocalDate.of(2028,2,29) to Entry(),LocalDate.of(2028,3,1) to Entry(),LocalDate.of(2027,2,28) to Entry())
        assertEquals(1,Diary.count(dates,YearMonth.of(2028,2)))
        assertEquals(1,Diary.count(dates,YearMonth.of(2028,3)))
        assertEquals(0,Diary.count(dates,YearMonth.of(2028,4)))
    }
    @Test fun pastAndTodayOnly() {
        val now=LocalDate.of(2027,1,1)
        assertTrue(Diary.dateAllowed(LocalDate.of(2026,12,31),now))
        assertTrue(Diary.dateAllowed(now,now))
        assertFalse(Diary.dateAllowed(now.plusDays(1),now))
    }
    @Test fun declension() {
        assertEquals("0 дней",Diary.daysText(0));assertEquals("1 день",Diary.daysText(1))
        assertEquals("2 дня",Diary.daysText(2));assertEquals("11 дней",Diary.daysText(11))
        assertEquals("22 дня",Diary.daysText(22));assertEquals("31 день",Diary.daysText(31))
    }
    @Test(expected=IllegalArgumentException::class) fun invalidIntensity(){Entry(11)}
    @Test(expected=IllegalArgumentException::class) fun invalidNote(){Entry(note="x".repeat(501))}
}
