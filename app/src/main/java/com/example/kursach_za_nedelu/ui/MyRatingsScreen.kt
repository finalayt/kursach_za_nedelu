package com.example.kursach_za_nedelu.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MyRatingsScreen(profileVm: ProfileViewModel, onBack: () -> Unit) {
    val reviews by profileVm.myReviews.collectAsState()
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text("← Назад") }
        Text("Мои оценки", style = MaterialTheme.typography.titleLarge)

        if (reviews.isEmpty()) {
            Text("Вы пока ничего не оценивали")
        } else {
            LazyColumn {
                items(reviews, key = { it.reviewId }) { review ->
                    ListItem(
                        overlineContent = { Text(dateFormat.format(Date(review.createdAt))) },
                        headlineContent = { Text("${review.movieTitle}  ·  ${review.rating}/10") },
                        supportingContent = {
                            if (review.text.isNotBlank()) Text(review.text)
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
