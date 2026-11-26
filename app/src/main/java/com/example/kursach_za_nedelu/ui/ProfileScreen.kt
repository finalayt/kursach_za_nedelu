package com.example.kursach_za_nedelu.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kursach_za_nedelu.data.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ProfileScreen(
    authVm: AuthViewModel,
    profileVm: ProfileViewModel,
    onOpenFavorites: () -> Unit,
    onOpenRatings: () -> Unit,
    onOpenAdmin: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val user by profileVm.user.collectAsState()
    val message by profileVm.message.collectAsState()

    // поля заполняются один раз, когда пользователь загрузился из базы
    var name by remember(user?.id) { mutableStateOf(user?.name ?: "") }
    var email by remember(user?.id) { mutableStateOf(user?.email ?: "") }
    var phone by remember(user?.id) { mutableStateOf(user?.phone ?: "") }
    var showPasswordDialog by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) profileVm.changeAvatar(uri)
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- верх: аватар слева, данные справа ---
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            AvatarBox(
                path = user?.avatarPath,
                onClick = { picker.launch(arrayOf("image/*")) }
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Имя") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Почта") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone, onValueChange = { phone = it },
                    label = { Text("Телефон") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Button(onClick = { profileVm.saveProfile(name, email, phone) }) { Text("Сохранить") }
        message?.let { Text(it) }

        // --- разделы снизу, выход последним ---
        Column {
            HorizontalDivider()
            ProfileRow("Избранные фильмы", onClick = onOpenFavorites)
            ProfileRow("Мои оценки", onClick = onOpenRatings)
            ProfileRow("Сменить пароль", onClick = { showPasswordDialog = true })
            if (user?.role == UserRole.ADMIN) {
                ProfileRow("Админ-панель", onClick = onOpenAdmin)
            }
            ProfileRow(
                "Выйти",
                color = MaterialTheme.colorScheme.error,
                onClick = { authVm.logout(); onLoggedOut() }
            )
        }
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            profileVm = profileVm,
            onDismiss = { showPasswordDialog = false }
        )
    }
}

@Composable
private fun AvatarBox(path: String?, onClick: () -> Unit) {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = path) {
        value = if (path == null) null else withContext(Dispatchers.IO) {
            BitmapFactory.decodeFile(path)?.asImageBitmap()
        }
    }
    Box(
        modifier = Modifier
            .size(110.dp)
            .clip(CircleShape)
            .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = "Аватар",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text("Добавить\nфото", textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ProfileRow(title: String, color: Color = Color.Unspecified, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title, color = color) },
        modifier = Modifier.clickable(onClick = onClick)
    )
    HorizontalDivider()
}

@Composable
private fun ChangePasswordDialog(profileVm: ProfileViewModel, onDismiss: () -> Unit) {
    var old by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Смена пароля") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = old, onValueChange = { old = it },
                    label = { Text("Текущий пароль") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                OutlinedTextField(
                    value = new, onValueChange = { new = it },
                    label = { Text("Новый пароль") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                OutlinedTextField(
                    value = confirm, onValueChange = { confirm = it },
                    label = { Text("Повторите новый пароль") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                profileVm.changePassword(old, new, confirm) { err ->
                    if (err == null) onDismiss() else error = err
                }
            }) { Text("Изменить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
