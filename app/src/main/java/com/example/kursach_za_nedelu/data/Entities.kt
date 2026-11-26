package com.example.kursach_za_nedelu.data

import androidx.room.*

enum class UserRole { USER, ADMIN }
enum class PlatformType { ONLINE, OFFLINE }

@Entity(tableName = "users", indices = [Index(value = ["login"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val login: String,
    val passwordHash: String,
    val salt: String,
    val role: UserRole = UserRole.USER,
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val avatarPath: String? = null
)

@Entity(tableName = "genres", indices = [Index(value = ["name"], unique = true)])
data class GenreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val nameLower: String = name.lowercase() // для поиска без учёта регистра
)

@Entity(tableName = "directors")
data class DirectorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val nameLower: String = name.lowercase() // для поиска без учёта регистра
)

@Entity(
    tableName = "movies",
    foreignKeys = [ForeignKey(
        entity = DirectorEntity::class,
        parentColumns = ["id"], childColumns = ["directorId"],
        onDelete = ForeignKey.SET_NULL
    )],
    indices = [Index("directorId"), Index("year"), Index("titleLower")]
)
data class MovieEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val year: Int,
    val posterPath: String? = null,      // путь к файлу обложки на устройстве
    val durationMinutes: Int = 0,
    val directorId: Long? = null,
    val avgRating: Double = 0.0,
    val ratingsCount: Int = 0,
    val addedAt: Long = System.currentTimeMillis(),
    // LIKE в SQLite не учитывает регистр только для латиницы, поэтому ищем по этому полю
    val titleLower: String = title.lowercase()
)

@Entity(
    tableName = "platforms",
    indices = [Index(value = ["name"], unique = true)]
)
data class PlatformEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: PlatformType,
    val url: String? = null,       // для онлайн-сервисов
    val address: String? = null,   // для кинотеатров
    val latitude: Double? = null,
    val longitude: Double? = null,
    val nameLower: String = name.lowercase() // для поиска без учёта регистра
)

@Entity(
    tableName = "movie_genre",
    primaryKeys = ["movieId", "genreId"],
    foreignKeys = [
        ForeignKey(MovieEntity::class, ["id"], ["movieId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(GenreEntity::class, ["id"], ["genreId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("genreId")]
)
data class MovieGenreCrossRef(val movieId: Long, val genreId: Long)

@Entity(
    tableName = "movie_platform",
    primaryKeys = ["movieId", "platformId"],
    foreignKeys = [
        ForeignKey(MovieEntity::class, ["id"], ["movieId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(PlatformEntity::class, ["id"], ["platformId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("platformId")]
)
data class MoviePlatformCrossRef(val movieId: Long, val platformId: Long)

@Entity(
    tableName = "reviews",
    foreignKeys = [
        ForeignKey(UserEntity::class, ["id"], ["userId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(MovieEntity::class, ["id"], ["movieId"], onDelete = ForeignKey.CASCADE)
    ],
    // один пользователь - один отзыв на фильм
    indices = [Index(value = ["userId", "movieId"], unique = true), Index("movieId")]
)
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val movieId: Long,
    val text: String,
    val rating: Int, // 1..10
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "favorites",
    primaryKeys = ["userId", "movieId"],
    foreignKeys = [
        ForeignKey(UserEntity::class, ["id"], ["userId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(MovieEntity::class, ["id"], ["movieId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("movieId")]
)
data class FavoriteEntity(val userId: Long, val movieId: Long)

@Entity(
    tableName = "watched",
    primaryKeys = ["userId", "movieId"],
    foreignKeys = [
        ForeignKey(UserEntity::class, ["id"], ["userId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(MovieEntity::class, ["id"], ["movieId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("movieId")]
)
data class WatchedEntity(val userId: Long, val movieId: Long)

// ---------- Результаты запросов с отношениями ----------

data class MovieWithDetails(
    @Embedded val movie: MovieEntity,
    @Relation(parentColumn = "directorId", entityColumn = "id")
    val director: DirectorEntity?,
    @Relation(
        parentColumn = "id", entityColumn = "id",
        associateBy = Junction(MovieGenreCrossRef::class, parentColumn = "movieId", entityColumn = "genreId")
    )
    val genres: List<GenreEntity>,
    @Relation(
        parentColumn = "id", entityColumn = "id",
        associateBy = Junction(MoviePlatformCrossRef::class, parentColumn = "movieId", entityColumn = "platformId")
    )
    val platforms: List<PlatformEntity>
)

/** Отзыв для показа в списке: без хэша пароля автора. */
data class ReviewView(
    val id: Long,
    val login: String,
    val text: String,
    val rating: Int,
    val createdAt: Long
)

/** Оценка пользователя для списка "Мои оценки". */
data class UserReviewView(
    val reviewId: Long,
    val movieId: Long,
    val movieTitle: String,
    val rating: Int,
    val text: String,
    val createdAt: Long
)

/** Отзыв для админ-панели: с названием фильма и автором. */
data class AdminReviewView(
    val reviewId: Long,
    val movieId: Long,
    val movieTitle: String,
    val author: String,
    val rating: Int,
    val text: String,
    val createdAt: Long
)
