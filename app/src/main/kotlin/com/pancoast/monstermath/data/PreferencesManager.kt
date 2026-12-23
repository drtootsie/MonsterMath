package com.pancoast.monstermath.data

import android.content.Context
import android.content.SharedPreferences
import com.pancoast.monstermath.model.Subject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("monster_math_prefs", Context.MODE_PRIVATE)

    var intervalMinutes: Int
        get() = prefs.getInt(KEY_INTERVAL, 3) // 3-minute default for quick breaks
        set(value) = prefs.edit().putInt(KEY_INTERVAL, value).apply()

    var questionsPerIntermission: Int
        get() = prefs.getInt(KEY_QUESTIONS_PER_INTERMISSION, 1) // 1 quick problem to resume
        set(value) = prefs.edit().putInt(KEY_QUESTIONS_PER_INTERMISSION, value).apply()

    var isServiceEnabled: Boolean
        get() = prefs.getBoolean(KEY_SERVICE_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_SERVICE_ENABLED, value).apply()

    var isFloatingPillEnabled: Boolean
        get() = prefs.getBoolean(KEY_FLOATING_PILL_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_FLOATING_PILL_ENABLED, value).apply()

    var mathMaxLimit: Int
        get() = prefs.getInt(KEY_MATH_MAX_LIMIT, 5) // 5 for preschool/4yo, 10 for advanced
        set(value) = prefs.edit().putInt(KEY_MATH_MAX_LIMIT, value).apply()

    var allowWordProblems: Boolean
        get() = prefs.getBoolean(KEY_ALLOW_WORD_PROBLEMS, false) // False = pure visual basic math
        set(value) = prefs.edit().putBoolean(KEY_ALLOW_WORD_PROBLEMS, value).apply()

    var enabledAddition: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_ADDITION, true)
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_ADDITION, value).apply()

    var enabledSubtraction: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_SUBTRACTION, true)
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_SUBTRACTION, value).apply()

    var enabledMultiplication: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_MULTIPLICATION, false) // 4yo doesn't do multiplication yet
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_MULTIPLICATION, value).apply()

    var enabledPhonics: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_PHONICS, true) // Counting & tactile numbers
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_PHONICS, value).apply()

    val allowedSubjects: Set<Subject>
        get() {
            val list = mutableSetOf<Subject>()
            if (enabledAddition) list.add(Subject.ADDITION)
            if (enabledSubtraction) list.add(Subject.SUBTRACTION)
            if (enabledMultiplication) list.add(Subject.MULTIPLICATION)
            if (enabledPhonics) list.add(Subject.PHONICS)
            return if (list.isEmpty()) setOf(Subject.ADDITION) else list
        }

    val monitoredPackages: Set<String>
        get() = setOf(
            "com.google.android.apps.youtube.kids",
            "com.google.android.youtube",
            "com.netflix.ninja",
            "com.netflix.mediaclient"
        )

    var totalStars: Int
        get() = prefs.getInt(KEY_TOTAL_STARS, 0)
        private set(value) = prefs.edit().putInt(KEY_TOTAL_STARS, value).apply()

    fun getStarsToday(): Int {
        val today = getTodayDateString()
        val lastDate = prefs.getString(KEY_LAST_STAR_DATE, "")
        return if (today == lastDate) {
            prefs.getInt(KEY_STARS_TODAY, 0)
        } else {
            0
        }
    }

    fun addStar(): Int {
        val today = getTodayDateString()
        val lastDate = prefs.getString(KEY_LAST_STAR_DATE, "")
        val currentToday = if (today == lastDate) prefs.getInt(KEY_STARS_TODAY, 0) else 0
        val newToday = currentToday + 1
        val newTotal = totalStars + 1

        prefs.edit()
            .putString(KEY_LAST_STAR_DATE, today)
            .putInt(KEY_STARS_TODAY, newToday)
            .putInt(KEY_TOTAL_STARS, newTotal)
            .apply()

        return newToday
    }

    var pottyDefaultMinutes: Int
        get() = prefs.getInt(KEY_POTTY_DEFAULT_MINUTES, 5)
        set(value) = prefs.edit().putInt(KEY_POTTY_DEFAULT_MINUTES, value).apply()

    var pottyEndTimeMillis: Long
        get() = prefs.getLong(KEY_POTTY_END_TIME, 0L)
        set(value) = prefs.edit().putLong(KEY_POTTY_END_TIME, value).apply()

    var pottyExtensionsCount: Int
        get() = prefs.getInt(KEY_POTTY_EXTENSIONS, 0)
        set(value) = prefs.edit().putInt(KEY_POTTY_EXTENSIONS, value).apply()

    var selectedTheme: com.pancoast.monstermath.model.CharacterTheme
        get() = com.pancoast.monstermath.model.CharacterTheme.fromId(prefs.getString(KEY_SELECTED_THEME, "dog_man"))
        set(value) = prefs.edit().putString(KEY_SELECTED_THEME, value.id).apply()

    val isPottyActive: Boolean
        get() = pottyEndTimeMillis > System.currentTimeMillis()

    fun startPottyTimer(minutes: Int = pottyDefaultMinutes) {
        val endTime = System.currentTimeMillis() + (minutes * 60 * 1000L)
        pottyEndTimeMillis = endTime
        pottyExtensionsCount = 0
    }

    fun extendPottyTimer(extraMinutes: Int = 1) {
        val baseTime = if (pottyEndTimeMillis > System.currentTimeMillis()) {
            pottyEndTimeMillis
        } else {
            System.currentTimeMillis()
        }
        pottyEndTimeMillis = baseTime + (extraMinutes * 60 * 1000L)
        pottyExtensionsCount += 1
    }

    fun cancelPottyTimer() {
        pottyEndTimeMillis = 0L
        pottyExtensionsCount = 0
    }

    fun getPottyRemainingSeconds(): Int {
        val remaining = ((pottyEndTimeMillis - System.currentTimeMillis()) / 1000).toInt()
        return if (remaining > 0) remaining else 0
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    companion object {
        private const val KEY_INTERVAL = "interval_minutes"
        private const val KEY_QUESTIONS_PER_INTERMISSION = "questions_per_intermission"
        private const val KEY_SERVICE_ENABLED = "service_enabled"
        private const val KEY_FLOATING_PILL_ENABLED = "floating_pill_enabled"
        private const val KEY_MATH_MAX_LIMIT = "math_max_limit"
        private const val KEY_ALLOW_WORD_PROBLEMS = "allow_word_problems"
        private const val KEY_ENABLE_ADDITION = "enable_addition"
        private const val KEY_ENABLE_SUBTRACTION = "enable_subtraction"
        private const val KEY_ENABLE_MULTIPLICATION = "enable_multiplication"
        private const val KEY_ENABLE_PHONICS = "enable_phonics"
        private const val KEY_STARS_TODAY = "stars_today"
        private const val KEY_TOTAL_STARS = "total_stars"
        private const val KEY_LAST_STAR_DATE = "last_star_date"
        private const val KEY_POTTY_DEFAULT_MINUTES = "potty_default_minutes"
        private const val KEY_POTTY_END_TIME = "potty_end_time"
        private const val KEY_POTTY_EXTENSIONS = "potty_extensions"
        private const val KEY_SELECTED_THEME = "selected_theme"
    }
}
