package com.example.quevemos.ui.home

import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.MovieDetail
import com.example.quevemos.domain.repository.MovieRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads popular movies on init and emits Success state`() = runTest {
        val fakeMovies = listOf(
            Movie(1, "Dune: Parte Dos", "Sinopsis", "", "2024-03-01", 8.4, listOf(878, 12))
        )
        val viewModel = HomeViewModel(
            repository = FakeMovieRepository(popularResult = Result.success(fakeMovies))
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Success)
        assertEquals(fakeMovies, (state as HomeUiState.Success).movies)
    }

    @Test
    fun `emits Error state when repository fails`() = runTest {
        val viewModel = HomeViewModel(
            repository = FakeMovieRepository(
                popularResult = Result.failure(Exception("Sin conexión a internet."))
            )
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Error)
        assertEquals("Sin conexión a internet.", (state as HomeUiState.Error).message)
    }

    @Test
    fun `debounced search updates UI state with matching movies`() = runTest {
        val searchMovies = listOf(
            Movie(99, "Matrix", "Neo descubre la verdad.", "", "1999-03-31", 8.2, listOf(28, 878))
        )
        val viewModel = HomeViewModel(
            repository = FakeMovieRepository(
                popularResult = Result.success(emptyList()),
                searchResult = Result.success(searchMovies)
            )
        )
        advanceUntilIdle()

        viewModel.onSearchQueryChange("Matrix")
        advanceTimeBy(400L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Success)
        assertEquals("Matrix", (state as HomeUiState.Success).movies.first().title)
    }

    private class FakeMovieRepository(
        private val popularResult: Result<List<Movie>> = Result.success(emptyList()),
        private val searchResult: Result<List<Movie>> = Result.success(emptyList())
    ) : MovieRepository {
        override suspend fun getPopularMovies(page: Int): Result<List<Movie>> = popularResult
        override suspend fun getMoviesByGenre(genreId: Int, page: Int): Result<List<Movie>> =
            Result.success(emptyList())
        override suspend fun searchMovies(query: String, page: Int): Result<List<Movie>> = searchResult
        override suspend fun getMovieDetail(movieId: Int): Result<MovieDetail> =
            Result.failure(NotImplementedError())
        override suspend fun getMoviesForConsensus(
            genreIds: List<Int>,
            excludedMovieIds: Set<Int>,
            excludedGenreIds: Set<Int>
        ): Result<List<Movie>> = Result.success(emptyList())
    }
}
