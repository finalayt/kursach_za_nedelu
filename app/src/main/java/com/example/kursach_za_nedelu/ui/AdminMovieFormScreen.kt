package com.example.kursach_za_nedelu.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kursach_za_nedelu.data.PlatformType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminMovieFormScreen(
    movieId: Long,
    onBack: () -> Unit,
    vm: AdminMovieFormViewModel = viewModel()
) {
    LaunchedEffect(movieId) { vm.load(movieId) }

    val genres by vm.genres.collectAsState()
    val platforms by vm.platforms.collectAsState()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.setPoster(uri)
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Назад") }
        Text(
            if (movieId == 0L) "Новый фильм" else "Редактирование фильма",
            style = MaterialTheme.typography.titleLarge
        )

        // --- обложка ---
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            PosterImage(
                path = vm.posterPath,
                modifier = Modifier
                    .width(120.dp)
                    .height(170.dp)
                    .clickable { picker.launch(arrayOf("image/*")) }
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { picker.launch(arrayOf("image/*")) }) { Text("Выбрать обложку") }
                if (vm.posterPath != null) {
                    TextButton(onClick = { vm.removePoster() }) { Text("Убрать обложку") }
                }
            }
        }

        // --- основные поля ---
        OutlinedTextField(
            value = vm.title, onValueChange = { vm.title = it },
            label = { Text("Название") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = vm.year, onValueChange = { vm.year = it.filter(Char::isDigit).take(4) },
                label = { Text("Год") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = vm.duration, onValueChange = { vm.duration = it.filter(Char::isDigit).take(4) },
                label = { Text("Длительность, мин") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = vm.director, onValueChange = { vm.director = it },
            label = { Text("Автор (режиссёр)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = vm.description, onValueChange = { vm.description = it },
            label = { Text("Описание") }, minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        // --- жанры ---
        Text("Жанры", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            genres.forEach { genre ->
                FilterChip(
                    selected = genre.id in vm.selectedGenres,
                    onClick = { vm.toggleGenre(genre.id) },
                    label = { Text(genre.name) }
                )
            }
        }

        // --- онлайн-площадки ---
        val online = platforms.filter { it.type == PlatformType.ONLINE }
        val cinemas = platforms.filter { it.type == PlatformType.OFFLINE }

        Text("Онлайн-сервисы", style = MaterialTheme.typography.titleMedium)
        if (online.isEmpty()) {
            Text("Онлайн-сервисов пока нет, добавьте их в разделе «Площадки»")
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                online.forEach { platform ->
                    FilterChip(
                        selected = platform.id in vm.selectedPlatforms,
                        onClick = { vm.togglePlatform(platform.id) },
                        label = { Text(platform.name) }
                    )
                }
            }
        }

        // --- кинотеатры, где фильм идёт сейчас ---
        Text("Кинотеатры, где идёт сейчас", style = MaterialTheme.typography.titleMedium)
        if (cinemas.isEmpty()) {
            Text("Кинотеатров пока нет, добавьте их в разделе «Площадки»")
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cinemas.forEach { cinema ->
                    FilterChip(
                        selected = cinema.id in vm.selectedPlatforms,
                        onClick = { vm.togglePlatform(cinema.id) },
                        label = { Text(cinema.name) }
                    )
                }
            }
        }

        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.save(onDone = onBack) }) { Text("Сохранить") }
            OutlinedButton(onClick = onBack) { Text("Отмена") }
        }
    }
}
