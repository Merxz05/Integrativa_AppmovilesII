package com.example.quevemos.domain.repository

import com.example.quevemos.domain.model.LikedMovie
import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.MovieInteraction
import com.example.quevemos.domain.model.MovieRating
import com.example.quevemos.domain.model.MovieSentiment
import com.example.quevemos.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de Dominio para la gestión y persistencia de perfiles locales,
 * preferencias de películas (Me gusta, No me gusta, Ya vistas) y reseñas.
 */
interface ProfileRepository {
    fun getAllProfiles(): Flow<List<UserProfile>>
    fun observeProfile(profileId: Int): Flow<UserProfile?>
    suspend fun saveProfile(profile: UserProfile): Int
    suspend fun updateProfile(profile: UserProfile)
    suspend fun deleteProfile(profile: UserProfile)

    fun getAllInteractions(): Flow<List<MovieInteraction>>
    fun getInteractionsForProfile(profileId: Int): Flow<List<MovieInteraction>>
    suspend fun getInteractionsByProfiles(profileIds: List<Int>): Map<Int, List<MovieInteraction>>

    fun getAllLikes(): Flow<List<LikedMovie>>
    suspend fun getLikesByProfiles(profileIds: List<Int>): Map<Int, List<LikedMovie>>

    suspend fun toggleLike(profileId: Int, movie: Movie)
    suspend fun toggleDislike(profileId: Int, movie: Movie)
    suspend fun toggleWatched(profileId: Int, movie: Movie)
    suspend fun setInteraction(
        profileId: Int,
        movie: Movie,
        sentiment: MovieSentiment,
        isWatched: Boolean
    )

    fun getRatingsForMovie(movieId: Int): Flow<List<MovieRating>>
    suspend fun saveRating(rating: MovieRating)
    suspend fun deleteRating(profileId: Int, movieId: Int)
}
