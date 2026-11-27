package com.example.quevemos.domain.model

/**
 * Entidad pura de Dominio con la ficha técnica completa de una película.
 */
data class MovieDetail(
    val id: Int,
    val title: String,
    val overview: String,
    val fullPosterUrl: String,
    val fullBackdropUrl: String,
    val releaseDate: String,
    val runtimeMinutes: Int?,
    val voteAverage: Double,
    val genres: List<Genre>,
    val cast: List<CastMember>,
    val streamingProviders: List<StreamingProvider>,
    val rentOrBuyProviders: List<StreamingProvider>,
    val providerRegion: String
)

data class CastMember(
    val id: Int,
    val name: String,
    val character: String,
    val fullProfileUrl: String
)

data class StreamingProvider(
    val id: Int,
    val name: String,
    val fullLogoUrl: String
)
