package com.example.quevemos.ui.profiles

import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.MovieInteraction
import com.example.quevemos.domain.model.MovieSentiment
import com.example.quevemos.domain.model.UserProfile

enum class ProfileMovieFilter {
    DISCOVER,
    LIKED,
    DISLIKED,
    WATCHED
}

/**
 * Estado inmutable de la pantalla completa de personalización de un perfil (principal o invitado).
 */
data class ProfileCustomizationUiState(
    val profile: UserProfile? = null,
    val isLoadingProfile: Boolean = true,
    val interactions: List<MovieInteraction> = emptyList(),
    val searchQuery: String = "",
    val activeFilter: ProfileMovieFilter = ProfileMovieFilter.DISCOVER,
    val catalogMovies: List<Movie> = emptyList(),
    val isLoadingMovies: Boolean = false,
    val moviesError: String? = null,
    val profileSavedNotice: Boolean = false
) {
    val interactionsByMovieId: Map<Int, MovieInteraction>
        get() = interactions.associateBy { it.movieId }

    val likedCount: Int
        get() = interactions.count { it.sentiment == MovieSentiment.LIKED }

    val dislikedCount: Int
        get() = interactions.count { it.sentiment == MovieSentiment.DISLIKED }

    val watchedCount: Int
        get() = interactions.count { it.isWatched }
}
