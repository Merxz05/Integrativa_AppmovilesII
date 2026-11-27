package com.example.quevemos.ui.profiles

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.quevemos.data.local.AvatarStorageHelper
import com.example.quevemos.data.local.QueVemosDatabase
import com.example.quevemos.data.repository.MovieRepositoryImpl
import com.example.quevemos.data.repository.ProfileRepositoryImpl
import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.repository.MovieRepository
import com.example.quevemos.domain.repository.ProfileRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel para personalizar identidad (foto de galería, emoji, color, nombre, géneros)
 * y películas (❤️ Me gusta, 👎 No me gusta, 👁️ Ya vistas) de cualquier perfil local o invitado.
 */
class ProfileCustomizationViewModel(
    private val profileId: Int,
    private val profileRepository: ProfileRepository,
    private val movieRepository: MovieRepository = MovieRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileCustomizationUiState())
    val uiState: StateFlow<ProfileCustomizationUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        observeProfileAndInteractions()
        loadCatalogMovies()
    }

    private fun observeProfileAndInteractions() {
        viewModelScope.launch {
            combine(
                profileRepository.observeProfile(profileId),
                profileRepository.getInteractionsForProfile(profileId)
            ) { profile, interactions ->
                profile to interactions
            }.collect { (profile, interactions) ->
                _uiState.update {
                    it.copy(
                        profile = profile,
                        isLoadingProfile = false,
                        interactions = interactions
                    )
                }
            }
        }
    }

    fun updateIdentity(
        name: String,
        avatarEmoji: String,
        accentColorHex: String,
        favoriteGenreIds: List<Int>
    ) {
        val current = _uiState.value.profile ?: return
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return

        viewModelScope.launch {
            profileRepository.updateProfile(
                current.copy(
                    name = cleanName,
                    avatarEmoji = avatarEmoji,
                    accentColorHex = accentColorHex,
                    favoriteGenreIds = favoriteGenreIds
                )
            )
            _uiState.update { it.copy(profileSavedNotice = true) }
        }
    }

    fun clearSavedNotice() {
        _uiState.update { it.copy(profileSavedNotice = false) }
    }

    fun updateAvatarPhotoFromGallery(context: Context, uri: Uri) {
        val current = _uiState.value.profile ?: return
        viewModelScope.launch {
            val savedPath = AvatarStorageHelper.copyAvatarToInternalStorage(
                context = context,
                sourceUri = uri,
                profileId = current.id
            )
            if (savedPath != null) {
                profileRepository.updateProfile(current.copy(avatarImagePath = savedPath))
                _uiState.update { it.copy(profileSavedNotice = true) }
            }
        }
    }

    fun removeAvatarPhoto() {
        val current = _uiState.value.profile ?: return
        AvatarStorageHelper.deleteAvatarFile(current.avatarImagePath)
        viewModelScope.launch {
            profileRepository.updateProfile(current.copy(avatarImagePath = null))
            _uiState.update { it.copy(profileSavedNotice = true) }
        }
    }

    fun selectMovieFilter(filter: ProfileMovieFilter) {
        _uiState.update { it.copy(activeFilter = filter) }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update {
            it.copy(
                searchQuery = newQuery,
                activeFilter = ProfileMovieFilter.DISCOVER
            )
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (newQuery.isNotBlank()) {
                delay(350L)
                searchCatalogMovies(newQuery)
            } else {
                loadCatalogMovies()
            }
        }
    }

    fun loadCatalogMovies() {
        _uiState.update { it.copy(isLoadingMovies = true, moviesError = null) }
        viewModelScope.launch {
            val result = movieRepository.getPopularMovies(page = 1)
            result.fold(
                onSuccess = { movies ->
                    _uiState.update { it.copy(isLoadingMovies = false, catalogMovies = movies) }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoadingMovies = false,
                            moviesError = throwable.message ?: "Error al cargar el catálogo."
                        )
                    }
                }
            )
        }
    }

    private fun searchCatalogMovies(query: String) {
        _uiState.update { it.copy(isLoadingMovies = true, moviesError = null) }
        viewModelScope.launch {
            val result = movieRepository.searchMovies(query = query)
            result.fold(
                onSuccess = { movies ->
                    _uiState.update { it.copy(isLoadingMovies = false, catalogMovies = movies) }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoadingMovies = false,
                            moviesError = throwable.message ?: "Error al buscar películas."
                        )
                    }
                }
            )
        }
    }

    fun toggleLike(movie: Movie) {
        viewModelScope.launch {
            profileRepository.toggleLike(profileId = profileId, movie = movie)
        }
    }

    fun toggleDislike(movie: Movie) {
        viewModelScope.launch {
            profileRepository.toggleDislike(profileId = profileId, movie = movie)
        }
    }

    fun toggleWatched(movie: Movie) {
        viewModelScope.launch {
            profileRepository.toggleWatched(profileId = profileId, movie = movie)
        }
    }

    companion object {
        fun provideFactory(context: Context, profileId: Int): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(ProfileCustomizationViewModel::class.java)) {
                        val db = QueVemosDatabase.getInstance(appContext)
                        val profileRepo = ProfileRepositoryImpl(
                            userProfileDao = db.userProfileDao(),
                            movieInteractionDao = db.movieInteractionDao(),
                            movieRatingDao = db.movieRatingDao()
                        )
                        return ProfileCustomizationViewModel(
                            profileId = profileId,
                            profileRepository = profileRepo,
                            movieRepository = MovieRepositoryImpl()
                        ) as T
                    }
                    throw IllegalArgumentException("Clase de ViewModel desconocida: ${modelClass.name}")
                }
            }
        }
    }
}
