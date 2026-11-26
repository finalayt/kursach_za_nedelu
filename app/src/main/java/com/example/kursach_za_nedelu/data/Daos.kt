package com.example.kursach_za_nedelu.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE login = :login LIMIT 1")
    suspend fun findByLogin(login: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun findById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    fun observeById(id: Long): Flow<UserEntity?>

    @Query("UPDATE users SET name = :name, email = :email, phone = :phone WHERE id = :id")
    suspend fun updateProfile(id: Long, name: String, email: String, phone: String)

    @Query("UPDATE users SET avatarPath = :path WHERE id = :id")
    suspend fun updateAvatar(id: Long, path: String?)

    @Query("UPDATE users SET passwordHash = :hash, salt = :salt WHERE id = :id")
    suspend fun updatePassword(id: Long, hash: String, salt: String)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int
}

@Dao
interface GenreDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(genres: List<GenreEntity>): List<Long>

    @Query("SELECT * FROM genres ORDER BY name")
    fun observeAll(): Flow<List<GenreEntity>>

    @Query("SELECT COUNT(*) FROM genres")
    suspend fun count(): Int
}

@Dao
interface DirectorDao {
    @Insert
    suspend fun insert(director: DirectorEntity): Long

    @Query("SELECT * FROM directors ORDER BY name")
    fun observeAll(): Flow<List<DirectorEntity>>

    @Query("SELECT * FROM directors WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): DirectorEntity?

    @Query("SELECT * FROM directors WHERE nameLower = :nameLower LIMIT 1")
    suspend fun findByNameLower(nameLower: String): DirectorEntity?
}

@Dao
interface PlatformDao {
    @Insert
    suspend fun insert(platform: PlatformEntity): Long

    @Update
    suspend fun update(platform: PlatformEntity)

    @Delete
    suspend fun delete(platform: PlatformEntity)

    @Query("SELECT * FROM platforms ORDER BY name")
    fun observeAll(): Flow<List<PlatformEntity>>

    @Query("SELECT * FROM platforms WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): PlatformEntity?

    @Query("SELECT * FROM platforms WHERE type = 'OFFLINE' AND latitude IS NOT NULL AND longitude IS NOT NULL")
    suspend fun getCinemasWithCoordinates(): List<PlatformEntity>
}

@Dao
abstract class MovieDao {

