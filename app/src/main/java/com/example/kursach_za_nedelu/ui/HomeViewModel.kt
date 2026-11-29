package com.example.kursach_za_nedelu.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kursach_za_nedelu.data.AppDatabase
import com.example.kursach_za_nedelu.data.MovieEntity
import com.example.kursach_za_nedelu.data.SessionManager
import com.example.kursach_za_nedelu.domain.FavoriteGenresStrategy
import com.example.kursach_za_nedelu.domain.PopularMoviesStrategy
import com.example.kursach_za_nedelu.domain.RecommendationService
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val recommendationsTitle: String = "Рекомендации",
    val recommended: List<MovieEntity> = emptyList(),
    val newest: List<MovieEntity> = emptyList()
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val movieDao = AppDatabase.get(app).movieDao()
    private val userId = SessionManager(app).getUserId()

    // сначала пробуем рекомендации по избранному, если их нет, показываем популярное
    private val recommendationService = RecommendationService(
        listOf(FavoriteGenresStrategy(movieDao), PopularMoviesStrategy(movieDao))
    )

    val state: StateFlow<HomeUiState> = combine(
        recommendationService.observe(userId, 10),
        movieDao.observeNewest(10)
    ) { recommendations, newest ->
        HomeUiState(recommendations.title, recommendations.movies, newest)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
