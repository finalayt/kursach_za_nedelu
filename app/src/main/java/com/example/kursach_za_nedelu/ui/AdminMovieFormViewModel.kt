package com.example.kursach_za_nedelu.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kursach_za_nedelu.data.AppDatabase
import com.example.kursach_za_nedelu.data.DirectorEntity
import com.example.kursach_za_nedelu.data.GenreEntity
import com.example.kursach_za_nedelu.data.MovieEntity
import com.example.kursach_za_nedelu.data.PlatformEntity
import com.example.kursach_za_nedelu.data.PosterStorage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

/** Форма добавления и редактирования фильма (movieId = 0 значит новый фильм). */
class AdminMovieFormViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.get(app)

    var title by mutableStateOf("")
    var year by mutableStateOf("")
    var duration by mutableStateOf("")
    var director by mutableStateOf("")
    var description by mutableStateOf("")
    var posterPath by mutableStateOf<String?>(null)
    var selectedGenres by mutableStateOf<Set<Long>>(emptySet())
    var selectedPlatforms by mutableStateOf<Set<Long>>(emptySet())
    var error by mutableStateOf<String?>(null)

    val genres: StateFlow<List<GenreEntity>> = db.genreDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val platforms: StateFlow<List<PlatformEntity>> = db.platformDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var movieId = 0L
    private var loaded = false
    private var saved = false
    private var current: MovieEntity? = null
    private var originalPoster: String? = null

    fun load(id: Long) {
        if (loaded) return
        loaded = true
        movieId = id
        if (id == 0L) return
        viewModelScope.launch {
            val details = db.movieDao().getDetails(id) ?: return@launch
            val m = details.movie
            current = m
            originalPoster = m.posterPath
            title = m.title
            year = m.year.toString()
            duration = if (m.durationMinutes > 0) m.durationMinutes.toString() else ""
            director = details.director?.name ?: ""
            description = m.description
            posterPath = m.posterPath
            selectedGenres = details.genres.map { it.id }.toSet()
            selectedPlatforms = details.platforms.map { it.id }.toSet()
        }
    }

    fun toggleGenre(id: Long) {
        selectedGenres = if (id in selectedGenres) selectedGenres - id else selectedGenres + id
    }

    fun togglePlatform(id: Long) {
        selectedPlatforms = if (id in selectedPlatforms) selectedPlatforms - id else selectedPlatforms + id
    }

    fun setPoster(uri: Uri) {
        viewModelScope.launch {
            val path = PosterStorage.save(getApplication(), uri)
            if (path != null) {
                discardUnsavedPoster()
                posterPath = path
            } else {
                error = "Не удалось загрузить обложку"
            }
        }
    }

    fun removePoster() {
        discardUnsavedPoster()
        posterPath = null
    }

    fun save(onDone: () -> Unit) {
        val t = title.trim()
        val y = year.trim().toIntOrNull()
        val d = duration.trim().ifEmpty { "0" }.toIntOrNull()
        val maxYear = Calendar.getInstance().get(Calendar.YEAR) + 5
        when {
            t.isEmpty() -> error = "Введите название"
            y == null || y !in 1888..maxYear -> error = "Некорректный год выпуска"
            d == null || d !in 0..1000 -> error = "Некорректная длительность"
            else -> viewModelScope.launch {
                val directorName = director.trim()
                val directorId = if (directorName.isEmpty()) null else {
                    db.directorDao().findByNameLower(directorName.lowercase())?.id
                        ?: db.directorDao().insert(DirectorEntity(name = directorName))
                }
                val movie = MovieEntity(
                    id = movieId,
                    title = t,
                    description = description.trim(),
                    year = y,
                    posterPath = posterPath,
                    durationMinutes = d,
                    directorId = directorId,
                    avgRating = current?.avgRating ?: 0.0,
                    ratingsCount = current?.ratingsCount ?: 0,
                    addedAt = current?.addedAt ?: System.currentTimeMillis()
                )
                if (movieId == 0L) {
                    db.movieDao().insertWithLinks(movie, selectedGenres.toList(), selectedPlatforms.toList())
                } else {
                    db.movieDao().updateWithLinks(movie, selectedGenres.toList(), selectedPlatforms.toList())
                }
                // старую обложку удаляем, если её заменили или убрали
                if (originalPoster != null && originalPoster != posterPath) {
                    PosterStorage.delete(originalPoster)
                }
                saved = true
                onDone()
            }
        }
    }

    /** Удаляет загруженную в форме, но ещё не сохранённую обложку. */
    private fun discardUnsavedPoster() {
        val path = posterPath
        if (path != null && path != originalPoster) PosterStorage.delete(path)
    }

    override fun onCleared() {
        // вышли из формы без сохранения
        if (!saved) discardUnsavedPoster()
    }
}
