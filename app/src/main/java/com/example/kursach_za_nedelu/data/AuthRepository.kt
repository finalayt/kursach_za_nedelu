package com.example.kursach_za_nedelu.data

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class AuthRepository(
    private val db: AppDatabase,
    private val session: SessionManager
) {
    private val userDao get() = db.userDao()

    suspend fun register(login: String, password: String, confirm: String): AuthResult {
        val name = normalize(login)
        when {
            name.length < 3 -> return AuthResult.Error("Логин должен быть не короче 3 символов")
            password.length < 6 -> return AuthResult.Error("Пароль должен быть не короче 6 символов")
            password != confirm -> return AuthResult.Error("Пароли не совпадают")
        }
        if (userDao.findByLogin(name) != null) {
            return AuthResult.Error("Такой логин уже занят")
        }
        val salt = PasswordHasher.newSalt()
        val user = UserEntity(
            login = name,
            name = login.trim(),
            passwordHash = PasswordHasher.hash(password, salt),
            salt = salt,
            role = UserRole.USER // админа через регистрацию создать нельзя
        )
        return try {
            val id = userDao.insert(user)
            session.save(id)
            AuthResult.Success(user.copy(id = id))
        } catch (e: Exception) {
            AuthResult.Error("Не удалось создать пользователя")
        }
    }

    suspend fun login(login: String, password: String): AuthResult {
        val user = userDao.findByLogin(normalize(login))
        // одно и то же сообщение для "нет такого логина" и "неверный пароль"
        if (user == null || !PasswordHasher.verify(password, user.salt, user.passwordHash)) {
            return AuthResult.Error("Неверный логин или пароль")
        }
        session.save(user.id)
        return AuthResult.Success(user)
    }

    /** Восстановить пользователя из сохранённой сессии (null, если не входил). */
    suspend fun restoreSession(): UserEntity? {
        val id = session.getUserId()
        if (id == -1L) return null
        val user = userDao.findById(id)
        if (user == null) session.clear()
        return user
    }

    /** Возвращает текст ошибки или null, если пароль успешно изменён. */
    suspend fun changePassword(
        userId: Long, oldPassword: String, newPassword: String, confirm: String
    ): String? {
        val user = userDao.findById(userId) ?: return "Пользователь не найден"
        return when {
            !PasswordHasher.verify(oldPassword, user.salt, user.passwordHash) ->
                "Текущий пароль указан неверно"
            newPassword.length < 6 -> "Новый пароль должен быть не короче 6 символов"
            newPassword != confirm -> "Пароли не совпадают"
            else -> {
                val salt = PasswordHasher.newSalt()
                userDao.updatePassword(userId, PasswordHasher.hash(newPassword, salt), salt)
                null
            }
        }
    }

    fun logout() = session.clear()

    private fun normalize(login: String) = login.trim().lowercase()
}
