package com.example.quevemos.domain.model

/**
 * Entidad pura de Dominio que representa una película.
 * Totalmente desacoplada de detalles de infraestructura, frameworks de red o serializadores JSON (Gson/Moshi).
 */
data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val fullPosterUrl: String,
    val releaseDate: String,
    val voteAverage: Double,
    val genreIds: List<Int> = emptyList()
)
