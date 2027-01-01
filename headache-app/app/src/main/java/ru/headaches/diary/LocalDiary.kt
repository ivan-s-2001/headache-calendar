package ru.headaches.diary

import android.content.Context
import org.json.JSONObject
import java.time.LocalDate

class LocalDiary(context: Context) {
    private val prefs = context.getSharedPreferences("headache_diary", Context.MODE_PRIVATE)
    fun read(): MutableMap<LocalDate, Entry> {
        val result = mutableMapOf<LocalDate, Entry>()
        val json = JSONObject(prefs.getString("entries", "{}") ?: "{}")
        for (key in json.keys()) {
            val item = json.getJSONObject(key)
            result[LocalDate.parse(key)] = Entry(
                if (item.has("intensity")) item.getInt("intensity") else null,
                item.optString("note", "")
            )
        }
        return result
    }
    fun write(entries: Map<LocalDate, Entry>): Boolean {
        val json = JSONObject()
        for ((date, entry) in entries) {
            val item = JSONObject().put("note", entry.note)
            entry.intensity?.let { item.put("intensity", it) }
            json.put(date.toString(), item)
        }
        return prefs.edit().putString("entries", json.toString()).commit()
    }
}
