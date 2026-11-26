package com.example.kursach_za_nedelu.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kursach_za_nedelu.data.AdminReviewView
import com.example.kursach_za_nedelu.data.AppDatabase
import com.example.kursach_za_nedelu.data.MovieEntity
import com.example.kursach_za_nedelu.data.PlatformEntity
import com.example.kursach_za_nedelu.data.PosterStorage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Общие данные и действия админ-панели: списки фильмов, отзывов, площадок. */
class AdminViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.get(app)

    val movies: StateFlow<List<MovieEntity>> = db.movieDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reviews: StateFlow<List<AdminReviewView>> = db.reviewDao().observeAllForAdmin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val platforms: StateFlow<List<PlatformEntity>> = db.platformDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Вместе с фильмом удаляются его отзывы, связи с жанрами, площадками и избранным (каскад). */
    fun deleteMovie(movie: MovieEntity) {
        viewModelScope.launch {
            db.movieDao().delete(movie)
            PosterStorage.delete(movie.posterPath)
        }
    }

    fun editReview(review: AdminReviewView, text: String, rating: Int) {
        viewModelScope.launch {
            db.reviewDao().editReview(review.reviewId, review.movieId, text, rating)
        }
    }

    fun deleteReview(review: AdminReviewView) {
        viewModelScope.launch {
            db.reviewDao().deleteReviewById(review.reviewId, review.movieId)
        }
    }

    /** onResult получает текст ошибки или null, если сохранено. */
    fun savePlatform(platform: PlatformEntity, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val existing = db.platformDao().findByName(platform.name)
            if (existing != null && existing.id != platform.id) {
                onResult("Площадка с таким названием уже есть")
                return@launch
            }
            if (platform.id == 0L) db.platformDao().insert(platform)
            else db.platformDao().update(platform)
            onResult(null)
        }
    }

    fun deletePlatform(platform: PlatformEntity) {
        viewModelScope.launch { db.platformDao().delete(platform) }
    }
}
