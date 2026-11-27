package com.example.quevemos.ui.profiles

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.quevemos.data.local.AvatarStorageHelper
import com.example.quevemos.data.local.QueVemosDatabase
import com.example.quevemos.data.repository.ProfileRepositoryImpl
import com.example.quevemos.domain.model.MovieSentiment
import com.example.quevemos.domain.model.ProfileAccentColors
import com.example.quevemos.domain.model.UserProfile
import com.example.quevemos.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel para gestionar la lista de perfiles locales (usuario principal e invitados)
 * con estadísticas en tiempo real de Me gusta ❤️, No me gusta 👎 y Vistas 👁️.
 */
class ProfilesViewModel(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilesUiState())
    val uiState: StateFlow<ProfilesUiState> = _uiState.asStateFlow()

    init {
        observeProfilesAndStats()
    }

    private fun observeProfilesAndStats() {
        viewModelScope.launch {
            combine(
                repository.getAllProfiles(),
                repository.getAllInteractions()
            ) { profiles, interactions ->
                val statsMap = interactions.groupBy { it.profileId }.mapValues { (_, list) ->
                    ProfileStats(
                        likedCount = list.count { it.sentiment == MovieSentiment.LIKED },
                        dislikedCount = list.count { it.sentiment == MovieSentiment.DISLIKED },
                        watchedCount = list.count { it.isWatched }
                    )
                }
                profiles to statsMap
            }.catch { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.localizedMessage
                            ?: "Error al cargar los perfiles locales."
                    )
                }
            }.collect { (profiles, statsMap) ->
                _uiState.update {
                    it.copy(
                        profiles = profiles,
                        statsByProfileId = statsMap,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }
        }
    }

    fun openCreateDialog() {
        _uiState.update { it.copy(isCreateDialogOpen = true) }
    }

    fun dismissCreateDialog() {
        _uiState.update { it.copy(isCreateDialogOpen = false) }
    }

    fun createProfile(
        name: String,
        avatarEmoji: String,
        accentColorHex: String = ProfileAccentColors.DEFAULT_HEX,
        favoriteGenreIds: List<Int>,
        onCreated: (Int) -> Unit = {}
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return

        viewModelScope.launch {
            val isFirstProfile = _uiState.value.profiles.isEmpty()
            val newId = repository.saveProfile(
                UserProfile(
                    name = cleanName,
                    avatarEmoji = avatarEmoji,
                    accentColorHex = accentColorHex,
                    isMainUser = isFirstProfile,
                    favoriteGenreIds = favoriteGenreIds
                )
            )
            dismissCreateDialog()
            onCreated(newId)
        }
    }

    fun requestDeleteProfile(profile: UserProfile) {
        if (profile.isMainUser) return
        _uiState.update { it.copy(profilePendingDelete = profile) }
    }

    fun cancelDeleteProfile() {
        _uiState.update { it.copy(profilePendingDelete = null) }
    }

    fun confirmDeleteProfile() {
        val target = _uiState.value.profilePendingDelete ?: return
        if (target.isMainUser) {
            cancelDeleteProfile()
            return
        }
        viewModelScope.launch {
            AvatarStorageHelper.deleteAvatarFile(target.avatarImagePath)
            repository.deleteProfile(target)
            _uiState.update { it.copy(profilePendingDelete = null) }
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(ProfilesViewModel::class.java)) {
                        val db = QueVemosDatabase.getInstance(appContext)
                        val repository = ProfileRepositoryImpl(
                            userProfileDao = db.userProfileDao(),
                            movieInteractionDao = db.movieInteractionDao(),
                            movieRatingDao = db.movieRatingDao()
                        )
                        return ProfilesViewModel(repository) as T
                    }
                    throw IllegalArgumentException("Clase de ViewModel desconocida: ${modelClass.name}")
                }
            }
        }
    }
}
