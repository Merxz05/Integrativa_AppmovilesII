package com.example.quevemos.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.quevemos.ui.consensus.ConsensusScreen
import com.example.quevemos.ui.detail.MovieDetailScreen
import com.example.quevemos.ui.home.HomeScreen
import com.example.quevemos.ui.profiles.ProfileCustomizationScreen
import com.example.quevemos.ui.profiles.ProfilesScreen

/**
 * Rutas de navegación de la aplicación QueVemos.
 */
object QueVemosRoutes {
    const val HOME = "home"
    const val PROFILES = "profiles"
    const val PROFILE_CUSTOMIZE = "profile_customize/{profileId}"
    const val CONSENSUS = "consensus"
    const val MOVIE_DETAIL = "movie_detail/{movieId}"

    fun profileCustomizeRoute(profileId: Int): String = "profile_customize/$profileId"
    fun movieDetailRoute(movieId: Int): String = "movie_detail/$movieId"
}

/**
 * Grafo principal de navegación con Jetpack Navigation Compose.
 */
@Composable
fun QueVemosNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = QueVemosRoutes.HOME,
        modifier = modifier
    ) {
        composable(route = QueVemosRoutes.HOME) {
            HomeScreen(
                onNavigateToProfiles = {
                    navController.navigate(QueVemosRoutes.PROFILES)
                },
                onNavigateToConsensus = {
                    navController.navigate(QueVemosRoutes.CONSENSUS)
                },
                onMovieClick = { movieId ->
                    navController.navigate(QueVemosRoutes.movieDetailRoute(movieId))
                }
            )
        }

        composable(route = QueVemosRoutes.PROFILES) {
            ProfilesScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onCustomizeProfile = { profileId ->
                    navController.navigate(QueVemosRoutes.profileCustomizeRoute(profileId))
                }
            )
        }

        composable(
            route = QueVemosRoutes.PROFILE_CUSTOMIZE,
            arguments = listOf(navArgument("profileId") { type = NavType.IntType })
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getInt("profileId") ?: return@composable
            ProfileCustomizationScreen(
                profileId = profileId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = QueVemosRoutes.CONSENSUS) {
            ConsensusScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToProfiles = {
                    navController.navigate(QueVemosRoutes.PROFILES)
                },
                onMovieClick = { movieId ->
                    navController.navigate(QueVemosRoutes.movieDetailRoute(movieId))
                }
            )
        }

        composable(
            route = QueVemosRoutes.MOVIE_DETAIL,
            arguments = listOf(navArgument("movieId") { type = NavType.IntType })
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getInt("movieId") ?: return@composable
            MovieDetailScreen(
                movieId = movieId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
