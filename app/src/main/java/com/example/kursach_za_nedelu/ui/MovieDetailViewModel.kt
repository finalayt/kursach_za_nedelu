package com.example.kursach_za_nedelu.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kursach_za_nedelu.data.AppDatabase
import com.example.kursach_za_nedelu.data.FavoriteEntity
import com.example.kursach_za_nedelu.data.MovieWithDetails
import com.example.kursach_za_nedelu.data.ReviewEntity
import com.example.kursach_za_nedelu.data.ReviewView
import com.example.kursach_za_nedelu.data.SessionManager
import com.example.kursach_za_nedelu.domain.RatingValidator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MovieDetailViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.get(app)
    private val userId = SessionManager(app).getUserId()
    private val movieId = MutableStateFlow<Long?>(null)
    private val ratingValidator = RatingValidator()

    val movie: StateFlow<MovieWithDetails?> = movieId
        .flatMapLatest { id -> if (id == null) flowOf(null) else db.movieDao().observeDetails(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Все отзывы фильма. Имя автора берётся из профиля (если пусто, то логин). */
    val reviews: StateFlow<List<ReviewView>> = movieId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList<ReviewView>()) else db.reviewDao().observeForMovie(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Отзыв текущего пользователя на этот фильм (если он уже писал). */
    val myReview: StateFlow<ReviewEntity?> = movieId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else db.reviewDao().observeUserReview(userId, id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val isFavorite: StateFlow<Boolean> = movieId
        .flatMapLatest { id ->
            if (id == null) flowOf(false) else db.userMovieDao().observeIsFavorite(userId, id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun load(id: Long) { movieId.value = id }

    fun toggleFavorite() {
        val id = movieId.value ?: return
        viewModelScope.launch {
            if (isFavorite.value) db.userMovieDao().removeFavorite(userId, id)
            else db.userMovieDao().addFavorite(FavoriteEntity(userId, id))
        }
    }

    /** Создаёт отзыв или обновляет уже написанный. Рейтинг фильма пересчитывается. */
    fun saveReview(text: String, rating: Int) {
        val id = movieId.value ?: return
        if (ratingValidator.validate(rating) != null) return
        viewModelScope.launch {
            val existing = myReview.value
            db.reviewDao().saveReview(
                ReviewEntity(
                    id = existing?.id ?: 0,
                    userId = userId,
                    movieId = id,
                    text = text.trim(),
                    rating = rating,
                    createdAt = existing?.createdAt ?: System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteReview() {
        val review = myReview.value ?: return
        viewModelScope.launch { db.reviewDao().removeReview(review) }
    }
}
