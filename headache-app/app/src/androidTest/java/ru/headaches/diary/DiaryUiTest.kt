package ru.headaches.diary

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import android.content.Context
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DiaryUiTest {
    @Test fun markRecreateEditCancelDelete() {
        val ctx=ApplicationProvider.getApplicationContext<Context>()
        val store=LocalDiary(ctx)
        store.write(emptyMap())
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withText("Мои головные боли")).check(matches(isDisplayed()))
            onView(withText("Отметить боль сегодня")).perform(scrollTo(),click())
            onView(withText("1 день")).check(matches(isDisplayed()))
            assertTrue(store.read().containsKey(LocalDate.now()))
            scenario.recreate()
            onView(withText("1 день")).check(matches(isDisplayed()))
            onView(withText("Запись за сегодня")).perform(scrollTo(),click())
            onView(withText("Удалить отметку")).perform(scrollTo(),click())
            onView(withText("Отмена")).perform(click())
            assertTrue(store.read().containsKey(LocalDate.now()))
            onView(withText("Удалить отметку")).perform(scrollTo(),click())
            onView(withText("Удалить")).perform(click())
            onView(withText("0 дней")).check(matches(isDisplayed()))
            assertTrue(store.read().isEmpty())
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
