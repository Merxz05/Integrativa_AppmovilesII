package com.example.quevemos.ui.consensus

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.quevemos.data.local.QueVemosDatabase
import com.example.quevemos.data.mapper.toLikedMovie
import com.example.quevemos.data.repository.MovieRepositoryImpl
import com.example.quevemos.data.repository.ProfileRepositoryImpl
import com.example.quevemos.domain.model.MovieSentiment
import com.example.quevemos.domain.repository.MovieRepository
import com.example.quevemos.domain.repository.ProfileRepository
import com.example.quevemos.domain.usecase.CalculateGroupConsensusUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla de Consenso Social ("¿Qué vemos en grupo?").
 * Ordena las recomendaciones estrictamente de mayor a menor afinidad y permite
 * elegir géneros específicos o excluir categorías para la sesión de hoy.
 */
class ConsensusViewModel(
    private val profileRepository: ProfileRepository,
    private val movieRepository: MovieRepository = MovieRepositoryImpl(),
    private val calculateGroupConsensus: CalculateGroupConsensusUseCase = CalculateGroupConsensusUseCase()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConsensusUiState())
    val uiState: StateFlow<ConsensusUiState> = _uiState.asStateFlow()

    private var calculationJob: Job? = null

    init {
        observeProfilesAndInteractions()
    }

    private fun observeProfilesAndInteractions() {
        viewModelScope.launch {
            combine(
                profileRepository.getAllProfiles(),
                profileRepository.getAllInteractions()
            ) { profiles, interactions ->
                val likesCounts = interactions
                    .filter { it.sentiment == MovieSentiment.LIKED }
                    .groupingBy { it.profileId }
                    .eachCount()
                val watchedCounts = interactions
                    .filter { it.isWatched }
                    .groupingBy { it.profileId }
                    .eachCount()
                Triple(profiles, likesCounts, watchedCounts)
            }.collect { (profiles, likesCounts, watchedCounts) ->
                _uiState.update { current ->
                    val validIds = profiles.map { it.id }.toSet()
                    val preservedSelection = current.selectedProfileIds.intersect(validIds)
                    val finalSelection = if (preservedSelection.isEmpty() && profiles.size >= 2) {
                        profiles.take(2).map { it.id }.toSet()
                    } else {
                        preservedSelection
                    }
                    current.copy(
                        allProfiles = profiles,
                        likesCountByProfile = likesCounts,
                        watchedCountByProfile = watchedCounts,
                        selectedProfileIds = finalSelection
                    )
                }
            }
        }
    }

    fun toggleProfileSelection(profileId: Int) {
        _uiState.update { current ->
            val updated = if (profileId in current.selectedProfileIds) {
                current.selectedProfileIds - profileId
            } else {
                current.selectedProfileIds + profileId
            }
            current.copy(
                selectedProfileIds = updated,
                errorMessage = null
            )
        }
    }

    /**
     * Activa o desactiva un género específico para la sesión de hoy (ej. "Hoy quiero ver Comedia").
     * Si ese género estaba en excluidos, lo quita automáticamente de excluidos.
     */
    fun toggleRequiredGenre(genreId: Int) {
        _uiState.update { current ->
            val nextRequired = if (genreId in current.requiredGenreIds) {
                current.requiredGenreIds - genreId
            } else {
                current.requiredGenreIds + genreId
            }
            current.copy(
                requiredGenreIds = nextRequired,
                excludedGenreIds = current.excludedGenreIds - genreId
            )
        }
        recalculateIfAlreadyCalculated()
    }

    fun clearRequiredGenres() {
        _uiState.update { it.copy(requiredGenreIds = emptySet()) }
        recalculateIfAlreadyCalculated()
    }

    /**
     * Excluye o vuelve a incluir una categoría para la sesión de hoy (ej. "Hoy NO queremos Terror").
     * Si ese género estaba en requeridos, lo quita automáticamente de requeridos.
     */
    fun toggleExcludedGenre(genreId: Int) {
        _uiState.update { current ->
            val nextExcluded = if (genreId in current.excludedGenreIds) {
                current.excludedGenreIds - genreId
            } else {
                current.excludedGenreIds + genreId
            }
            current.copy(
                excludedGenreIds = nextExcluded,
                requiredGenreIds = current.requiredGenreIds - genreId
            )
        }
        recalculateIfAlreadyCalculated()
    }

    fun clearSessionGenreFilters() {
        _uiState.update {
            it.copy(
                requiredGenreIds = emptySet(),
                excludedGenreIds = emptySet()
            )
        }
        recalculateIfAlreadyCalculated()
    }

    private fun recalculateIfAlreadyCalculated() {
        val state = _uiState.value
        if (state.hasCalculated && state.selectedProfileIds.size >= 2) {
            findGroupMovies()
        }
    }

    fun findGroupMovies() {
        val currentState = _uiState.value
        val selectedProfiles = currentState.allProfiles.filter { it.id in currentState.selectedProfileIds }
        if (selectedProfiles.size < 2) {
            _uiState.update {
                it.copy(errorMessage = "Selecciona al menos 2 perfiles para calcular el consenso grupal.")
            }
            return
        }

        val requiredGenres = currentState.requiredGenreIds
        val excludedGenres = currentState.excludedGenreIds

        calculationJob?.cancel()
        _uiState.update {
            it.copy(
                isCalculating = true,
                errorMessage = null
            )
        }

        calculationJob = viewModelScope.launch {
            val selectedIds = selectedProfiles.map { it.id }
            val interactionsByProfile = profileRepository.getInteractionsByProfiles(selectedIds)

            val likesByProfile = interactionsByProfile.mapValues { (_, list) ->
                list.filter { it.sentiment == MovieSentiment.LIKED }.map { it.toLikedMovie() }
            }
            val dislikesByProfile = interactionsByProfile.mapValues { (_, list) ->
                list.filter { it.sentiment == MovieSentiment.DISLIKED }
            }
            val watchedIdsByProfile = interactionsByProfile.mapValues { (_, list) ->
                list.filter { it.isWatched }.map { it.movieId }.toSet()
            }

            // Si el usuario pidió géneros específicos para hoy (ej. Comedia), consultar esos géneros en TMDB;
            // si no, usar la unión de los géneros del grupo (descontando los excluidos).
            val queryGenreIds = if (requiredGenres.isNotEmpty()) {
                requiredGenres.toList()
            } else {
                buildList {
                    selectedProfiles.forEach { profile ->
                        addAll(profile.favoriteGenreIds)
                        likesByProfile[profile.id].orEmpty().forEach { liked ->
                            addAll(liked.genreIds)
                        }
                    }
                }.distinct().filterNot { it in excludedGenres }
            }

            // Excluir películas vistas por alguien, rechazadas por alguien o gustadas por todos
            val watchedByAny = watchedIdsByProfile.values.flatten().toSet()
            val dislikedByAny = dislikesByProfile.values.flatten().map { it.movieId }.toSet()
            val likedByAll = selectedIds
                .map { id -> likesByProfile[id].orEmpty().map { it.movieId }.toSet() }
                .reduceOrNull { acc, set -> acc.intersect(set) }
                .orEmpty()
            val excludedMovieIds = watchedByAny + dislikedByAny + likedByAll

            val result = movieRepository.getMoviesForConsensus(
                genreIds = queryGenreIds,
                excludedMovieIds = excludedMovieIds,
                excludedGenreIds = excludedGenres
            )

            result.fold(
                onSuccess = { candidates ->
                    val ranked = calculateGroupConsensus(
                        selectedProfiles = selectedProfiles,
                        likesByProfile = likesByProfile,
                        candidateMovies = candidates,
                        dislikesByProfile = dislikesByProfile,
                        watchedMovieIdsByProfile = watchedIdsByProfile,
                        requiredGenreIds = requiredGenres,
                        excludedGenreIds = excludedGenres
                    )
                    _uiState.update {
                        it.copy(
                            isCalculating = false,
                            recommendations = ranked,
                            hasCalculated = true,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isCalculating = false,
                            hasCalculated = true,
                            errorMessage = throwable.message
                                ?: "No se pudieron obtener recomendaciones de TMDB."
                        )
                    }
                }
            )
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(ConsensusViewModel::class.java)) {
                        val db = QueVemosDatabase.getInstance(appContext)
                        val profileRepo = ProfileRepositoryImpl(
                            userProfileDao = db.userProfileDao(),
                            movieInteractionDao = db.movieInteractionDao(),
                            movieRatingDao = db.movieRatingDao()
                        )
                        return ConsensusViewModel(
                            profileRepository = profileRepo,
                            movieRepository = MovieRepositoryImpl(),
                            calculateGroupConsensus = CalculateGroupConsensusUseCase()
                        ) as T
                    }
                    throw IllegalArgumentException("Clase de ViewModel desconocida: ${modelClass.name}")
                }
            }
        }
    }
}
