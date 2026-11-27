package com.example.quevemos.data.repository

import com.example.quevemos.data.local.dao.MovieInteractionDao
import com.example.quevemos.data.local.dao.MovieRatingDao
import com.example.quevemos.data.local.dao.UserProfileDao
import com.example.quevemos.data.local.entity.MovieInteractionEntity
import com.example.quevemos.data.local.entity.MovieRatingEntity
import com.example.quevemos.data.local.entity.UserProfileEntity
import com.example.quevemos.data.mapper.toLikedMovie
import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.MovieSentiment
import com.example.quevemos.domain.model.UserProfile
import com.example.quevemos.domain.usecase.CalculateGroupConsensusUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProfileRepositoryImplTest {

    private lateinit var interactionDao: FakeMovieInteractionDao
    private lateinit var repository: ProfileRepositoryImpl

    private val sampleMovie = Movie(
        id = 157336,
        title = "Interstellar",
        overview = "Viaje espacial.",
        fullPosterUrl = "https://image.tmdb.org/t/p/w500/interstellar.jpg",
        releaseDate = "2014-11-05",
        voteAverage = 8.4,
        genreIds = listOf(12, 18, 878)
    )

    @Before
    fun setUp() {
        interactionDao = FakeMovieInteractionDao()
        repository = ProfileRepositoryImpl(
            userProfileDao = FakeUserProfileDao(),
            movieInteractionDao = interactionDao,
            movieRatingDao = FakeMovieRatingDao()
        )
    }

    @Test
    fun `toggleLike marks movie as LIKED and automatically sets isWatched to true`() = runTest {
        repository.toggleLike(profileId = 1, movie = sampleMovie)

        val saved = interactionDao.getInteraction(profileId = 1, movieId = sampleMovie.id)
        assertNotNull(saved)
        assertEquals(MovieSentiment.LIKED.name, saved!!.sentiment)
        assertTrue(saved.isWatched)
    }

    @Test
    fun `toggleLike again removes like while keeping isWatched true until explicitly unmarked`() = runTest {
        repository.toggleLike(profileId = 1, movie = sampleMovie)
        repository.toggleLike(profileId = 1, movie = sampleMovie)

        val afterUnlike = interactionDao.getInteraction(profileId = 1, movieId = sampleMovie.id)
        assertNotNull(afterUnlike)
        assertEquals(MovieSentiment.NONE.name, afterUnlike!!.sentiment)
        assertTrue(afterUnlike.isWatched)

        repository.toggleWatched(profileId = 1, movie = sampleMovie)
        val afterUnwatch = interactionDao.getInteraction(profileId = 1, movieId = sampleMovie.id)
        assertNull(afterUnwatch)
    }

    @Test
    fun `movie liked via toggleLike is excluded from group recommendations as watched`() = runTest {
        val profile1 = UserProfile(id = 1, name = "Max", avatarEmoji = "🍿", isMainUser = true, favoriteGenreIds = listOf(878, 12))
        val profile2 = UserProfile(id = 2, name = "Ana", avatarEmoji = "😎", isMainUser = false, favoriteGenreIds = listOf(18, 12))

        // Solo el perfil 1 da Me gusta: se marca automáticamente como Vista
        repository.toggleLike(profileId = 1, movie = sampleMovie)

        val interactionsByProfile = repository.getInteractionsByProfiles(listOf(1, 2))
        val likesByProfile = interactionsByProfile.mapValues { (_, list) ->
            list.filter { it.sentiment == MovieSentiment.LIKED }.map { it.toLikedMovie() }
        }
        val watchedIdsByProfile = interactionsByProfile.mapValues { (_, list) ->
            list.filter { it.isWatched }.map { it.movieId }.toSet()
        }

        val freshCandidate = Movie(
            id = 999,
            title = "Nueva Sci-Fi",
            overview = "Aventura nueva.",
            fullPosterUrl = "",
            releaseDate = "2025-01-01",
            voteAverage = 8.0,
            genreIds = listOf(12, 878)
        )

        val consensus = CalculateGroupConsensusUseCase()(
            selectedProfiles = listOf(profile1, profile2),
            likesByProfile = likesByProfile,
            candidateMovies = listOf(sampleMovie, freshCandidate),
            watchedMovieIdsByProfile = watchedIdsByProfile
        )

        assertEquals(1, consensus.size)
        assertEquals(freshCandidate.id, consensus.first().movie.id)
    }

    private class FakeMovieInteractionDao : MovieInteractionDao {
        private val store = MutableStateFlow<Map<Pair<Int, Int>, MovieInteractionEntity>>(emptyMap())

        override suspend fun upsertInteraction(interaction: MovieInteractionEntity) {
            store.value = store.value + ((interaction.profileId to interaction.movieId) to interaction)
        }

        override suspend fun deleteInteraction(profileId: Int, movieId: Int) {
            store.value = store.value - (profileId to movieId)
        }

        override suspend fun getInteraction(profileId: Int, movieId: Int): MovieInteractionEntity? {
            return store.value[profileId to movieId]
        }

        override fun getInteractionsForProfile(profileId: Int): Flow<List<MovieInteractionEntity>> {
            return store.map { map -> map.values.filter { it.profileId == profileId } }
        }

        override fun getAllInteractions(): Flow<List<MovieInteractionEntity>> {
            return store.map { it.values.toList() }
        }

        override suspend fun getInteractionsForProfiles(profileIds: List<Int>): List<MovieInteractionEntity> {
            val ids = profileIds.toSet()
            return store.value.values.filter { it.profileId in ids }
        }
    }

    private class FakeUserProfileDao : UserProfileDao {
        override suspend fun insertProfile(profile: UserProfileEntity): Long = 1L
        override suspend fun updateProfile(profile: UserProfileEntity) = Unit
        override suspend fun deleteProfile(profile: UserProfileEntity) = Unit
        override fun getAllProfiles(): Flow<List<UserProfileEntity>> = MutableStateFlow(emptyList())
        override fun observeProfileById(profileId: Int): Flow<UserProfileEntity?> = MutableStateFlow(null)
    }

    private class FakeMovieRatingDao : MovieRatingDao {
        override suspend fun upsertRating(rating: MovieRatingEntity) = Unit
        override suspend fun deleteRating(profileId: Int, movieId: Int) = Unit
        override fun getRatingsForMovie(movieId: Int): Flow<List<MovieRatingEntity>> = MutableStateFlow(emptyList())
    }
}
