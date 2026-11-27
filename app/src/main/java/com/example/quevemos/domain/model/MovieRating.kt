package com.example.quevemos.domain.model

/**
 * Entidad pura de Dominio para la calificación (1..5 estrellas) y reseña breve de un perfil sobre una película.
 */
data class MovieRating(
    val profileId: Int,
    val movieId: Int,
    val rating: Int,
    val review: String,
    val updatedAt: Long = System.currentTimeMillis()
)
