package com.example.automsgsender

import android.content.Context

/** Minimal SharedPreferences access for user-entered messages and delay. */
object PrefsHelper {
    private const val PREFERENCES_NAME = "auto_msg_sender_preferences"
    private const val KEY_MESSAGES = "messages"
    private const val KEY_SLEEP_TIME = "sleep_time_seconds"
    private const val KEY_MAX_MESSAGES = "max_messages"
    private const val DEFAULT_SLEEP_TIME_SECONDS = 3L

    fun saveMessages(context: Context, rawText: String) {
        preferences(context).edit().putString(KEY_MESSAGES, rawText).apply()
    }

    fun loadMessages(context: Context): String =
        preferences(context).getString(KEY_MESSAGES, "").orEmpty()

    fun saveSleepTime(context: Context, seconds: Int) {
        preferences(context).edit().putLong(KEY_SLEEP_TIME, seconds.toLong()).apply()
    }

    fun loadSleepTime(context: Context): Long =
        preferences(context).getLong(KEY_SLEEP_TIME, DEFAULT_SLEEP_TIME_SECONDS)

    fun saveMaxMessages(context: Context, count: Int) {
        preferences(context).edit().putInt(KEY_MAX_MESSAGES, count.coerceAtLeast(0)).apply()
    }

    fun loadMaxMessages(context: Context): Int =
        preferences(context).getInt(KEY_MAX_MESSAGES, 0).coerceAtLeast(0)

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
}
