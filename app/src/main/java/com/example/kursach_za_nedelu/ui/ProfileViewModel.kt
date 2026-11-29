package com.example.kursach_za_nedelu.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kursach_za_nedelu.data.AppDatabase
import com.example.kursach_za_nedelu.data.AuthRepository
import com.example.kursach_za_nedelu.data.AvatarStorage
import com.example.kursach_za_nedelu.data.MovieEntity
import com.example.kursach_za_nedelu.data.SessionManager
import com.example.kursach_za_nedelu.data.UserEntity
import com.example.kursach_za_nedelu.data.UserReviewView
import com.example.kursach_za_nedelu.domain.Account
import com.example.kursach_za_nedelu.domain.EmailValidator
import com.example.kursach_za_nedelu.domain.PhoneValidator
import com.example.kursach_za_nedelu.domain.Validator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.get(app)
    private val session = SessionManager(app)
    private val repo = AuthRepository(db, session)
    private val userId = session.getUserId()

    private val emailValidator: Validator<String> = EmailValidator()
    private val phoneValidator: Validator<String> = PhoneValidator()

    val user: StateFlow<UserEntity?> = db.userDao().observeById(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Объект учётной записи с правами (обычный пользователь или администратор). */
    val account: StateFlow<Account?> = user
        .map { entity -> entity?.let { Account.from(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val favorites: StateFlow<List<MovieEntity>> = db.userMovieDao().observeFavorites(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val myReviews: StateFlow<List<UserReviewView>> = db.reviewDao().observeByUser(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun saveProfile(name: String, email: String, phone: String) {
        val error = emailValidator.validate(email) ?: phoneValidator.validate(phone)
        if (error != null) {
            _message.value = error
            return
        }
        viewModelScope.launch {
            db.userDao().updateProfile(userId, name.trim(), email.trim(), phone.trim())
            _message.value = "Сохранено"
        }
    }

    fun changeAvatar(uri: Uri) {
        viewModelScope.launch {
            val path = AvatarStorage.save(getApplication(), userId, uri)
            if (path != null) {
                db.userDao().updateAvatar(userId, path)
            } else {
                _message.value = "Не удалось загрузить фото"
            }
        }
    }

    fun removeFavorite(movieId: Long) {
        viewModelScope.launch { db.userMovieDao().removeFavorite(userId, movieId) }
    }

    /** onDone получает текст ошибки или null, если всё прошло успешно. */
    fun changePassword(old: String, new: String, confirm: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            val error = repo.changePassword(userId, old, new, confirm)
            if (error == null) _message.value = "Пароль изменён"
            onDone(error)
        }
    }

    fun clearMessage() { _message.value = null }
}
