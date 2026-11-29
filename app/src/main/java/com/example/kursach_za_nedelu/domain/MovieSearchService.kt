package com.example.kursach_za_nedelu.domain

import com.example.kursach_za_nedelu.data.MovieDao
import com.example.kursach_za_nedelu.data.MovieEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Поиск фильмов по слову: название, жанр, автор или площадка (кинотеатр). */
class MovieSearchService(private val movieDao: MovieDao) {

    fun searchByText(query: String): Flow<List<MovieEntity>> {
        val normalized = query.trim().lowercase()
        return if (normalized.isEmpty()) flowOf(emptyList()) else movieDao.searchByText(normalized)
    }
}
