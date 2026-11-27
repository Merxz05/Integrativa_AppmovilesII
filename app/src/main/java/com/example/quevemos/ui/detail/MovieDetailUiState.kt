package com.example.quevemos.ui.detail

import com.example.quevemos.domain.model.MovieDetail
import com.example.quevemos.domain.model.MovieRating
import com.example.quevemos.domain.model.UserProfile

/**
 * Estado inmutable de la pantalla de detalle de película.
 */
data class MovieDetailUiState(
    val isLoading: Boolean = true,
    val detail: MovieDetail? = null,
    val profiles: List<UserProfile> = emptyList(),
    val sessionProfile: UserProfile? = null,
    val activeProfile: UserProfile? = null,
    val isLikedByActiveProfile: Boolean = false,
    val isDislikedByActiveProfile: Boolean = false,
    val isWatchedByActiveProfile: Boolean = false,
    val ratings: List<MovieRating> = emptyList(),
    val errorMessage: String? = null,
    val reviewSavedMessage: String? = null
) {
    /**
     * Si el usuario entró desde Home con un perfil invitado activo, la sesión queda
     * bloqueada a ese invitado para impedir que edite o borre reseñas de otros perfiles.
     */
    val isGuestSessionLocked: Boolean
        get() = sessionProfile != null && !sessionProfile.isMainUser

    val activeProfileRating: MovieRating?
        get() = activeProfile?.let { profile ->
            ratings.firstOrNull { it.profileId == profile.id }
        }

    fun canEditOrDeleteRating(rating: MovieRating): Boolean {
        val active = activeProfile ?: return false
        if (rating.profileId != active.id) return false
        if (isGuestSessionLocked && rating.profileId != sessionProfile?.id) return false
        return true
    }
}
