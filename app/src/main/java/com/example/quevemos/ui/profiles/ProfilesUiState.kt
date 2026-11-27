package com.example.quevemos.ui.profiles

import com.example.quevemos.domain.model.UserProfile

data class ProfileStats(
    val likedCount: Int = 0,
    val dislikedCount: Int = 0,
    val watchedCount: Int = 0
)

/**
 * Estado inmutable de la pantalla de lista y gestión de perfiles locales.
 */
data class ProfilesUiState(
    val profiles: List<UserProfile> = emptyList(),
    val statsByProfileId: Map<Int, ProfileStats> = emptyMap(),
    val isLoading: Boolean = true,
    val isCreateDialogOpen: Boolean = false,
    val profilePendingDelete: UserProfile? = null,
    val errorMessage: String? = null
)
