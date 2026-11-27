package com.example.quevemos.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.quevemos.data.local.QueVemosDatabase
import com.example.quevemos.data.repository.MovieRepositoryImpl
import com.example.quevemos.data.repository.ProfileRepositoryImpl
import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.UserProfile
import com.example.quevemos.domain.repository.MovieRepository
import com.example.quevemos.domain.repository.ProfileRepository
import com.example.quevemos.domain.session.ActiveProfileSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: MovieRepository = MovieRepositoryImpl(),
    private val profileRepository: ProfileRepository? = null
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<HomeUiState>(HomeUiState.Loading)

    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedProfileId = MutableStateFlow<Int?>(ActiveProfileSession.activeProfileId.value)

    private var cachedProfiles: List<UserProfile> = emptyList()
    private var cachedActiveProfile: UserProfile? = null
    private var cachedLikedIds: Set<Int> = emptySet()

    private var searchJob: Job? = null
    private var genreJob: Job? = null

    // Géneros de películas de TMDB
    private val genres = linkedMapOf(
        "Drama" to 18,
        "Acción" to 28,
        "Comedia" to 35,
        "Terror" to 27,
        "Romance" to 10749,
        "Ciencia ficción" to 878,
        "Animación" to 16,
        "Aventura" to 12,
        "Suspenso" to 53
    )

    private val cachedGenres =
        linkedMapOf<String, List<Movie>>()

    init {
        observeProfilesAndLikes()
        loadPopularMovies()
    }

    // Observar perfiles y películas favoritas
    private fun observeProfilesAndLikes() {
        val repo = profileRepository ?: return

        viewModelScope.launch {
            combine(
                repo.getAllProfiles(),
                repo.getAllLikes(),
                _selectedProfileId
            ) { profiles, allLikes, selectedId ->

                val active = profiles.firstOrNull {
                    it.id == selectedId
                } ?: profiles.firstOrNull {
                    it.isMainUser
                } ?: profiles.firstOrNull()

                val likedIds = if (active != null) {
                    allLikes
                        .filter { it.profileId == active.id }
                        .map { it.movieId }
                        .toSet()
                } else {
                    emptySet()
                }

                Triple(profiles, active, likedIds)

            }.collect { (profiles, active, likedIds) ->

                cachedProfiles = profiles
                cachedActiveProfile = active
                cachedLikedIds = likedIds
                if (active != null && ActiveProfileSession.activeProfileId.value == null) {
                    ActiveProfileSession.setActiveProfile(active.id)
                }

                val current = _uiState.value

                if (current is HomeUiState.Success) {
                    _uiState.value = current.copy(
                        profiles = profiles,
                        activeProfile = active,
                        likedMovieIds = likedIds
                    )
                }
            }
        }
    }

    // Seleccionar perfil activo
    fun selectActiveProfile(profileId: Int) {
        _selectedProfileId.value = profileId
        ActiveProfileSession.setActiveProfile(profileId)
    }

    // Agregar o quitar una película de favoritos
    fun toggleMovieLike(movie: Movie) {
        val repo = profileRepository ?: return
        val activeProfile = cachedActiveProfile ?: return

        viewModelScope.launch {
            repo.toggleLike(
                profileId = activeProfile.id,
                movie = movie
            )
        }
    }

    // Buscador de películas
    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery

        if (newQuery.isBlank()) {
            loadPopularMovies()
        } else {
            searchMovies(newQuery, debounce = true)
        }
    }

    fun clearSearch() {
        onSearchQueryChange("")
    }

    fun retryCurrentQuery() {
        val query = _searchQuery.value

        if (query.isNotBlank()) {
            searchMovies(query)
        } else {
            loadPopularMovies()
        }
    }

    // Cargar películas populares
    fun loadPopularMovies(page: Int = 1) {
        searchJob?.cancel()

        _uiState.value = HomeUiState.Loading

        searchJob = viewModelScope.launch {

            val result = repository.getPopularMovies(
                page = page
            )

            ensureActive()

            if (_searchQuery.value.isBlank()) {
                applyMovieResult(result)

                if (result.isSuccess) {
                    loadGenreMovies()
                }
            }
        }
    }

    // Cargar películas por género
    private fun loadGenreMovies() {

        if (genreJob?.isActive == true) return

        genreJob = viewModelScope.launch {

            for ((genreName, genreId) in genres) {

                // Evitar descargar nuevamente categorías cargadas
                if (cachedGenres.containsKey(genreName)) {
                    continue
                }

                val result = repository.getMoviesByGenre(
                    genreId = genreId,
                    page = 1
                )

                ensureActive()

                result.onSuccess { movies ->

                    cachedGenres[genreName] = movies

                    val current = _uiState.value

                    if (
                        current is HomeUiState.Success &&
                        _searchQuery.value.isBlank()
                    ) {
                        _uiState.value = current.copy(
                            moviesByGenre = orderedGenres()
                        )
                    }
                }
            }
        }
    }

    // Mantener el orden de las categorías
    private fun orderedGenres(): Map<String, List<Movie>> {
        return genres.keys
            .filter { cachedGenres.containsKey(it) }
            .associateWith { cachedGenres.getValue(it) }
    }

    // Buscar películas por nombre
    private fun searchMovies(
        query: String,
        debounce: Boolean = false
    ) {
        searchJob?.cancel()

        searchJob = viewModelScope.launch {

            if (debounce) {
                delay(350L)
            }

            _uiState.value = HomeUiState.Loading

            val result = repository.searchMovies(
                query = query
            )

            ensureActive()

            if (_searchQuery.value == query) {
                applyMovieResult(result)
            }
        }
    }

    // Actualizar el estado de la pantalla
    private fun applyMovieResult(
        result: Result<List<Movie>>
    ) {
        result.fold(

            onSuccess = { movies ->

                _uiState.value = HomeUiState.Success(
                    movies = movies,
                    profiles = cachedProfiles,
                    activeProfile = cachedActiveProfile,
                    likedMovieIds = cachedLikedIds,
                    moviesByGenre = if (
                        _searchQuery.value.isBlank()
                    ) {
                        orderedGenres()
                    } else {
                        emptyMap()
                    }
                )
            },

            onFailure = { throwable ->

                _uiState.value = HomeUiState.Error(
                    throwable.message
                        ?: "Ocurrió un error inesperado al cargar las películas."
                )
            }
        )
    }

    companion object {

        val Factory: ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {

                    if (
                        modelClass.isAssignableFrom(
                            HomeViewModel::class.java
                        )
                    ) {
                        return HomeViewModel(
                            MovieRepositoryImpl()
                        ) as T
                    }

                    throw IllegalArgumentException(
                        "Clase de ViewModel desconocida: ${modelClass.name}"
                    )
                }
            }

        fun provideFactory(
            context: Context
        ): ViewModelProvider.Factory {

            val appContext = context.applicationContext

            return object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {

                    if (
                        modelClass.isAssignableFrom(
                            HomeViewModel::class.java
                        )
                    ) {

                        val db = QueVemosDatabase.getInstance(
                            appContext
                        )

                        val profileRepo = ProfileRepositoryImpl(
                            userProfileDao = db.userProfileDao(),
                            movieInteractionDao = db.movieInteractionDao(),
                            movieRatingDao = db.movieRatingDao()
                        )

                        return HomeViewModel(
                            repository = MovieRepositoryImpl(),
                            profileRepository = profileRepo
                        ) as T
                    }

                    throw IllegalArgumentException(
                        "Clase de ViewModel desconocida: ${modelClass.name}"
                    )
                }
            }
        }
    }
}