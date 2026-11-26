package com.example.kursach_za_nedelu.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AdminPanelScreen(
    onBack: () -> Unit,
    onMovies: () -> Unit,
    onReviews: () -> Unit,
    onPlatforms: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text("← Назад") }
        Text("Админ-панель", style = MaterialTheme.typography.titleLarge)
        HorizontalDivider()
        AdminRow("Фильмы", "Добавление, редактирование, удаление, обложки", onMovies)
        AdminRow("Отзывы", "Редактирование и удаление отзывов", onReviews)
        AdminRow("Площадки просмотра", "Онлайн-сервисы и кинотеатры", onPlatforms)
    }
}

@Composable
private fun AdminRow(title: String, subtitle: String, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        modifier = Modifier.clickable(onClick = onClick)
    )
    HorizontalDivider()
}
