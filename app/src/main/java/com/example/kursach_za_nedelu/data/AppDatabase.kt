
package com.example.kursach_za_nedelu.data


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class, GenreEntity::class, DirectorEntity::class, MovieEntity::class,
        PlatformEntity::class, MovieGenreCrossRef::class, MoviePlatformCrossRef::class,
        ReviewEntity::class, FavoriteEntity::class, WatchedEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun genreDao(): GenreDao
    abstract fun directorDao(): DirectorDao
    abstract fun platformDao(): PlatformDao
    abstract fun movieDao(): MovieDao
    abstract fun reviewDao(): ReviewDao
    abstract fun userMovieDao(): UserMovieDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, "moviefinder.db"
                )
                    .fallbackToDestructiveMigration() // на время разработки; потом заменить на миграции
                    .build()
                    .also { instance = it }
            }
    }
}
