package com.example.kursach_za_nedelu.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kursach_za_nedelu.data.AdminReviewView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminReviewsScreen(adminVm: AdminViewModel, onBack: () -> Unit) {
    val reviews by adminVm.reviews.collectAsState()
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()) }
    var editing by remember { mutableStateOf<AdminReviewView?>(null) }
    var deleting by remember { mutableStateOf<AdminReviewView?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text("← Назад") }
        Text("Отзывы (${reviews.size})", style = MaterialTheme.typography.titleLarge)

        if (reviews.isEmpty()) {
            Text("Отзывов пока нет")
        } else {
            LazyColumn {
                items(reviews, key = { it.reviewId }) { review ->
                    ListItem(
                        overlineContent = {
                            Text("${review.movieTitle}  ·  ${dateFormat.format(Date(review.createdAt))}")
                        },
                        headlineContent = { Text("${review.author}  ·  ${review.rating}/10") },
                        supportingContent = { if (review.text.isNotBlank()) Text(review.text) },
                        trailingContent = {
                            Row {
                                IconButton(onClick = { editing = review }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Изменить")
                                }
                                IconButton(onClick = { deleting = review }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                                }
                            }
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    editing?.let { review ->
        EditReviewDialog(
            review = review,
            onDismiss = { editing = null },
            onSave = { text, rating ->
                adminVm.editReview(review, text, rating)
                editing = null
            }
        )
    }

    deleting?.let { review ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Удалить отзыв?") },
            text = { Text("Отзыв пользователя ${review.author} на «${review.movieTitle}» будет удалён.") },
            confirmButton = {
                TextButton(onClick = { adminVm.deleteReview(review); deleting = null }) { Text("Удалить") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun EditReviewDialog(
    review: AdminReviewView,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var text by remember { mutableStateOf(review.text) }
    var rating by remember { mutableStateOf(review.rating.toString()) }
    val ratingValue = rating.toIntOrNull()
    val valid = ratingValue != null && ratingValue in 1..10

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редактирование отзыва") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text, onValueChange = { text = it },
                    label = { Text("Текст отзыва") }, minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rating, onValueChange = { rating = it.filter(Char::isDigit).take(2) },
                    label = { Text("Оценка (1–10)") }, singleLine = true,
                    isError = !valid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = { onSave(text.trim(), ratingValue!!) }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
