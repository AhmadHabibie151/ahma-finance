package com.example.data.local

import android.content.Context

enum class BudgetPeriod {
    DAILY,
    MONTHLY,
}

class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun readBudgetEnabled(): Boolean = prefs.getBoolean(KEY_BUDGET_ENABLED, false)

    fun readBudgetPeriod(): BudgetPeriod {
        return when (prefs.getString(KEY_BUDGET_PERIOD, BudgetPeriod.MONTHLY.name)) {
            BudgetPeriod.DAILY.name -> BudgetPeriod.DAILY
            else -> BudgetPeriod.MONTHLY
        }
    }

    fun readBudgetLimit(): Long = prefs.getLong(KEY_BUDGET_LIMIT, 1_500_000L)

    fun saveBudget(enabled: Boolean, period: BudgetPeriod, limit: Long) {
        prefs.edit()
            .putBoolean(KEY_BUDGET_ENABLED, enabled)
            .putString(KEY_BUDGET_PERIOD, period.name)
            .putLong(KEY_BUDGET_LIMIT, limit.coerceAtLeast(0L))
            .apply()
    }

    fun readReminderEnabled(): Boolean = prefs.getBoolean(KEY_REMINDER_ENABLED, false)

    fun readReminderHour(): Int = prefs.getInt(KEY_REMINDER_HOUR, 20)

    fun readReminderMinute(): Int = prefs.getInt(KEY_REMINDER_MINUTE, 0)

    fun saveReminder(enabled: Boolean, hour: Int, minute: Int) {
        prefs.edit()
            .putBoolean(KEY_REMINDER_ENABLED, enabled)
            .putInt(KEY_REMINDER_HOUR, hour.coerceIn(0, 23))
            .putInt(KEY_REMINDER_MINUTE, minute.coerceIn(0, 59))
            .apply()
    }

    // Local SHA-256 Password Lock
    fun readPasswordHash(): String? = prefs.getString(KEY_LOCK_HASH, null)?.takeIf { it.isNotBlank() }

    fun readPasswordSalt(): String? = prefs.getString(KEY_LOCK_SALT, null)?.takeIf { it.isNotBlank() }

    fun hasPasswordLock(): Boolean = readPasswordHash() != null && readPasswordSalt() != null

    fun readAutoLockEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_LOCK, true)

    fun savePasswordLock(password: String) {
        val salt = PasswordSecurity.generateSalt()
        val hash = PasswordSecurity.hashPassword(password, salt)
        prefs.edit()
            .putString(KEY_LOCK_SALT, salt)
            .putString(KEY_LOCK_HASH, hash)
            .apply()
    }

    fun verifyPassword(password: String): Boolean {
        val salt = readPasswordSalt() ?: return false
        val hash = readPasswordHash() ?: return false
        return PasswordSecurity.verifyPassword(password, salt, hash)
    }

    fun clearPasswordLock() {
        prefs.edit()
            .remove(KEY_LOCK_SALT)
            .remove(KEY_LOCK_HASH)
            .apply()
    }

    fun saveAutoLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_LOCK, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "ahma_app_prefs"
        private const val KEY_BUDGET_ENABLED = "budget_enabled"
        private const val KEY_BUDGET_PERIOD = "budget_period"
        private const val KEY_BUDGET_LIMIT = "budget_limit"
        private const val KEY_REMINDER_ENABLED = "reminder_enabled"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
        private const val KEY_LOCK_HASH = "lock_password_sha256"
        private const val KEY_LOCK_SALT = "lock_password_salt"
        private const val KEY_AUTO_LOCK = "lock_auto_enabled"
    }
}
