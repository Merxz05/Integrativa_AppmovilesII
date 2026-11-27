package com.example.quevemos.domain.usecase

import com.example.quevemos.domain.model.LikedMovie
import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.MovieInteraction
import com.example.quevemos.domain.model.MovieSentiment
import com.example.quevemos.domain.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CalculateGroupConsensusUseCaseTest {

    private lateinit var useCase: CalculateGroupConsensusUseCase

    private val maxProfile = UserProfile(
        id = 1,
        name = "Max",
        avatarEmoji = "🍿",
        isMainUser = true,
        favoriteGenreIds = listOf(28, 878) // Acción, Ciencia Ficción
    )

    private val anaProfile = UserProfile(
        id = 2,
        name = "Ana",
        avatarEmoji = "😎",
        isMainUser = false,
        favoriteGenreIds = listOf(35, 12) // Comedia, Aventura
    )

    @Before
    fun setUp() {
        useCase = CalculateGroupConsensusUseCase()
    }

    @Test
    fun `excludes movies already liked by all selected profiles`() {
        val alreadySeenByAll = sampleMovie(id = 10, title = "Ya vista", genreIds = listOf(28, 12))
        val newDiscovery = sampleMovie(id = 20, title = "Nueva", genreIds = listOf(28, 12))

        val likesByProfile = mapOf(
            1 to listOf(LikedMovie(1, 10, "Ya vista", "", listOf(28, 12))),
            2 to listOf(LikedMovie(2, 10, "Ya vista", "", listOf(28, 12)))
        )

        val result = useCase(
            selectedProfiles = listOf(maxProfile, anaProfile),
            likesByProfile = likesByProfile,
            candidateMovies = listOf(alreadySeenByAll, newDiscovery)
        )

        assertEquals(1, result.size)
        assertEquals(20, result.first().movie.id)
    }

    @Test
    fun `anti-egoism penalty ranks balanced group movie above single-member movie`() {
        val onlyMaxMovie = sampleMovie(
            id = 1,
            title = "Solo Max",
            genreIds = listOf(28, 878),
            voteAverage = 8.0
        )
        val bothProfilesMovie = sampleMovie(
            id = 2,
            title = "Para Ambos",
            genreIds = listOf(28, 35),
            voteAverage = 8.0
        )

        val result = useCase(
            selectedProfiles = listOf(maxProfile, anaProfile),
            likesByProfile = emptyMap(),
            candidateMovies = listOf(onlyMaxMovie, bothProfilesMovie)
        )

        assertEquals(2, result.first().movie.id)
        assertTrue(result[0].matchPercentage > result[1].matchPercentage)
    }

    @Test
    fun `shared liked genres trigger bonus and Spanish reason summary`() {
        val sharedSciFiMovie = sampleMovie(
            id = 100,
            title = "Odisea Compartida",
            genreIds = listOf(878, 12),
            voteAverage = 8.5
        )
        val nonSharedDramaMovie = sampleMovie(
            id = 101,
            title = "Drama Neutro",
            genreIds = listOf(18),
            voteAverage = 8.5
        )

        val likesByProfile = mapOf(
            1 to listOf(LikedMovie(1, 500, "Interstellar", "", listOf(878, 12))),
            2 to listOf(LikedMovie(2, 501, "Guardianes", "", listOf(878, 35)))
        )

        val result = useCase(
            selectedProfiles = listOf(maxProfile, anaProfile),
            likesByProfile = likesByProfile,
            candidateMovies = listOf(nonSharedDramaMovie, sharedSciFiMovie)
        )

        val top = result.first()
        assertEquals(100, top.movie.id)
        assertTrue(top.matchPercentage >= 85)
        assertTrue(top.matchedGenres.contains("Ciencia Ficción"))
        assertTrue(top.reasonSummary.contains("Me gusta"))
        assertTrue(top.reasonSummary.contains("Max"))
        assertTrue(top.reasonSummary.contains("Ana"))
    }

    @Test
    fun `excludes movies watched or disliked by any participant`() {
        val watchedByMax = sampleMovie(id = 30, title = "Vista por Max", genreIds = listOf(28, 12))
        val dislikedByAna = sampleMovie(id = 31, title = "No le gustó a Ana", genreIds = listOf(28, 35))
        val freshMovie = sampleMovie(id = 32, title = "Nueva para todos", genreIds = listOf(28, 12))

        val result = useCase(
            selectedProfiles = listOf(maxProfile, anaProfile),
            likesByProfile = emptyMap(),
            candidateMovies = listOf(watchedByMax, dislikedByAna, freshMovie),
            dislikesByProfile = mapOf(
                2 to listOf(
                    MovieInteraction(2, 31, "No le gustó a Ana", "", listOf(27), MovieSentiment.DISLIKED, false)
                )
            ),
            watchedMovieIdsByProfile = mapOf(1 to setOf(30))
        )

        assertEquals(1, result.size)
        assertEquals(32, result.first().movie.id)
    }

    @Test
    fun `disliked movie genres lower affinity for matching candidates`() {
        val sciFiMovie = sampleMovie(id = 40, title = "Sci-Fi", genreIds = listOf(878), voteAverage = 8.0)
        val actionMovie = sampleMovie(id = 41, title = "Acción", genreIds = listOf(28), voteAverage = 8.0)

        // Max inicialmente tiene Acción y Sci-Fi, pero marca una película de Sci-Fi como "No me gusta" 👎
        val result = useCase(
            selectedProfiles = listOf(maxProfile),
            likesByProfile = emptyMap(),
            candidateMovies = listOf(sciFiMovie, actionMovie),
            dislikesByProfile = mapOf(
                1 to listOf(
                    MovieInteraction(1, 999, "Sci-Fi mala", "", listOf(878), MovieSentiment.DISLIKED, true)
                )
            )
        )

        assertEquals(41, result.first().movie.id)
        assertTrue(result[0].matchPercentage > result[1].matchPercentage)
    }

    @Test
    fun `filters by required and excluded session genres and sorts descending by affinity`() {
        val comedyAdventure = sampleMovie(id = 50, title = "Comedia y Aventura", genreIds = listOf(35, 12), voteAverage = 8.2)
        val comedyAction = sampleMovie(id = 51, title = "Comedia y Acción", genreIds = listOf(35, 28), voteAverage = 8.2)
        val comedyHorror = sampleMovie(id = 52, title = "Comedia de Terror", genreIds = listOf(35, 27), voteAverage = 9.0)
        val pureSciFi = sampleMovie(id = 53, title = "Solo Sci-Fi", genreIds = listOf(878), voteAverage = 9.5)

        val result = useCase(
            selectedProfiles = listOf(maxProfile, anaProfile),
            likesByProfile = emptyMap(),
            candidateMovies = listOf(pureSciFi, comedyHorror, comedyAdventure, comedyAction),
            requiredGenreIds = setOf(35),   // Hoy queremos ver Comedia
            excludedGenreIds = setOf(27)    // Excluir Terror
        )

        // Solo deben quedar las comedias sin terror
        assertEquals(2, result.size)
        assertTrue(result.none { it.movie.id == 52 }) // Excluida por Terror
        assertTrue(result.none { it.movie.id == 53 }) // Excluida por no ser Comedia

        // Comedia + Acción (coincide con Max y Ana) debe ir primero por mayor afinidad que Comedia + Aventura (0% Max)
        assertEquals(51, result[0].movie.id)
        assertEquals(50, result[1].movie.id)
        assertTrue(result[0].matchPercentage > result[1].matchPercentage)
    }

    @Test
    fun `returns empty list when profiles or candidates are empty`() {
        assertTrue(useCase(emptyList(), emptyMap(), listOf(sampleMovie(1, "A", listOf(28)))).isEmpty())
        assertTrue(useCase(listOf(maxProfile, anaProfile), emptyMap(), emptyList()).isEmpty())
    }

    private fun sampleMovie(
        id: Int,
        title: String,
        genreIds: List<Int>,
        voteAverage: Double = 7.5
    ): Movie = Movie(
        id = id,
        title = title,
        overview = "Sinopsis de $title",
        fullPosterUrl = "",
        releaseDate = "2025-01-01",
        voteAverage = voteAverage,
        genreIds = genreIds
    )
}
