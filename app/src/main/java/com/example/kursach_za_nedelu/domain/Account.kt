package com.example.kursach_za_nedelu.domain

import com.example.kursach_za_nedelu.data.UserEntity
import com.example.kursach_za_nedelu.data.UserRole

/**
 * Абстрактная учётная запись. Общие данные хранит базовый класс,
 * а права доступа определяют наследники (полиморфизм).
 */
abstract class Account(
    val id: Long,
    val login: String,
    val displayName: String
) {
    abstract val role: UserRole

    /** Может ли пользователь управлять фильмами, отзывами и площадками. */
    abstract fun canManageContent(): Boolean

    /** Писать отзывы могут все, наследник может переопределить правило. */
    open fun canWriteReviews(): Boolean = true

    companion object {
        /** Фабричный метод: по сущности из базы создаёт объект нужного класса. */
        fun from(entity: UserEntity): Account {
            val name = entity.name.ifBlank { entity.login }
            return when (entity.role) {
                UserRole.ADMIN -> Administrator(entity.id, entity.login, name)
                UserRole.USER -> RegularUser(entity.id, entity.login, name)
            }
        }
    }
}

/** Обычный пользователь: ищет фильмы, пишет отзывы, ведёт избранное. */
class RegularUser(id: Long, login: String, displayName: String) :
    Account(id, login, displayName) {
    override val role: UserRole = UserRole.USER
    override fun canManageContent(): Boolean = false
}

/** Администратор: дополнительно управляет содержимым приложения. */
class Administrator(id: Long, login: String, displayName: String) :
    Account(id, login, displayName) {
    override val role: UserRole = UserRole.ADMIN
    override fun canManageContent(): Boolean = true
}
