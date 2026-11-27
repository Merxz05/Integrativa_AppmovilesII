package com.example.quevemos.domain.model

/**
 * Entidad pura de Dominio que representa una película marcada con "Me gusta" por un perfil local.
 */
data class LikedMovie(
    val profileId: Int,
    val movieId: Int,
    val title: String,
    val posterUrl: String,
    val genreIds: List<Int>
)
