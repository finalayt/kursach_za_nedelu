package com.example.kursach_za_nedelu.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Настройки приложения. Пока одна: тёмная тема (null = как в системе). */
class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _darkTheme = MutableStateFlow<Boolean?>(
        if (prefs.contains(KEY_DARK)) prefs.getBoolean(KEY_DARK, false) else null
    )
    val darkTheme: StateFlow<Boolean?> = _darkTheme.asStateFlow()

    fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK, enabled).apply()
        _darkTheme.value = enabled
    }

    private companion object {
        const val KEY_DARK = "dark_theme"
    }
}
