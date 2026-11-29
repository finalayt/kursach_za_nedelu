package com.example.kursach_za_nedelu.data

import com.example.kursach_za_nedelu.domain.LoginValidator
import com.example.kursach_za_nedelu.domain.PasswordValidator
import com.example.kursach_za_nedelu.domain.Validator

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

/** Регистрация, вход, смена пароля. Правила проверки передаются через конструктор. */
class AuthRepository(
    private val db: AppDatabase,
    private val session: SessionManager,
    private val loginValidator: Validator<String> = LoginValidator(),
    private val passwordValidator: Validator<String> = PasswordValidator()
) {
    private val userDao get() = db.userDao()

    suspend fun register(login: String, password: String, confirm: String): AuthResult {
        val name = normalize(login)
        loginValidator.validate(name)?.let { return AuthResult.Error(it) }
        passwordValidator.validate(password)?.let { return AuthResult.Error(it) }
        if (password != confirm) return AuthResult.Error("Пароли не совпадают")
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
        if (!PasswordHasher.verify(oldPassword, user.salt, user.passwordHash)) {
            return "Текущий пароль указан неверно"
        }
        passwordValidator.validate(newPassword)?.let { return it }
        if (newPassword != confirm) return "Пароли не совпадают"
        val salt = PasswordHasher.newSalt()
        userDao.updatePassword(userId, PasswordHasher.hash(newPassword, salt), salt)
        return null
    }

    fun logout() = session.clear()

    private fun normalize(login: String) = login.trim().lowercase()
}
