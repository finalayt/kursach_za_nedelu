package com.example.kursach_za_nedelu.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kursach_za_nedelu.data.AppDatabase
import com.example.kursach_za_nedelu.data.AuthRepository
import com.example.kursach_za_nedelu.data.AuthResult
import com.example.kursach_za_nedelu.data.SessionManager
import com.example.kursach_za_nedelu.data.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val session = SessionManager(app)
    private val repo = AuthRepository(AppDatabase.get(app), session)

    private val _user = MutableStateFlow<UserEntity?>(null)
    val user: StateFlow<UserEntity?> = _user.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    /** Нужен для выбора стартового экрана (читается синхронно). */
    fun isLoggedIn(): Boolean = session.isLoggedIn()

    init {
        viewModelScope.launch { _user.value = repo.restoreSession() }
    }

    fun login(login: String, password: String, onSuccess: () -> Unit) =
        launchAuth(onSuccess) { repo.login(login, password) }

    fun register(login: String, password: String, confirm: String, onSuccess: () -> Unit) =
        launchAuth(onSuccess) { repo.register(login, password, confirm) }

    fun logout() {
        repo.logout()
        _user.value = null
    }

    fun clearError() { _error.value = null }

    private fun launchAuth(onSuccess: () -> Unit, block: suspend () -> AuthResult) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            when (val result = block()) {
                is AuthResult.Success -> { _user.value = result.user; onSuccess() }
                is AuthResult.Error -> _error.value = result.message
            }
            _loading.value = false
        }
    }
}
