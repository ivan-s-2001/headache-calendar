package ru.headaches.diary

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.platform.app.InstrumentationRegistry
import android.graphics.Bitmap
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import android.content.Context
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DiaryUiTest {
    private fun capture(ctx: Context, filename: String) {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        val bitmap=InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        ctx.openFileOutput(filename,Context.MODE_PRIVATE).use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        bitmap.recycle()
    }
    @Test fun markRecreateEditCancelDelete() {
        val ctx=ApplicationProvider.getApplicationContext<Context>()
        val store=LocalDiary(ctx)
        store.write(emptyMap())
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withText("Мои головные боли")).check(matches(isDisplayed()))
            val date=LocalDate.now()
            val name=date.format(DateTimeFormatter.ofPattern("d MMMM yyyy",Locale("ru","RU")))
            onView(withContentDescription("$name, не отмечено")).perform(click())
            onView(withContentDescription("$name, болела голова")).check(matches(isDisplayed()))
            capture(ctx,"calendar-screenshot.png")
            onView(withText("1 день")).check(matches(isDisplayed()))
            assertTrue(store.read().containsKey(LocalDate.now()))
            scenario.recreate()
            onView(withText("1 день")).check(matches(isDisplayed()))
            onView(withContentDescription("$name, болела голова")).perform(click())
            capture(ctx,"details-screenshot.png")
            onView(withHint("Например, после работы")).perform(scrollTo(),replaceText("Тестовая запись"))
            closeSoftKeyboard()
            onView(withText("Сохранить")).perform(scrollTo(),click())
            assertEquals("Тестовая запись",store.read()[date]?.note)
            onView(withContentDescription("$name, болела голова")).perform(click())
            onView(withText("Удалить отметку")).perform(scrollTo(),click())
            onView(withText("Отмена")).perform(click())
            assertTrue(store.read().containsKey(LocalDate.now()))
            onView(withText("Удалить отметку")).perform(scrollTo(),click())
            onView(withText("Удалить")).perform(click())
            onView(withText("0 дней")).check(matches(isDisplayed()))
            assertTrue(store.read().isEmpty())
        }
    }
    @Test fun previousMonthAndTodayNavigation() {
        val ctx=ApplicationProvider.getApplicationContext<Context>()
        val store=LocalDiary(ctx)
        store.write(emptyMap())
        val previous=YearMonth.now().minusMonths(1)
        val current=YearMonth.now()
        val ru=Locale("ru","RU")
        fun title(month:YearMonth)=month.month.getDisplayName(TextStyle.FULL_STANDALONE,ru).replaceFirstChar { it.titlecase(ru) } + " " + month.year
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withContentDescription("Предыдущий месяц")).perform(click())
            Thread.sleep(800)
            onView(withText(title(previous))).check(matches(isDisplayed()))
            onView(withContentDescription("Следующий месяц")).perform(click())
            Thread.sleep(800)
            onView(withText(title(current))).check(matches(isDisplayed()))
        }
    }
    @Test fun localStorageRoundtrip() {
        val ctx=ApplicationProvider.getApplicationContext<Context>()
        val original=mapOf(LocalDate.of(2028,2,29) to Entry(7,"Тестовая запись"),
                           LocalDate.of(2027,12,31) to Entry())
        assertTrue(LocalDiary(ctx).write(original))
        assertEquals(original,LocalDiary(ctx).read())
        assertTrue(LocalDiary(ctx).write(emptyMap()))
    }
}
