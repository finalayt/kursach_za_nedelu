package com.example.kursach_za_nedelu.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kursach_za_nedelu.data.PlatformType
import kotlin.math.roundToInt

private const val PREVIEW_REVIEWS = 3

@Composable
fun MovieDetailScreen(
    movieId: Long,
    onBack: () -> Unit,
    vm: MovieDetailViewModel = viewModel()
) {
    LaunchedEffect(movieId) { vm.load(movieId) }

    val details by vm.movie.collectAsState()
    val reviews by vm.reviews.collectAsState()
    val myReview by vm.myReview.collectAsState()
    val isFavorite by vm.isFavorite.collectAsState()
    val context = LocalContext.current

    var showAllReviews by remember { mutableStateOf(false) }
    // поля формы отзыва заполняются из сохранённого отзыва пользователя
    var rating by remember(myReview?.id) { mutableStateOf(myReview?.rating ?: 8) }
    var reviewText by remember(myReview?.id) { mutableStateOf(myReview?.text ?: "") }

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Назад") }

        val d = details
        if (d == null) {
            Text("Загрузка…")
            return@Column
        }
        val movie = d.movie

        PosterImage(
            path = movie.posterPath,
            modifier = Modifier.fillMaxWidth().height(280.dp)
        )

        Text(movie.title, style = MaterialTheme.typography.headlineSmall)

        val duration = formatDuration(movie.durationMinutes)
        Text(listOfNotNull("${movie.year}", duration).joinToString("  ·  "))
        Text("Жанр: " + d.genres.joinToString(", ") { it.name }.ifEmpty { "—" })
        Text("Автор: " + (d.director?.name ?: "—"))
        Text(
            if (movie.ratingsCount > 0)
                "★ ${"%.1f".format(movie.avgRating)}  (оценок: ${movie.ratingsCount})"
            else "Нет оценок"
        )

        Button(onClick = { vm.toggleFavorite() }) {
            Text(if (isFavorite) "Убрать из избранного" else "В избранное")
        }

        Text("Описание", style = MaterialTheme.typography.titleMedium)
        Text(movie.description)

        // --- где посмотреть ---
        val online = d.platforms.filter { it.type == PlatformType.ONLINE }
        val cinemas = d.platforms.filter { it.type == PlatformType.OFFLINE }

        Text("Где посмотреть", style = MaterialTheme.typography.titleMedium)
        if (online.isEmpty() && cinemas.isEmpty()) Text("Информации пока нет")

        if (cinemas.isNotEmpty()) {
            Text("Сейчас идёт в кинотеатрах", style = MaterialTheme.typography.labelLarge)
            cinemas.forEach { cinema ->
                ListItem(
                    headlineContent = { Text(cinema.name) },
                    supportingContent = { cinema.address?.let { Text(it) } },
                    trailingContent = {
                        val lat = cinema.latitude
                        val lon = cinema.longitude
                        if (lat != null && lon != null) {
                            TextButton(onClick = {
                                openLink(context, "https://www.google.com/maps/search/?api=1&query=$lat,$lon")
                            }) { Text("На карте") }
                        }
                    }
                )
                HorizontalDivider()
            }
        }
        if (online.isNotEmpty()) {
            Text("Онлайн", style = MaterialTheme.typography.labelLarge)
            online.forEach { platform ->
                ListItem(
                    headlineContent = { Text(platform.name) },
                    trailingContent = {
                        val url = platform.url
                        if (!url.isNullOrBlank()) {
                            TextButton(onClick = { openLink(context, url) }) { Text("Открыть") }
                        }
                    }
                )
                HorizontalDivider()
            }
        }

        // --- отзывы ---
        Text("Отзывы (${reviews.size})", style = MaterialTheme.typography.titleMedium)
        if (reviews.isEmpty()) {
            Text("Отзывов пока нет")
        } else {
            val shown = if (showAllReviews) reviews else reviews.take(PREVIEW_REVIEWS)
            shown.forEach { review ->
                Column(Modifier.padding(vertical = 4.dp)) {
                    Text("${review.login}  ·  ${review.rating}/10", style = MaterialTheme.typography.labelLarge)
                    if (review.text.isNotBlank()) Text(review.text)
                }
                HorizontalDivider()
            }
            if (reviews.size > PREVIEW_REVIEWS) {
                TextButton(onClick = { showAllReviews = !showAllReviews }) {
                    Text(if (showAllReviews) "Скрыть" else "Показать все отзывы")
                }
            }
        }

        // --- форма своего отзыва ---
        Text(
            if (myReview == null) "Ваш отзыв" else "Ваш отзыв (можно изменить)",
            style = MaterialTheme.typography.titleMedium
        )
        Text("Оценка: $rating/10")
        Slider(
            value = rating.toFloat(),
            onValueChange = { rating = it.roundToInt() },
            valueRange = 1f..10f,
            steps = 8
        )
        OutlinedTextField(
            value = reviewText,
            onValueChange = { reviewText = it },
            label = { Text("Текст отзыва") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.saveReview(reviewText, rating) }) {
                Text(if (myReview == null) "Отправить отзыв" else "Сохранить изменения")
            }
            if (myReview != null) {
                OutlinedButton(onClick = { vm.deleteReview() }) { Text("Удалить") }
            }
        }
    }
}

private fun openLink(context: Context, rawUrl: String) {
    val url = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) rawUrl else "https://$rawUrl"
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Нет приложения для открытия ссылки", Toast.LENGTH_SHORT).show()
    }
}

private fun formatDuration(minutes: Int): String? {
    if (minutes <= 0) return null
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0 -> "$m мин"
        m == 0 -> "$h ч"
        else -> "$h ч $m мин"
    }
}
