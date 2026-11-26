package com.example.kursach_za_nedelu.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kursach_za_nedelu.data.MovieEntity

@Composable
fun AdminMoviesScreen(
    adminVm: AdminViewModel,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit
) {
    val movies by adminVm.movies.collectAsState()
    var toDelete by remember { mutableStateOf<MovieEntity?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("← Назад") }
            Button(onClick = onAdd) { Text("Добавить фильм") }
        }
        Text("Фильмы (${movies.size})", style = MaterialTheme.typography.titleLarge)

        LazyColumn {
            items(movies, key = { it.id }) { movie ->
                ListItem(
                    leadingContent = {
                        PosterImage(movie.posterPath, Modifier.size(width = 40.dp, height = 56.dp))
                    },
                    headlineContent = { Text(movie.title) },
                    supportingContent = { Text("${movie.year}") },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { onEdit(movie.id) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Изменить")
                            }
                            IconButton(onClick = { toDelete = movie }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить")
                            }
                        }
                    },
                    modifier = Modifier.clickable { onEdit(movie.id) }
                )
                HorizontalDivider()
            }
        }
    }

    toDelete?.let { movie ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Удалить фильм?") },
            text = { Text("«${movie.title}» будет удалён вместе с отзывами и записями в избранном.") },
            confirmButton = {
                TextButton(onClick = { adminVm.deleteMovie(movie); toDelete = null }) { Text("Удалить") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Отмена") } }
        )
    }
}
