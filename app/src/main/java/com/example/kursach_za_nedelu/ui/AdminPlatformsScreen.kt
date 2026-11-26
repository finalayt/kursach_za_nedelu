package com.example.kursach_za_nedelu.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kursach_za_nedelu.data.PlatformEntity
import com.example.kursach_za_nedelu.data.PlatformType

@Composable
fun AdminPlatformsScreen(adminVm: AdminViewModel, onBack: () -> Unit) {
    val platforms by adminVm.platforms.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<PlatformEntity?>(null) }
    var deleting by remember { mutableStateOf<PlatformEntity?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("← Назад") }
            Button(onClick = { editing = null; showDialog = true }) { Text("Добавить") }
        }
        Text("Площадки (${platforms.size})", style = MaterialTheme.typography.titleLarge)

        LazyColumn {
            items(platforms, key = { it.id }) { platform ->
                ListItem(
                    headlineContent = { Text(platform.name) },
                    supportingContent = {
                        val kind = if (platform.type == PlatformType.ONLINE) "Онлайн" else "Кинотеатр"
                        val extra = (if (platform.type == PlatformType.ONLINE) platform.url else platform.address)
                        Text(listOfNotNull(kind, extra).joinToString("  ·  "))
                    },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { editing = platform; showDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Изменить")
                            }
                            IconButton(onClick = { deleting = platform }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить")
                            }
                        }
                    },
                    modifier = Modifier.clickable { editing = platform; showDialog = true }
                )
                HorizontalDivider()
            }
        }
    }

    if (showDialog) {
        PlatformDialog(
            initial = editing,
            onDismiss = { showDialog = false },
            onSave = { platform, onResult -> adminVm.savePlatform(platform, onResult) }
        )
    }

    deleting?.let { platform ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Удалить площадку?") },
            text = { Text("«${platform.name}» исчезнет из списка «Где посмотреть» у всех фильмов.") },
            confirmButton = {
                TextButton(onClick = { adminVm.deletePlatform(platform); deleting = null }) { Text("Удалить") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun PlatformDialog(
    initial: PlatformEntity?,
    onDismiss: () -> Unit,
    onSave: (PlatformEntity, (String?) -> Unit) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: PlatformType.ONLINE) }
    var url by remember { mutableStateOf(initial?.url ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var lat by remember { mutableStateOf(initial?.latitude?.toString() ?: "") }
    var lon by remember { mutableStateOf(initial?.longitude?.toString() ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    fun submit() {
        val n = name.trim()
        val la = lat.trim().replace(',', '.').toDoubleOrNull()
        val lo = lon.trim().replace(',', '.').toDoubleOrNull()
        val hasCoords = lat.isNotBlank() || lon.isNotBlank()
        when {
            n.isEmpty() -> error = "Введите название"
            type == PlatformType.OFFLINE && hasCoords &&
                (la == null || lo == null || la !in -90.0..90.0 || lo !in -180.0..180.0) ->
                error = "Некорректные координаты"
            else -> {
                val online = type == PlatformType.ONLINE
                val platform = PlatformEntity(
                    id = initial?.id ?: 0,
                    name = n,
                    type = type,
                    url = if (online) url.trim().ifEmpty { null } else null,
                    address = if (online) null else address.trim().ifEmpty { null },
                    latitude = if (online) null else la,
                    longitude = if (online) null else lo
                )
                onSave(platform) { err -> if (err == null) onDismiss() else error = err }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новая площадка" else "Редактирование площадки") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Название") }, singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == PlatformType.ONLINE,
                        onClick = { type = PlatformType.ONLINE },
                        label = { Text("Онлайн") }
                    )
                    FilterChip(
                        selected = type == PlatformType.OFFLINE,
                        onClick = { type = PlatformType.OFFLINE },
                        label = { Text("Кинотеатр") }
                    )
                }
                if (type == PlatformType.ONLINE) {
                    OutlinedTextField(
                        value = url, onValueChange = { url = it },
                        label = { Text("Ссылка") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                    )
                } else {
                    OutlinedTextField(
                        value = address, onValueChange = { address = it },
                        label = { Text("Адрес") }, singleLine = true
                    )
                    OutlinedTextField(
                        value = lat, onValueChange = { lat = it },
                        label = { Text("Широта") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = lon, onValueChange = { lon = it },
                        label = { Text("Долгота") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(onClick = { submit() }) { Text("Сохранить") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
