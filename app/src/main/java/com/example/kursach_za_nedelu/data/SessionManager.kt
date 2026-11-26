package com.example.kursach_za_nedelu.data

import android.content.Context

/** Хранит id текущего пользователя, чтобы не просить войти заново после перезапуска. */
class SessionManager(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("session", Context.MODE_PRIVATE)

    fun getUserId(): Long = prefs.getLong(KEY_USER_ID, -1L)

    fun isLoggedIn(): Boolean = getUserId() != -1L

    fun save(userId: Long) = prefs.edit().putLong(KEY_USER_ID, userId).apply()

    fun clear() = prefs.edit().remove(KEY_USER_ID).apply()

    private companion object {
        const val KEY_USER_ID = "user_id"
    }
}
