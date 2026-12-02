package com.mathcandy.game.data

import android.content.Context

/** ذخیرهٔ سادهٔ بهترین امتیاز و بهترین مرحله روی خود گوشی (بدون نیاز به سرور). */
class ScoreStore(context: Context) {
    private val prefs = context.getSharedPreferences("math_candy_prefs", Context.MODE_PRIVATE)

    var highScore: Int
        get() = prefs.getInt(KEY_HIGH_SCORE, 0)
        set(value) = prefs.edit().putInt(KEY_HIGH_SCORE, value).apply()

    var bestLevel: Int
        get() = prefs.getInt(KEY_BEST_LEVEL, 1)
        set(value) = prefs.edit().putInt(KEY_BEST_LEVEL, value).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND, true)
        set(value) = prefs.edit().putBoolean(KEY_SOUND, value).apply()

    companion object {
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_BEST_LEVEL = "best_level"
        private const val KEY_SOUND = "sound_enabled"
    }
}
