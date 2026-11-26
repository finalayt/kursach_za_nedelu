package com.example.kursach_za_nedelu.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kursach_za_nedelu.data.AppDatabase
import com.example.kursach_za_nedelu.data.MovieEntity
import com.example.kursach_za_nedelu.data.SessionManager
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

    /**
     * Рекомендации строятся по избранному пользователя.
     * Пока избранного нет, вместо них показываем популярное.
     */
    val state: StateFlow<HomeUiState> = combine(
        movieDao.observeRecommendations(userId, 10),
        movieDao.observePopular(10),
        movieDao.observeNewest(10)
    ) { recommended, popular, newest ->
        val personal = recommended.isNotEmpty()
        HomeUiState(
            recommendationsTitle = if (personal) "Рекомендации" else "Популярное",
            recommended = if (personal) recommended else popular,
            newest = newest
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
