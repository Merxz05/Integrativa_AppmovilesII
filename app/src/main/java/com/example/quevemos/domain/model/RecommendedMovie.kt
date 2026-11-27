package com.example.quevemos.domain.model

/**
 * Resultado del Algoritmo de Consenso Social para una película candidata.
 */
data class RecommendedMovie(
    val movie: Movie,
    val matchPercentage: Int,
    val matchedGenres: List<String>,
    val reasonSummary: String
)
