package com.example.mozakerati.ui.settings

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** تفضيلات التطبيق + سجل نتائج الاختبارات (SharedPreferences). */
class SettingsPrefs private constructor(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var darkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK, value).apply()

    /** default | large | larger */
    var fontScale: String
        get() = prefs.getString(KEY_FONT_SCALE, "default") ?: "default"
        set(value) = prefs.edit().putString(KEY_FONT_SCALE, value).apply()

    /** system | cairo-style label stored; actual TTF from assets if present */
    var fontId: String
        get() = prefs.getString(KEY_FONT, "system") ?: "system"
        set(value) = prefs.edit().putString(KEY_FONT, value).apply()

    var displayName: String
        get() = prefs.getString(KEY_NAME, "طالب") ?: "طالب"
        set(value) = prefs.edit().putString(KEY_NAME, value).apply()

    /** نشط | متقدم | مبتدئ */
    var accountStatus: String
        get() = prefs.getString(KEY_STATUS, "نشط") ?: "نشط"
        set(value) = prefs.edit().putString(KEY_STATUS, value).apply()

    var studyGoalMinutes: Int
        get() = prefs.getInt(KEY_GOAL, 60)
        set(value) = prefs.edit().putInt(KEY_GOAL, value).apply()

    var joinedAt: Long
        get() {
            val v = prefs.getLong(KEY_JOINED, 0L)
            if (v == 0L) {
                val now = System.currentTimeMillis()
                prefs.edit().putLong(KEY_JOINED, now).apply()
                return now
            }
            return v
        }
        set(value) = prefs.edit().putLong(KEY_JOINED, value).apply()


    var googleId: String
        get() = prefs.getString(KEY_G_ID, "") ?: ""
        set(value) = prefs.edit().putString(KEY_G_ID, value).apply()

    var googleEmail: String
        get() = prefs.getString(KEY_G_EMAIL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_G_EMAIL, value).apply()

    var googlePhotoUrl: String
        get() = prefs.getString(KEY_G_PHOTO, "") ?: ""
        set(value) = prefs.edit().putString(KEY_G_PHOTO, value).apply()

    val isGoogleSignedIn: Boolean
        get() = googleId.isNotBlank()

    fun saveGoogleUser(id: String, email: String, name: String, photoUrl: String?) {
        prefs.edit()
            .putString(KEY_G_ID, id)
            .putString(KEY_G_EMAIL, email)
            .putString(KEY_G_PHOTO, photoUrl.orEmpty())
            .putString(KEY_NAME, name.ifBlank { displayName })
            .apply()
    }

    fun clearGoogleUser() {
        prefs.edit()
            .remove(KEY_G_ID)
            .remove(KEY_G_EMAIL)
            .remove(KEY_G_PHOTO)
            .apply()
    }

    fun addQuizAttempt(noteTitle: String, score: Int, total: Int) {
        val arr = JSONArray(prefs.getString(KEY_ATTEMPTS, "[]"))
        arr.put(
            JSONObject()
                .put("title", noteTitle)
                .put("score", score)
                .put("total", total)
                .put("at", System.currentTimeMillis())
        )
        // نحتفظ بآخر 50 محاولة فقط
        while (arr.length() > 50) arr.remove(0)
        prefs.edit().putString(KEY_ATTEMPTS, arr.toString()).apply()
    }

    fun quizAttempts(): List<QuizAttempt> {
        val raw = prefs.getString(KEY_ATTEMPTS, "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                QuizAttempt(
                    noteTitle = o.optString("title"),
                    score = o.optInt("score"),
                    total = o.optInt("total"),
                    at = o.optLong("at")
                )
            }.reversed()
        }.getOrDefault(emptyList())
    }

    fun clearQuizAttempts() {
        prefs.edit().remove(KEY_ATTEMPTS).apply()
    }

    companion object {
        private const val PREFS = "mozakerati_settings"
        private const val KEY_DARK = "dark_mode"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_FONT = "font_id"
        private const val KEY_NAME = "display_name"
        private const val KEY_STATUS = "account_status"
        private const val KEY_GOAL = "study_goal"
        private const val KEY_JOINED = "joined_at"
        private const val KEY_ATTEMPTS = "quiz_attempts"
        private const val KEY_G_ID = "google_id"
        private const val KEY_G_EMAIL = "google_email"
        private const val KEY_G_PHOTO = "google_photo"

        @Volatile private var instance: SettingsPrefs? = null

        fun get(context: Context): SettingsPrefs =
            instance ?: synchronized(this) {
                instance ?: SettingsPrefs(context).also { instance = it }
            }
    }
}

data class QuizAttempt(
    val noteTitle: String,
    val score: Int,
    val total: Int,
    val at: Long
)
