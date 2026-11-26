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
fun SearchScreen(
    searchVm: SearchViewModel,
    onBack: () -> Unit,
    onMovieClick: (Long) -> Unit
) {
    val query by searchVm.query.collectAsState()
    val results by searchVm.results.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text("← Назад") }
        Text("Результаты по запросу «$query»", style = MaterialTheme.typography.titleLarge)

        if (results.isEmpty()) {
            Text("Ничего не найдено")
        } else {
            LazyColumn {
                items(results, key = { it.id }) { movie ->
                    ListItem(
                        headlineContent = { Text(movie.title) },
                        supportingContent = {
                            val rating = if (movie.ratingsCount > 0)
                                "  ·  ★ ${"%.1f".format(movie.avgRating)}" else ""
                            Text("${movie.year}$rating")
                        },
                        modifier = Modifier.clickable { onMovieClick(movie.id) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
