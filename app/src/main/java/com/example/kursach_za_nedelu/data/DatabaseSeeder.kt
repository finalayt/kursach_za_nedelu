package com.example.kursach_za_nedelu.data

/**
 * Начальное наполнение базы. Вызывается при старте приложения (App.onCreate).
 * Если данные уже есть, ничего не делает.
 */
object DatabaseSeeder {

    private data class SeedMovie(
        val title: String, val description: String, val year: Int, val durationMinutes: Int,
        val director: String, val genres: List<String>, val platforms: List<String>
    )

    private data class SeedReview(val movieTitle: String, val userLogin: String, val rating: Int, val text: String)

    suspend fun seedIfEmpty(db: AppDatabase) {
        if (db.genreDao().count() > 0) return

        // --- суперпользователь (поменять пароль перед сдачей!) ---
        val adminSalt = PasswordHasher.newSalt()
        db.userDao().insert(
            UserEntity(
                login = "admin",
                name = "Администратор",
                passwordHash = PasswordHasher.hash("admin123", adminSalt),
                salt = adminSalt,
                role = UserRole.ADMIN
            )
        )

        // --- демонстрационные пользователи (для отзывов), пароль demo123 ---
        val demoUsers = listOf("ivan" to "Иван", "maria" to "Мария", "alex" to "Алексей")
        val userIds = demoUsers.associate { (login, name) ->
            val salt = PasswordHasher.newSalt()
            login to db.userDao().insert(
                UserEntity(
                    login = login, name = name,
                    passwordHash = PasswordHasher.hash("demo123", salt), salt = salt
                )
            )
        }

        // --- жанры ---
        val genreNames = listOf(
            "Драма", "Комедия", "Боевик", "Фантастика", "Триллер",
            "Ужасы", "Криминал", "Приключения", "Мелодрама", "Анимация"
        )
        val genreIds = genreNames.zip(
            db.genreDao().insertAll(genreNames.map { GenreEntity(name = it) })
        ).toMap()

        // --- площадки (координаты кинотеатров примерные, заменить на реальные) ---
        val platforms = listOf(
            PlatformEntity(name = "Кинопоиск", type = PlatformType.ONLINE, url = "https://www.kinopoisk.ru"),
            PlatformEntity(name = "Иви", type = PlatformType.ONLINE, url = "https://www.ivi.ru"),
            PlatformEntity(name = "Okko", type = PlatformType.ONLINE, url = "https://okko.tv"),
            PlatformEntity(
                name = "Кинотеатр «Центр»", type = PlatformType.OFFLINE,
                address = "г. Минск, пр. Независимости, 1", latitude = 53.9045, longitude = 27.5615
            ),
            PlatformEntity(
                name = "Кинотеатр «Запад»", type = PlatformType.OFFLINE,
                address = "г. Минск, ул. Example, 10", latitude = 53.9078, longitude = 27.4310
            )
        )
        val platformIds = platforms.associate { it.name to db.platformDao().insert(it) }

        // --- фильмы ---
        val seed = listOf(
            SeedMovie("Побег из Шоушенка", "Банкир, осуждённый за убийство, десятилетиями держится в тюрьме и не теряет надежду выбраться.", 1994, 142, "Фрэнк Дарабонт", listOf("Драма"), listOf("Кинопоиск", "Иви")),
            SeedMovie("Начало", "Вор, способный проникать в сны, получает задание не украсть идею, а внедрить её.", 2010, 148, "Кристофер Нолан", listOf("Фантастика", "Боевик", "Триллер"), listOf("Кинопоиск", "Okko")),
            SeedMovie("Интерстеллар", "Группа исследователей отправляется через червоточину искать новый дом для человечества.", 2014, 169, "Кристофер Нолан", listOf("Фантастика", "Драма", "Приключения"), listOf("Кинопоиск", "Okko", "Кинотеатр «Центр»")),
            SeedMovie("Темный рыцарь", "Бэтмен сталкивается с хаотичным преступником, который проверяет Готэм на прочность.", 2008, 152, "Кристофер Нолан", listOf("Боевик", "Криминал", "Драма"), listOf("Иви", "Okko")),
            SeedMovie("Криминальное чтиво", "Несколько историй гангстеров и неудачников Лос-Анджелеса переплетаются в одно целое.", 1994, 154, "Квентин Тарантино", listOf("Криминал", "Драма"), listOf("Кинопоиск")),
            SeedMovie("Матрица", "Хакер узнаёт, что привычный мир — симуляция, и присоединяется к сопротивлению.", 1999, 136, "Лана и Лилли Вачовски", listOf("Фантастика", "Боевик"), listOf("Иви", "Okko")),
            SeedMovie("Унесённые призраками", "Девочка попадает в мир духов и должна спасти родителей, превращённых в свиней.", 2001, 125, "Хаяо Миядзаки", listOf("Анимация", "Приключения"), listOf("Кинопоиск", "Кинотеатр «Запад»")),
            SeedMovie("Один дома", "Мальчик, оставленный дома на Рождество, защищает дом от двух незадачливых грабителей.", 1990, 103, "Крис Коламбус", listOf("Комедия", "Приключения"), listOf("Иви", "Кинотеатр «Центр»"))
        )

        val directorIds = mutableMapOf<String, Long>()
        val movieIds = mutableMapOf<String, Long>()
        for (m in seed) {
            val directorId = directorIds.getOrPut(m.director) {
                db.directorDao().insert(DirectorEntity(name = m.director))
            }
            movieIds[m.title] = db.movieDao().insertWithLinks(
                MovieEntity(
                    title = m.title, description = m.description, year = m.year,
                    durationMinutes = m.durationMinutes, directorId = directorId
                ),
                genreIds = m.genres.map { genreIds.getValue(it) },
                platformIds = m.platforms.map { platformIds.getValue(it) }
            )
        }

        // --- демонстрационные отзывы (saveReview заодно пересчитывает рейтинг фильма) ---
        val reviews = listOf(
            SeedReview("Побег из Шоушенка", "ivan", 10, "История о надежде, которую смотришь на одном дыхании."),
            SeedReview("Побег из Шоушенка", "maria", 9, "Сильная игра актёров и очень тёплый финал."),
            SeedReview("Начало", "ivan", 9, "Сложный сюжет, но держит в напряжении до самого конца."),
            SeedReview("Начало", "maria", 8, "Красивая картинка и запоминающаяся музыка."),
            SeedReview("Начало", "alex", 9, "Идея со снами реализована очень изобретательно."),
            SeedReview("Интерстеллар", "alex", 10, "Космос, наука и эмоции в одном фильме."),
            SeedReview("Интерстеллар", "maria", 9, "Местами затянуто, но финал стоит того."),
            SeedReview("Темный рыцарь", "ivan", 10, "Злодей здесь затмевает всех остальных."),
            SeedReview("Темный рыцарь", "alex", 9, "Мрачный и очень цельный блокбастер."),
            SeedReview("Криминальное чтиво", "alex", 8, "Диалоги и структура истории делают фильм особенным."),
            SeedReview("Матрица", "ivan", 9, "Классика, которая не стареет."),
            SeedReview("Унесённые призраками", "maria", 10, "Добрая и очень красивая анимация для любого возраста."),
            SeedReview("Один дома", "maria", 8, "Идеальный фильм для зимнего вечера.")
        )
        for (r in reviews) {
            db.reviewDao().saveReview(
                ReviewEntity(
                    userId = userIds.getValue(r.userLogin),
                    movieId = movieIds.getValue(r.movieTitle),
                    text = r.text,
                    rating = r.rating
                )
            )
        }
    }
}
