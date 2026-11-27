package com.example.quevemos.ui.home

import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.UserProfile

sealed interface HomeUiState {

    data object Loading : HomeUiState

    data class Success(
        val movies: List<Movie>,
        val profiles: List<UserProfile> = emptyList(),
        val activeProfile: UserProfile? = null,
        val likedMovieIds: Set<Int> = emptySet(),
        val moviesByGenre: Map<String, List<Movie>> = emptyMap()
    ) : HomeUiState

    data class Error(val message: String) : HomeUiState
}