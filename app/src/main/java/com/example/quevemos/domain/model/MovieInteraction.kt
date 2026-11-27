package com.example.quevemos.domain.model

/**
 * Preferencia explícita de un perfil sobre una película.
 */
enum class MovieSentiment {
    NONE,
    LIKED,
    DISLIKED
}

/**
 * Interacción persistida de un perfil sobre una película:
 * - [sentiment]: "Me gusta" ❤️ (peso positivo) o "No me gusta" 👎 (penaliza géneros y excluye).
 * - [isWatched]: "Ya vista" 👁️ (excluye la película del algoritmo de consenso grupal).
 */
data class MovieInteraction(
    val profileId: Int,
    val movieId: Int,
    val title: String,
    val posterUrl: String,
    val genreIds: List<Int>,
    val sentiment: MovieSentiment = MovieSentiment.NONE,
    val isWatched: Boolean = false
)
