package com.ammar.lessonsummarizer

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * حفظ الدروس محليًا على الهاتف عبر SharedPreferences بصيغة JSON.
 */
class LessonStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("lessons", Context.MODE_PRIVATE)

    fun loadAll(): List<Lesson> {
        val raw = prefs.getString(KEY, "[]") ?: "[]"
        val result = mutableListOf<Lesson>()
        val array = JSONArray(raw)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val points = mutableListOf<String>()
            val pointsArray = obj.optJSONArray("keyPoints") ?: JSONArray()
            for (j in 0 until pointsArray.length()) points.add(pointsArray.getString(j))
            val terms = mutableListOf<String>()
            val termsArray = obj.optJSONArray("terms") ?: JSONArray()
            for (j in 0 until termsArray.length()) terms.add(termsArray.getString(j))
            result.add(
                Lesson(
                    id = obj.optString("id"),
                    title = obj.optString("title"),
                    subject = obj.optString("subject"),
                    text = obj.optString("text"),
                    summary = obj.optString("summary"),
                    keyPoints = points,
                    terms = terms,
                    createdAt = obj.optLong("createdAt")
                )
            )
        }
        return result.sortedByDescending { it.createdAt }
    }

    fun save(lesson: Lesson) {
        val lessons = loadAll().toMutableList()
        lessons.removeAll { it.id == lesson.id }
        lessons.add(0, lesson)
        persist(lessons)
    }

    fun delete(id: String) {
        val lessons = loadAll().filter { it.id != id }
        persist(lessons)
    }

    private fun persist(lessons: List<Lesson>) {
        val array = JSONArray()
        for (lesson in lessons) {
            val obj = JSONObject()
            obj.put("id", lesson.id)
            obj.put("title", lesson.title)
            obj.put("subject", lesson.subject)
            obj.put("text", lesson.text)
            obj.put("summary", lesson.summary)
            obj.put("keyPoints", JSONArray(lesson.keyPoints))
            obj.put("terms", JSONArray(lesson.terms))
            obj.put("createdAt", lesson.createdAt)
            array.put(obj)
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }

    companion object {
        private const val KEY = "saved_lessons"
    }
}
