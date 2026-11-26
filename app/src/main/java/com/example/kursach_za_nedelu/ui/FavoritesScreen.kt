package com.example.kursach_za_nedelu.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FavoritesScreen(
    profileVm: ProfileViewModel,
    onBack: () -> Unit,
    onMovieClick: (Long) -> Unit
) {
    val movies by profileVm.favorites.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text("← Назад") }
        Text("Избранные фильмы", style = MaterialTheme.typography.titleLarge)

        if (movies.isEmpty()) {
            Text("В избранном пока ничего нет")
        } else {
            LazyColumn {
                items(movies, key = { it.id }) { movie ->
                    ListItem(
                        headlineContent = { Text(movie.title) },
                        supportingContent = { Text("${movie.year}") },
                        trailingContent = {
                            TextButton(onClick = { profileVm.removeFavorite(movie.id) }) {
                                Text("Убрать")
                            }
                        },
                        modifier = Modifier.clickable { onMovieClick(movie.id) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
