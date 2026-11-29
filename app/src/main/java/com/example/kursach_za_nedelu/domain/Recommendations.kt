package com.example.kursach_za_nedelu.domain

import com.example.kursach_za_nedelu.data.MovieDao
import com.example.kursach_za_nedelu.data.MovieEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Результат подбора: заголовок блока на главной и сами фильмы. */
data class RecommendationResult(val title: String, val movies: List<MovieEntity>)

/** Способ подбора фильмов (шаблон «Стратегия»). */
interface RecommendationStrategy {
    val title: String
    fun recommend(userId: Long, limit: Int): Flow<List<MovieEntity>>
}

/** Фильмы тех жанров, которые есть в избранном пользователя. */
class FavoriteGenresStrategy(private val movieDao: MovieDao) : RecommendationStrategy {
    override val title: String = "Рекомендации"
    override fun recommend(userId: Long, limit: Int): Flow<List<MovieEntity>> =
        movieDao.observeRecommendations(userId, limit)
}

/** Самые популярные фильмы: больше оценок и выше рейтинг. */
class PopularMoviesStrategy(private val movieDao: MovieDao) : RecommendationStrategy {
    override val title: String = "Популярное"
    override fun recommend(userId: Long, limit: Int): Flow<List<MovieEntity>> =
        movieDao.observePopular(limit)
}

/**
 * Берёт первую стратегию из списка, которая вернула фильмы.
 * Если ни одна не дала результата, возвращает заголовок последней.
 */
class RecommendationService(private val strategies: List<RecommendationStrategy>) {

    fun observe(userId: Long, limit: Int = 10): Flow<RecommendationResult> =
        combine(strategies.map { it.recommend(userId, limit) }) { results ->
            val index = results.indexOfFirst { it.isNotEmpty() }
            if (index >= 0) RecommendationResult(strategies[index].title, results[index])
            else RecommendationResult(strategies.last().title, emptyList())
        }
}
