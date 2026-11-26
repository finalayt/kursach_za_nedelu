package com.example.kursach_za_nedelu.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SettingsScreen(
    // ViewModel привязан к Activity, чтобы MainActivity видела смену темы
    vm: SettingsViewModel = viewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
) {
    val dark by vm.darkTheme.collectAsState()
    val isDark = dark ?: isSystemInDarkTheme()

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Настройки", style = MaterialTheme.typography.titleLarge)
        HorizontalDivider()
        ListItem(
            headlineContent = { Text("Тёмная тема") },
            trailingContent = {
                Switch(checked = isDark, onCheckedChange = { vm.setDarkTheme(it) })
            }
        )
        HorizontalDivider()
    }
}
