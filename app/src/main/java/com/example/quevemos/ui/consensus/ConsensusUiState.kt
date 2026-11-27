package com.example.quevemos.ui.consensus

import com.example.quevemos.domain.model.RecommendedMovie
import com.example.quevemos.domain.model.UserProfile

/**
 * Estado inmutable de la pantalla "¿Qué vemos en grupo?".
 */
data class ConsensusUiState(
    val allProfiles: List<UserProfile> = emptyList(),
    val likesCountByProfile: Map<Int, Int> = emptyMap(),
    val watchedCountByProfile: Map<Int, Int> = emptyMap(),
    val selectedProfileIds: Set<Int> = emptySet(),
    val requiredGenreIds: Set<Int> = emptySet(),
    val excludedGenreIds: Set<Int> = emptySet(),
    val isCalculating: Boolean = false,
    val recommendations: List<RecommendedMovie> = emptyList(),
    val hasCalculated: Boolean = false,
    val errorMessage: String? = null
) {
    val canCalculate: Boolean
        get() = selectedProfileIds.size >= 2 && !isCalculating

    val hasActiveGenreFilters: Boolean
        get() = requiredGenreIds.isNotEmpty() || excludedGenreIds.isNotEmpty()
}
