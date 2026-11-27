package com.example.quevemos.data.repository

import com.example.quevemos.data.local.dao.MovieInteractionDao
import com.example.quevemos.data.local.dao.MovieRatingDao
import com.example.quevemos.data.local.dao.UserProfileDao
import com.example.quevemos.data.local.entity.MovieInteractionEntity
import com.example.quevemos.data.mapper.toDomain
import com.example.quevemos.data.mapper.toEntity
import com.example.quevemos.data.mapper.toLikedMovie
import com.example.quevemos.domain.model.LikedMovie
import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.MovieInteraction
import com.example.quevemos.domain.model.MovieRating
import com.example.quevemos.domain.model.MovieSentiment
import com.example.quevemos.domain.model.UserProfile
import com.example.quevemos.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementación de [ProfileRepository] respaldada por Room
 * ([UserProfileDao], [MovieInteractionDao], [MovieRatingDao]).
 */
class ProfileRepositoryImpl(
    private val userProfileDao: UserProfileDao,
    private val movieInteractionDao: MovieInteractionDao,
    private val movieRatingDao: MovieRatingDao
) : ProfileRepository {

    override fun getAllProfiles(): Flow<List<UserProfile>> {
        return userProfileDao.getAllProfiles().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeProfile(profileId: Int): Flow<UserProfile?> {
        return userProfileDao.observeProfileById(profileId).map { it?.toDomain() }
    }

    override suspend fun saveProfile(profile: UserProfile): Int {
        return userProfileDao.insertProfile(profile.toEntity()).toInt()
    }

    override suspend fun updateProfile(profile: UserProfile) {
        userProfileDao.updateProfile(profile.toEntity())
    }

    override suspend fun deleteProfile(profile: UserProfile) {
        userProfileDao.deleteProfile(profile.toEntity())
    }

    override fun getAllInteractions(): Flow<List<MovieInteraction>> {
        return movieInteractionDao.getAllInteractions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getInteractionsForProfile(profileId: Int): Flow<List<MovieInteraction>> {
        return movieInteractionDao.getInteractionsForProfile(profileId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getInteractionsByProfiles(profileIds: List<Int>): Map<Int, List<MovieInteraction>> {
        if (profileIds.isEmpty()) return emptyMap()
        return movieInteractionDao.getInteractionsForProfiles(profileIds)
            .map { it.toDomain() }
            .groupBy { it.profileId }
    }

    override fun getAllLikes(): Flow<List<LikedMovie>> {
        return getAllInteractions().map { list ->
            list.filter { it.sentiment == MovieSentiment.LIKED }
                .map { it.toLikedMovie() }
        }
    }

    override suspend fun getLikesByProfiles(profileIds: List<Int>): Map<Int, List<LikedMovie>> {
        if (profileIds.isEmpty()) return emptyMap()
        return movieInteractionDao.getInteractionsForProfiles(profileIds)
            .map { it.toDomain() }
            .filter { it.sentiment == MovieSentiment.LIKED }
            .map { it.toLikedMovie() }
            .groupBy { it.profileId }
    }

    override suspend fun toggleLike(profileId: Int, movie: Movie) {
        val current = movieInteractionDao.getInteraction(profileId, movie.id)?.toDomain()
        val isLiking = current?.sentiment != MovieSentiment.LIKED
        val nextSentiment = if (isLiking) {
            MovieSentiment.LIKED
        } else {
            MovieSentiment.NONE
        }
        val nextWatched = if (isLiking) {
            true
        } else {
            current?.isWatched ?: false
        }
        persistInteraction(
            profileId = profileId,
            movie = movie,
            sentiment = nextSentiment,
            isWatched = nextWatched
        )
    }

    override suspend fun toggleDislike(profileId: Int, movie: Movie) {
        val current = movieInteractionDao.getInteraction(profileId, movie.id)?.toDomain()
        val nextSentiment = if (current?.sentiment == MovieSentiment.DISLIKED) {
            MovieSentiment.NONE
        } else {
            MovieSentiment.DISLIKED
        }
        persistInteraction(
            profileId = profileId,
            movie = movie,
            sentiment = nextSentiment,
            isWatched = current?.isWatched ?: false
        )
    }

    override suspend fun toggleWatched(profileId: Int, movie: Movie) {
        val current = movieInteractionDao.getInteraction(profileId, movie.id)?.toDomain()
        val nextWatched = !(current?.isWatched ?: false)
        persistInteraction(
            profileId = profileId,
            movie = movie,
            sentiment = current?.sentiment ?: MovieSentiment.NONE,
            isWatched = nextWatched
        )
    }

    override suspend fun setInteraction(
        profileId: Int,
        movie: Movie,
        sentiment: MovieSentiment,
        isWatched: Boolean
    ) {
        persistInteraction(
            profileId = profileId,
            movie = movie,
            sentiment = sentiment,
            isWatched = isWatched
        )
    }

    private suspend fun persistInteraction(
        profileId: Int,
        movie: Movie,
        sentiment: MovieSentiment,
        isWatched: Boolean
    ) {
        if (sentiment == MovieSentiment.NONE && !isWatched) {
            movieInteractionDao.deleteInteraction(profileId, movie.id)
        } else {
            movieInteractionDao.upsertInteraction(
                MovieInteractionEntity(
                    profileId = profileId,
                    movieId = movie.id,
                    title = movie.title,
                    posterUrl = movie.fullPosterUrl,
                    genreIds = movie.genreIds,
                    sentiment = sentiment.name,
                    isWatched = isWatched
                )
            )
        }
    }

    override fun getRatingsForMovie(movieId: Int): Flow<List<MovieRating>> {
        return movieRatingDao.getRatingsForMovie(movieId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveRating(rating: MovieRating) {
        movieRatingDao.upsertRating(rating.toEntity())
    }

    override suspend fun deleteRating(profileId: Int, movieId: Int) {
        movieRatingDao.deleteRating(profileId, movieId)
    }
}
