package com.example.data.local

import android.content.Context

enum class AhmaThemeMode(val storageCode: Int, val label: String) {
    LIGHT(1, "Terang"),
    DARK(2, "Gelap"),
    BATIK_EMERALD(3, "Batik Emerald");

    companion object {
        fun fromCode(code: Int): AhmaThemeMode = when (code) {
            1 -> LIGHT
            2 -> DARK
            3 -> BATIK_EMERALD
            else -> LIGHT
        }
    }
}

class ThemePreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun readThemeMode(): AhmaThemeMode? {
        val code = prefs.getInt(KEY_THEME_MODE, MODE_SYSTEM)
        return if (code == MODE_SYSTEM) null else AhmaThemeMode.fromCode(code)
    }

    fun saveThemeMode(mode: AhmaThemeMode) {
        prefs.edit()
            .putInt(KEY_THEME_MODE, mode.storageCode)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "ahma_theme_prefs"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val MODE_SYSTEM = 0
    }
}
