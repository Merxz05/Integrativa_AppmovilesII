package com.example.quevemos.ui.detail

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.quevemos.data.local.QueVemosDatabase
import com.example.quevemos.data.repository.MovieRepositoryImpl
import com.example.quevemos.data.repository.ProfileRepositoryImpl
import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.MovieRating
import com.example.quevemos.domain.model.MovieSentiment
import com.example.quevemos.domain.model.UserProfile
import com.example.quevemos.domain.repository.MovieRepository
import com.example.quevemos.domain.repository.ProfileRepository
import com.example.quevemos.domain.session.ActiveProfileSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla de ficha técnica de película.
 * - Conecta la calificación por estrellas directamente al Algoritmo de Consenso Social:
 *   * 4–5 ★ -> Marca 👁️ Vista + ❤️ Me gusta (+2.0 a sus géneros)
 *   * 3 ★   -> Marca 👁️ Vista (neutra, excluida de futuros Match)
 *   * 1–2 ★ -> Marca 👁️ Vista + 👎 No me gusta (-1.5 a sus géneros)
 * - Protege la autoría de reseñas: un invitado nunca puede editar ni borrar reseñas de otros perfiles.
 */
class MovieDetailViewModel(
    private val movieId: Int,
    private val movieRepository: MovieRepository = MovieRepositoryImpl(),
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MovieDetailUiState())
    val uiState: StateFlow<MovieDetailUiState> = _uiState.asStateFlow()

    private val sessionInitialProfileId: Int? = ActiveProfileSession.activeProfileId.value
    private val _selectedProfileId = MutableStateFlow<Int?>(sessionInitialProfileId)

    init {
        observeLocalData()
        loadMovieDetail()
    }

    private fun observeLocalData() {
        viewModelScope.launch {
            combine(
                profileRepository.getAllProfiles(),
                profileRepository.getAllInteractions(),
                profileRepository.getRatingsForMovie(movieId),
                _selectedProfileId
            ) { profiles, allInteractions, ratings, selectedId ->
                val sessionOwner = profiles.firstOrNull { it.id == sessionInitialProfileId }
                    ?: profiles.firstOrNull { it.isMainUser }
                    ?: profiles.firstOrNull()

                val isGuestLocked = sessionOwner != null && !sessionOwner.isMainUser

                val active = if (isGuestLocked) {
                    sessionOwner
                } else {
                    profiles.firstOrNull { it.id == selectedId }
                        ?: sessionOwner
                }

                val activeInteraction = active?.let { p ->
                    allInteractions.firstOrNull { it.profileId == p.id && it.movieId == movieId }
                }
                LocalMovieSnapshot(
                    profiles = profiles,
                    sessionProfile = sessionOwner,
                    activeProfile = active,
                    isLiked = activeInteraction?.sentiment == MovieSentiment.LIKED,
                    isDisliked = activeInteraction?.sentiment == MovieSentiment.DISLIKED,
                    isWatched = activeInteraction?.isWatched == true,
                    ratings = ratings
                )
            }.collect { snapshot ->
                _uiState.update { current ->
                    current.copy(
                        profiles = snapshot.profiles,
                        sessionProfile = snapshot.sessionProfile,
                        activeProfile = snapshot.activeProfile,
                        isLikedByActiveProfile = snapshot.isLiked,
                        isDislikedByActiveProfile = snapshot.isDisliked,
                        isWatchedByActiveProfile = snapshot.isWatched,
                        ratings = snapshot.ratings
                    )
                }
            }
        }
    }

    fun loadMovieDetail() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = movieRepository.getMovieDetail(movieId)
            result.fold(
                onSuccess = { detail ->
                    _uiState.update {
                        it.copy(isLoading = false, detail = detail, errorMessage = null)
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message
                                ?: "No se pudo cargar la ficha técnica de la película."
                        )
                    }
                }
            )
        }
    }

    fun selectActiveProfile(profileId: Int) {
        val state = _uiState.value
        if (state.isGuestSessionLocked && profileId != state.sessionProfile?.id) {
            return
        }
        _selectedProfileId.value = profileId
        _uiState.update { it.copy(reviewSavedMessage = null) }
    }

    fun toggleLike() {
        val active = _uiState.value.activeProfile ?: return
        val movie = currentMovieOrNull() ?: return
        viewModelScope.launch {
            profileRepository.toggleLike(profileId = active.id, movie = movie)
        }
    }

    fun toggleDislike() {
        val active = _uiState.value.activeProfile ?: return
        val movie = currentMovieOrNull() ?: return
        viewModelScope.launch {
            profileRepository.toggleDislike(profileId = active.id, movie = movie)
        }
    }

    fun toggleWatched() {
        val active = _uiState.value.activeProfile ?: return
        val movie = currentMovieOrNull() ?: return
        viewModelScope.launch {
            profileRepository.toggleWatched(profileId = active.id, movie = movie)
        }
    }

    private fun currentMovieOrNull(): Movie? {
        val detail = _uiState.value.detail ?: return null
        return Movie(
            id = detail.id,
            title = detail.title,
            overview = detail.overview,
            fullPosterUrl = detail.fullPosterUrl,
            releaseDate = detail.releaseDate,
            voteAverage = detail.voteAverage,
            genreIds = detail.genres.map { it.id }
        )
    }

    fun saveRating(stars: Int, reviewText: String) {
        val state = _uiState.value
        val active = state.activeProfile ?: return
        if (stars !in 1..5) return
        if (state.isGuestSessionLocked && active.id != state.sessionProfile?.id) return

        val (sentimentFromRating, feedbackMessage) = when {
            stars >= 4 -> MovieSentiment.LIKED to
                "✓ Reseña guardada · Marcada 👁️ Vista y ❤️ Me gusta (+2.0 a sus géneros en futuros Match)"
            stars <= 2 -> MovieSentiment.DISLIKED to
                "✓ Reseña guardada · Marcada 👁️ Vista y 👎 No me gusta (-1.5 a sus géneros en futuros Match)"
            else -> MovieSentiment.NONE to
                "✓ Reseña guardada · Marcada 👁️ Vista (excluida de futuros Match)"
        }

        viewModelScope.launch {
            profileRepository.saveRating(
                MovieRating(
                    profileId = active.id,
                    movieId = movieId,
                    rating = stars,
                    review = reviewText.trim()
                )
            )
            currentMovieOrNull()?.let { movie ->
                profileRepository.setInteraction(
                    profileId = active.id,
                    movie = movie,
                    sentiment = sentimentFromRating,
                    isWatched = true
                )
            }
            _uiState.update { it.copy(reviewSavedMessage = feedbackMessage) }
        }
    }

    fun deleteActiveRating() {
        val state = _uiState.value
        val active = state.activeProfile ?: return
        val existing = state.activeProfileRating ?: return
        if (!state.canEditOrDeleteRating(existing)) return

        viewModelScope.launch {
            profileRepository.deleteRating(profileId = active.id, movieId = movieId)
            _uiState.update { it.copy(reviewSavedMessage = null) }
        }
    }

    private data class LocalMovieSnapshot(
        val profiles: List<UserProfile>,
        val sessionProfile: UserProfile?,
        val activeProfile: UserProfile?,
        val isLiked: Boolean,
        val isDisliked: Boolean,
        val isWatched: Boolean,
        val ratings: List<MovieRating>
    )

    companion object {
        fun provideFactory(context: Context, movieId: Int): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(MovieDetailViewModel::class.java)) {
                        val db = QueVemosDatabase.getInstance(appContext)
                        val profileRepo = ProfileRepositoryImpl(
                            userProfileDao = db.userProfileDao(),
                            movieInteractionDao = db.movieInteractionDao(),
                            movieRatingDao = db.movieRatingDao()
                        )
                        return MovieDetailViewModel(
                            movieId = movieId,
                            movieRepository = MovieRepositoryImpl(),
                            profileRepository = profileRepo
                        ) as T
                    }
                    throw IllegalArgumentException("Clase de ViewModel desconocida: ${modelClass.name}")
                }
            }
        }
    }
}
