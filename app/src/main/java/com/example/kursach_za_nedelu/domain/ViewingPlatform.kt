package com.example.kursach_za_nedelu.domain

import com.example.kursach_za_nedelu.data.PlatformEntity
import com.example.kursach_za_nedelu.data.PlatformType

/**
 * Место просмотра фильма. Закрытая иерархия: онлайн-сервис или кинотеатр.
 * Интерфейс получает подпись и действие через полиморфные методы.
 */
sealed class ViewingPlatform(val id: Long, val name: String) {

    /** Вторая строка в списке (адрес, тип площадки). */
    abstract fun subtitle(): String

    /** Подпись кнопки или null, если действия нет. */
    abstract fun actionLabel(): String?

    /** Ссылка, которую открывает кнопка, или null. */
    abstract fun actionUrl(): String?

    companion object {
        fun from(entity: PlatformEntity): ViewingPlatform = when (entity.type) {
            PlatformType.ONLINE -> OnlineService(entity.id, entity.name, entity.url)
            PlatformType.OFFLINE -> Cinema(
                entity.id, entity.name, entity.address, entity.latitude, entity.longitude
            )
        }
    }
}

/** Онлайн-сервис (сайт или приложение). */
class OnlineService(id: Long, name: String, val url: String?) : ViewingPlatform(id, name) {
    override fun subtitle(): String = "Онлайн-сервис"
    override fun actionLabel(): String? = if (url.isNullOrBlank()) null else "Открыть"
    override fun actionUrl(): String? = url?.takeIf { it.isNotBlank() }
}

/** Кинотеатр с адресом и координатами. */
class Cinema(
    id: Long,
    name: String,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?
) : ViewingPlatform(id, name) {

    val hasCoordinates: Boolean get() = latitude != null && longitude != null

    override fun subtitle(): String = address ?: "Адрес не указан"
    override fun actionLabel(): String? = if (hasCoordinates) "На карте" else null
    override fun actionUrl(): String? =
        if (hasCoordinates) "https://www.google.com/maps/search/?api=1&query=$latitude,$longitude" else null
}
