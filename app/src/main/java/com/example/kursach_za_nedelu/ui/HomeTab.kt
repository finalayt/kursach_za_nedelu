package com.example.kursach_za_nedelu.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kursach_za_nedelu.data.MovieEntity

@Composable
fun HomeTab(
    onMovieClick: (Long) -> Unit,
    onSearch: (String) -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    var query by remember { mutableStateOf("") }

    fun submit() { if (query.isNotBlank()) onSearch(query) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Название, жанр или автор") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { submit() }),
            trailingIcon = {
                IconButton(onClick = { submit() }) {
                    Icon(Icons.Default.Search, contentDescription = "Искать")
                }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        MovieSection(state.recommendationsTitle, state.recommended, onMovieClick)
        MovieSection("Новинки", state.newest, onMovieClick)
    }
}

@Composable
private fun MovieSection(title: String, movies: List<MovieEntity>, onMovieClick: (Long) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        if (movies.isEmpty()) {
            Text("Пока нет фильмов", modifier = Modifier.padding(horizontal = 16.dp))
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(movies, key = { it.id }) { movie ->
                    MovieCard(movie, onClick = { onMovieClick(movie.id) })
                }
            }
        }
    }
}

@Composable
private fun MovieCard(movie: MovieEntity, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.width(140.dp)) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PosterImage(movie.posterPath, Modifier.fillMaxWidth().height(160.dp))
            Text(movie.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("${movie.year}")
            Text(if (movie.ratingsCount > 0) "★ ${"%.1f".format(movie.avgRating)}" else "Нет оценок")
        }
    }
}