    @Insert abstract suspend fun insert(movie: MovieEntity): Long
    @Update abstract suspend fun update(movie: MovieEntity)
    @Delete abstract suspend fun delete(movie: MovieEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertGenreLinks(links: List<MovieGenreCrossRef>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertPlatformLinks(links: List<MoviePlatformCrossRef>)

    @Query("DELETE FROM movie_genre WHERE movieId = :movieId")
    abstract suspend fun clearGenreLinks(movieId: Long)

    @Query("DELETE FROM movie_platform WHERE movieId = :movieId")
    abstract suspend fun clearPlatformLinks(movieId: Long)

    /** Добавление фильма вместе со связями (карточка админа). */
    @Transaction
    open suspend fun insertWithLinks(
        movie: MovieEntity, genreIds: List<Long>, platformIds: List<Long>
    ): Long {
        val id = insert(movie)
        insertGenreLinks(genreIds.map { MovieGenreCrossRef(id, it) })
        insertPlatformLinks(platformIds.map { MoviePlatformCrossRef(id, it) })
        return id
    }

    /** Редактирование фильма вместе со связями. */
    @Transaction
    open suspend fun updateWithLinks(
        movie: MovieEntity, genreIds: List<Long>, platformIds: List<Long>
    ) {
        update(movie)
        clearGenreLinks(movie.id)
        clearPlatformLinks(movie.id)
        insertGenreLinks(genreIds.map { MovieGenreCrossRef(movie.id, it) })
        insertPlatformLinks(platformIds.map { MoviePlatformCrossRef(movie.id, it) })
    }

    @Transaction
    @Query("SELECT * FROM movies WHERE id = :id")
    abstract fun observeDetails(id: Long): Flow<MovieWithDetails?>

    @Transaction
    @Query("SELECT * FROM movies WHERE id = :id")
    abstract suspend fun getDetails(id: Long): MovieWithDetails?

    @Query("SELECT * FROM movies ORDER BY title")
    abstract fun observeAll(): Flow<List<MovieEntity>>

    /** Поиск по названию и фильтрам. Любой параметр можно передать как null (или "" для query). */
    @Query(
        """
        SELECT * FROM movies
        WHERE (:query = '' OR titleLower LIKE '%' || :query || '%')
          AND (:yearFrom IS NULL OR year >= :yearFrom)
          AND (:yearTo IS NULL OR year <= :yearTo)
          AND (:minRating IS NULL OR avgRating >= :minRating)
          AND (:directorId IS NULL OR directorId = :directorId)
          AND (:genreId IS NULL OR id IN (SELECT movieId FROM movie_genre WHERE genreId = :genreId))
        ORDER BY avgRating DESC, year DESC
        """
    )
    abstract fun search(
        query: String,            // передавать уже в нижнем регистре: query.trim().lowercase()
        yearFrom: Int?, yearTo: Int?,
        minRating: Double?,
        directorId: Long?,
        genreId: Long?
    ): Flow<List<MovieEntity>>

    /**
     * Поиск по слову: в названии фильма, жанре, имени автора (режиссёра) или названии площадки/кинотеатра.
     * query передавать в нижнем регистре.
     */
    @Query(
        """
        SELECT DISTINCT m.* FROM movies m
        LEFT JOIN directors d ON d.id = m.directorId
        LEFT JOIN movie_genre mg ON mg.movieId = m.id
        LEFT JOIN genres g ON g.id = mg.genreId
        LEFT JOIN movie_platform mp ON mp.movieId = m.id
        LEFT JOIN platforms p ON p.id = mp.platformId
        WHERE m.titleLower LIKE '%' || :query || '%'
           OR d.nameLower LIKE '%' || :query || '%'
           OR g.nameLower LIKE '%' || :query || '%'
           OR p.nameLower LIKE '%' || :query || '%'
        ORDER BY m.avgRating DESC, m.year DESC
        """
    )
    abstract fun searchByText(query: String): Flow<List<MovieEntity>>

    /** Новинки: последние по году выпуска, затем по дате добавления. */
    @Query("SELECT * FROM movies ORDER BY year DESC, addedAt DESC LIMIT :limit")
    abstract fun observeNewest(limit: Int = 10): Flow<List<MovieEntity>>

    /** Популярное: больше всего оценок, затем выше рейтинг. */
    @Query("SELECT * FROM movies ORDER BY ratingsCount DESC, avgRating DESC, title LIMIT :limit")
    abstract fun observePopular(limit: Int = 10): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies ORDER BY RANDOM() LIMIT 1")
    abstract suspend fun getRandom(): MovieEntity?

    /**
     * Рекомендации: фильмы жанров, которые есть в избранном пользователя,
     * кроме уже избранных и просмотренных, лучшие по рейтингу.
     */
    @Query(
        """
        SELECT DISTINCT m.* FROM movies m
        JOIN movie_genre mg ON mg.movieId = m.id
        WHERE mg.genreId IN (
            SELECT mg2.genreId FROM movie_genre mg2
            JOIN favorites f ON f.movieId = mg2.movieId
            WHERE f.userId = :userId
        )
        AND m.id NOT IN (SELECT movieId FROM favorites WHERE userId = :userId)
        AND m.id NOT IN (SELECT movieId FROM watched WHERE userId = :userId)
        ORDER BY m.avgRating DESC
        LIMIT :limit
        """
    )
    abstract fun observeRecommendations(userId: Long, limit: Int = 10): Flow<List<MovieEntity>>

    @Query("SELECT COUNT(*) FROM movies")
    abstract suspend fun count(): Int
}

@Dao
abstract class ReviewDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsert(review: ReviewEntity)

    @Query("DELETE FROM reviews WHERE id = :id")
    abstract suspend fun deleteById(id: Long)

    @Query(
        """
        SELECT r.id AS id, COALESCE(NULLIF(u.name, ''), u.login) AS login, r.text AS text, r.rating AS rating, r.createdAt AS createdAt
        FROM reviews r JOIN users u ON u.id = r.userId
        WHERE r.movieId = :movieId
        ORDER BY r.createdAt DESC
        """
    )
    abstract fun observeForMovie(movieId: Long): Flow<List<ReviewView>>

    @Query(
        """
        SELECT r.id AS reviewId, r.movieId AS movieId, m.title AS movieTitle,
               r.rating AS rating, r.text AS text, r.createdAt AS createdAt
        FROM reviews r JOIN movies m ON m.id = r.movieId
        WHERE r.userId = :userId
        ORDER BY r.createdAt DESC
        """
    )
    abstract fun observeByUser(userId: Long): Flow<List<UserReviewView>>

    @Query(
        """
        SELECT r.id AS reviewId, r.movieId AS movieId, m.title AS movieTitle,
               COALESCE(NULLIF(u.name, ''), u.login) AS author,
               r.rating AS rating, r.text AS text, r.createdAt AS createdAt
        FROM reviews r
        JOIN movies m ON m.id = r.movieId
        JOIN users u ON u.id = r.userId
        ORDER BY r.createdAt DESC
        """
    )
    abstract fun observeAllForAdmin(): Flow<List<AdminReviewView>>

    @Query("UPDATE reviews SET text = :text, rating = :rating WHERE id = :id")
    abstract suspend fun updateTextAndRating(id: Long, text: String, rating: Int)

    /** Правка отзыва администратором с пересчётом рейтинга фильма. */
    @Transaction
    open suspend fun editReview(id: Long, movieId: Long, text: String, rating: Int) {
        updateTextAndRating(id, text, rating)
        recalcMovieRating(movieId)
    }

    /** Удаление отзыва администратором с пересчётом рейтинга фильма. */
    @Transaction
    open suspend fun deleteReviewById(id: Long, movieId: Long) {
        deleteById(id)
        recalcMovieRating(movieId)
    }

    @Query("SELECT * FROM reviews WHERE userId = :userId AND movieId = :movieId LIMIT 1")
    abstract fun observeUserReview(userId: Long, movieId: Long): Flow<ReviewEntity?>

    @Query("SELECT * FROM reviews WHERE userId = :userId AND movieId = :movieId LIMIT 1")
    abstract suspend fun findByUserAndMovie(userId: Long, movieId: Long): ReviewEntity?

    @Query(
        """
        UPDATE movies SET
            avgRating = IFNULL((SELECT AVG(rating) FROM reviews WHERE movieId = :movieId), 0),
            ratingsCount = (SELECT COUNT(*) FROM reviews WHERE movieId = :movieId)
        WHERE id = :movieId
        """
    )
    abstract suspend fun recalcMovieRating(movieId: Long)

    /** Сохранить отзыв и сразу пересчитать средний рейтинг фильма. */
    @Transaction
    open suspend fun saveReview(review: ReviewEntity) {
        upsert(review)
        recalcMovieRating(review.movieId)
    }

    @Transaction
    open suspend fun removeReview(review: ReviewEntity) {
        deleteById(review.id)
        recalcMovieRating(review.movieId)
    }
}

@Dao
interface UserMovieDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(item: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND movieId = :movieId")
    suspend fun removeFavorite(userId: Long, movieId: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND movieId = :movieId)")
    fun observeIsFavorite(userId: Long, movieId: Long): Flow<Boolean>

    @Query(
        """
        SELECT m.* FROM movies m JOIN favorites f ON f.movieId = m.id
        WHERE f.userId = :userId ORDER BY m.title
        """
    )
    fun observeFavorites(userId: Long): Flow<List<MovieEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addWatched(item: WatchedEntity)

    @Query("DELETE FROM watched WHERE userId = :userId AND movieId = :movieId")
    suspend fun removeWatched(userId: Long, movieId: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM watched WHERE userId = :userId AND movieId = :movieId)")
    fun observeIsWatched(userId: Long, movieId: Long): Flow<Boolean>
}
