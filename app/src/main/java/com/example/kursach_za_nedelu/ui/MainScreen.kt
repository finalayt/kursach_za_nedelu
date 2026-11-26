package com.example.kursach_za_nedelu.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private object TabRoutes {
    const val HOME = "tab_home"
    const val SEARCH = "tab_home/search"
    const val PROFILE = "tab_profile"
    const val FAVORITES = "tab_profile/favorites"
    const val RATINGS = "tab_profile/ratings"
    const val ADMIN = "tab_profile/admin"
    const val ADMIN_MOVIES = "tab_profile/admin/movies"
    const val ADMIN_MOVIE_FORM = "tab_profile/admin/movie_form/{movieId}"
    const val ADMIN_REVIEWS = "tab_profile/admin/reviews"
    const val ADMIN_PLATFORMS = "tab_profile/admin/platforms"
    const val SETTINGS = "tab_settings"
    const val MOVIE = "movie/{movieId}"

    fun movie(id: Long) = "movie/$id"
    fun adminMovieForm(id: Long) = "tab_profile/admin/movie_form/$id"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(TabRoutes.HOME, "Главная", Icons.Default.Home),
    Tab(TabRoutes.PROFILE, "Профиль", Icons.Default.Person),
    Tab(TabRoutes.SETTINGS, "Настройки", Icons.Default.Settings)
)

private val movieIdArg = listOf(navArgument("movieId") { type = NavType.LongType })

/** Каркас после входа: нижняя панель + вкладки + экран фильма + админ-панель. */
@Composable
fun MainScreen(authVm: AuthViewModel, onLoggedOut: () -> Unit) {
    val nav = rememberNavController()
    val profileVm: ProfileViewModel = viewModel() // общий для профиля, избранного и оценок
    val searchVm: SearchViewModel = viewModel()
    val adminVm: AdminViewModel = viewModel()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // на экране фильма и в форме фильма нижняя панель скрыта
    val showBottomBar = currentRoute?.startsWith("movie/") != true &&
        currentRoute?.contains("movie_form") != true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        // вкладка остаётся выбранной и на вложенных экранах
                        val selected = currentRoute?.startsWith(tab.route) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (selected) {
                                    nav.popBackStack(tab.route, inclusive = false)
                                } else {
                                    nav.navigate(tab.route) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = TabRoutes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            // ---- главная, поиск, фильм ----
            composable(TabRoutes.HOME) {
                HomeTab(
                    onMovieClick = { nav.navigate(TabRoutes.movie(it)) },
                    onSearch = { text ->
                        searchVm.search(text)
                        nav.navigate(TabRoutes.SEARCH) { launchSingleTop = true }
                    }
                )
            }
            composable(TabRoutes.SEARCH) {
                SearchScreen(
                    searchVm = searchVm,
                    onBack = { nav.popBackStack() },
                    onMovieClick = { nav.navigate(TabRoutes.movie(it)) }
                )
            }
            composable(TabRoutes.MOVIE, arguments = movieIdArg) { entry ->
                val id = entry.arguments?.getLong("movieId") ?: return@composable
                MovieDetailScreen(movieId = id, onBack = { nav.popBackStack() })
            }

            // ---- профиль ----
            composable(TabRoutes.PROFILE) {
                ProfileScreen(
                    authVm = authVm,
                    profileVm = profileVm,
                    onOpenFavorites = { nav.navigate(TabRoutes.FAVORITES) },
                    onOpenRatings = { nav.navigate(TabRoutes.RATINGS) },
                    onOpenAdmin = { nav.navigate(TabRoutes.ADMIN) },
                    onLoggedOut = onLoggedOut
                )
            }
            composable(TabRoutes.FAVORITES) {
                FavoritesScreen(
                    profileVm = profileVm,
                    onBack = { nav.popBackStack() },
                    onMovieClick = { nav.navigate(TabRoutes.movie(it)) }
                )
            }
            composable(TabRoutes.RATINGS) {
                MyRatingsScreen(profileVm = profileVm, onBack = { nav.popBackStack() })
            }

            // ---- админ-панель ----
            composable(TabRoutes.ADMIN) {
                AdminPanelScreen(
                    onBack = { nav.popBackStack() },
                    onMovies = { nav.navigate(TabRoutes.ADMIN_MOVIES) },
                    onReviews = { nav.navigate(TabRoutes.ADMIN_REVIEWS) },
                    onPlatforms = { nav.navigate(TabRoutes.ADMIN_PLATFORMS) }
                )
            }
            composable(TabRoutes.ADMIN_MOVIES) {
                AdminMoviesScreen(
                    adminVm = adminVm,
                    onBack = { nav.popBackStack() },
                    onAdd = { nav.navigate(TabRoutes.adminMovieForm(0L)) },
                    onEdit = { nav.navigate(TabRoutes.adminMovieForm(it)) }
                )
            }
            composable(TabRoutes.ADMIN_MOVIE_FORM, arguments = movieIdArg) { entry ->
                val id = entry.arguments?.getLong("movieId") ?: 0L
                AdminMovieFormScreen(movieId = id, onBack = { nav.popBackStack() })
            }
            composable(TabRoutes.ADMIN_REVIEWS) {
                AdminReviewsScreen(adminVm = adminVm, onBack = { nav.popBackStack() })
            }
            composable(TabRoutes.ADMIN_PLATFORMS) {
                AdminPlatformsScreen(adminVm = adminVm, onBack = { nav.popBackStack() })
            }

            // ---- настройки ----
            composable(TabRoutes.SETTINGS) {
                SettingsScreen()
            }
        }
    }
}
